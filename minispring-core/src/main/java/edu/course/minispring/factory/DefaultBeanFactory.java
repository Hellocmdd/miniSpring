package edu.course.minispring.factory;

import edu.course.minispring.BeanDefinition;
import edu.course.minispring.ScopeType;
import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.aop.LogInterceptor;
import edu.course.minispring.aop.MethodInterceptor;
import edu.course.minispring.aop.ProxyFactory;
import edu.course.minispring.aop.TimingInterceptor;
import edu.course.minispring.exception.AmbiguousBeanException;
import edu.course.minispring.exception.BeanCreationException;
import edu.course.minispring.exception.CyclicDependencyException;
import edu.course.minispring.exception.NoSuchBeanException;
import edu.course.minispring.exception.ProxyTypeException;
import edu.course.minispring.internal.ConstructorResolver;
import edu.course.minispring.internal.InitDestroyLifecycle;
import edu.course.minispring.scope.Scope;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 默认的 Bean 工厂：按注册定义查找并创建对象，不包含任何统计逻辑。
 *
 * <p>职责：
 * <ul>
 *   <li>按名称或类型定位 {@link BeanDefinition}；</li>
 *   <li>把创建动作交给对应的 {@link Scope} 策略；</li>
 *   <li>解析构造器、递归获取依赖、执行 {@code @Init}；</li>
 *   <li>对含 {@code @Monitored} 方法的实现类生成 JDK 接口代理，并保留原始目标对象；</li>
 *   <li>记录创建路径以检测循环依赖，记录已初始化的 singleton 目标对象以逆序销毁。</li>
 * </ul>
 *
 * <p>本类保持"纯创建、零统计"：访问计数由 {@link MetricsBeanFactory} 在外部叠加，因此
 * 工厂内部为解析依赖而发起的递归获取不会污染统计口径。
 */
public class DefaultBeanFactory implements BeanFactory {

    private final Map<String, BeanDefinition> definitions;
    private final Map<ScopeType, Scope> scopes;
    private final ConstructorResolver constructorResolver;
    private final InitDestroyLifecycle lifecycleInvoker = new InitDestroyLifecycle();
    private final ProxyFactory proxyFactory = new ProxyFactory();
    private final List<MethodInterceptor> interceptors;

    /** 当前创建链，栈顶是正在创建、尚未完成的 Bean 名称。 */
    private final Deque<String> creationPath = new ArrayDeque<>();

    /** 已成功初始化的 singleton 原始目标对象，按初始化完成顺序排列，供逆序销毁。 */
    private final Map<String, Object> singletonTargets = new LinkedHashMap<>();

    /** 已被代理增强的 Bean 名称，用于给出"请按接口获取"的明确错误。 */
    private final Set<String> proxiedNames = new HashSet<>();

    /**
     * 使用默认拦截器链（日志外层、计时内层）创建工厂。
     *
     * @param definitions 容器持有的 Bean 定义表，按名称索引；工厂只读取，不增删
     * @param scopes      作用域策略表，至少包含 {@link ScopeType#SINGLETON} 与 {@link ScopeType#PROTOTYPE}
     */
    public DefaultBeanFactory(Map<String, BeanDefinition> definitions, Map<ScopeType, Scope> scopes) {
        this(definitions, scopes, List.of(new LogInterceptor(), new TimingInterceptor()));
    }

    /**
     * 使用自定义拦截器链创建工厂，便于测试注入记录器断言轨迹顺序。
     *
     * @param definitions   Bean 定义表
     * @param scopes        作用域策略表
     * @param interceptors  拦截器链，第一个最先执行；建议日志在前、计时在后
     */
    public DefaultBeanFactory(Map<String, BeanDefinition> definitions, Map<ScopeType, Scope> scopes,
                              List<MethodInterceptor> interceptors) {
        this.definitions = Objects.requireNonNull(definitions, "definitions 不能为空");
        this.scopes = Objects.requireNonNull(scopes, "scopes 不能为空");
        this.interceptors = List.copyOf(Objects.requireNonNull(interceptors, "interceptors 不能为空"));
        this.constructorResolver = new ConstructorResolver(definitions);
    }

    /**
     * 按名称获取 Bean。
     *
     * @param name Bean 名称
     * @return 作用域策略返回的对象；被增强时为代理对象
     * @throws NoSuchBeanException 名称未注册
     */
    @Override
    public Object getBean(String name) {
        BeanDefinition definition = definitions.get(name);
        if (definition == null) {
            throw NoSuchBeanException.forName(name);
        }
        return createOrGet(definition);
    }

    /**
     * 按类型获取唯一匹配的 Bean。
     *
     * @param type 请求的类型，通常是业务接口
     * @param <T>  请求的类型参数
     * @return 可赋给 {@code type} 的对象
     * @throws NoSuchBeanException    没有候选
     * @throws AmbiguousBeanException 多个候选
     * @throws ProxyTypeException     该 Bean 已被代理，只有接口类型可用
     */
    @Override
    public <T> T getBean(Class<T> type) {
        Objects.requireNonNull(type, "type 不能为空");
        List<BeanDefinition> candidates = definitions.values().stream()
                .filter(definition -> type.isAssignableFrom(definition.beanType()))
                .toList();
        if (candidates.isEmpty()) {
            throw NoSuchBeanException.forType(type);
        }
        if (candidates.size() > 1) {
            throw new AmbiguousBeanException(type,
                    candidates.stream().map(BeanDefinition::name).toList());
        }
        BeanDefinition candidate = candidates.get(0);
        Object bean = createOrGet(candidate);
        if (!type.isInstance(bean)) {
            throw new ProxyTypeException(candidate.name(), candidate.beanType());
        }
        return type.cast(bean);
    }

    /**
     * 销毁全部已成功初始化的 singleton，按初始化完成顺序逆序执行。
     *
     * <p>单个销毁回调失败不会中断其余清理，第一个异常在全部完成后抛出，其余以 suppressed 形式附加。
     */
    public void destroySingletons() {
        RuntimeException firstFailure = null;
        List<String> names = new ArrayList<>(singletonTargets.keySet());
        for (int index = names.size() - 1; index >= 0; index--) {
            String name = names.get(index);
            Object target = singletonTargets.get(name);
            try {
                lifecycleInvoker.invokeDestroy(target, name);
            } catch (RuntimeException exception) {
                if (firstFailure == null) {
                    firstFailure = exception;
                } else {
                    firstFailure.addSuppressed(exception);
                }
            }
        }
        singletonTargets.clear();
        if (firstFailure != null) {
            throw firstFailure;
        }
    }

    private Object createOrGet(BeanDefinition definition) {
        String name = definition.name();
        if (creationPath.contains(name)) {
            List<String> cycle = new ArrayList<>(creationPath);
            cycle.add(name);
            throw new CyclicDependencyException(cycle);
        }
        Scope scope = scopes.get(definition.scope());
        if (scope == null) {
            throw BeanCreationException.forType(definition.beanType(),
                    "缺少作用域策略 " + definition.scope());
        }
        creationPath.addLast(name);
        try {
            return scope.get(name, () -> instantiate(definition));
        } finally {
            creationPath.removeLast();
        }
    }

    private Object instantiate(BeanDefinition definition) {
        ConstructorResolver.Binding binding = constructorResolver.resolve(definition);
        List<String> dependencyNames = binding.dependencyNames();
        Class<?>[] parameterTypes = binding.constructor().getParameterTypes();
        Object[] arguments = new Object[dependencyNames.size()];
        for (int index = 0; index < arguments.length; index++) {
            arguments[index] = getBean(dependencyNames.get(index));
            checkAssignable(definition, dependencyNames.get(index), parameterTypes[index], arguments[index]);
        }
        Object target = newInstance(definition, binding.constructor(), arguments);
        lifecycleInvoker.invokeInit(target, definition.name());
        Object exposed = target;
        if (hasMonitoredMethod(definition.beanType())) {
            exposed = proxyFactory.create(definition.beanType(), target, interceptors);
            proxiedNames.add(definition.name());
        }
        if (definition.scope() == ScopeType.SINGLETON) {
            singletonTargets.put(definition.name(), target);
        }
        return exposed;
    }

    /**
     * 校验依赖实参能否赋给构造器参数类型；被代理对象只实现了接口，因此按实现类依赖会在此得到明确错误。
     */
    private void checkAssignable(BeanDefinition owner, String dependencyName, Class<?> parameterType, Object argument) {
        if (argument == null || parameterType.isInstance(argument)) {
            return;
        }
        if (proxiedNames.contains(dependencyName)) {
            throw new ProxyTypeException(dependencyName, definitions.get(dependencyName).beanType());
        }
        throw new BeanCreationException("Bean '" + owner.name() + "' 的构造器参数类型为 "
                + parameterType.getName() + "，但依赖 '" + dependencyName + "' 返回了 "
                + argument.getClass().getName());
    }

    private static boolean hasMonitoredMethod(Class<?> beanType) {
        for (Method method : beanType.getMethods()) {
            if (method.isAnnotationPresent(Monitored.class)) {
                return true;
            }
        }
        return false;
    }

    private static Object newInstance(BeanDefinition definition, Constructor<?> constructor, Object[] arguments) {
        try {
            return constructor.newInstance(arguments);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new BeanCreationException(
                    "Bean '" + definition.name() + "' 的构造器抛出异常", cause);
        } catch (ReflectiveOperationException | IllegalArgumentException exception) {
            throw new BeanCreationException(
                    "Bean '" + definition.name() + "' 构造实例失败", exception);
        }
    }
}

package edu.course.minispring.aop;

import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.exception.NoInterfaceForMonitoredException;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JDK 动态代理工厂：为标注了 {@code @Monitored} 方法的实现类生成接口代理。
 *
 * <p>只增强"接口方法对应的实现方法带 {@code @Monitored}"的调用；未标注的方法、以及
 * {@link Object#equals(Object)}、{@link Object#hashCode()}、{@link Object#toString()}
 * 都直接转发给目标对象，不进入拦截器链。
 *
 * <p>代理只暴露接口方法，因此容器必须按业务接口类型对外提供对象；按实现类获取会被
 * 明确拒绝（见 {@code DefaultBeanFactory}）。
 */
public final class ProxyFactory {

    /**
     * 创建代理对象。
     *
     * @param beanType     被代理的实现类，必须有 {@code @Monitored} 方法
     * @param target       原始目标对象
     * @param interceptors 拦截器链，按执行顺序排列；日志应在计时之前
     * @return 实现类声明的全部 public 接口的代理对象
     * @throws NoInterfaceForMonitoredException 实现类没有可代理的接口
     */
    public Object create(Class<?> beanType, Object target, List<MethodInterceptor> interceptors) {
        List<Class<?>> interfaces = collectPublicInterfaces(beanType);
        if (interfaces.isEmpty()) {
            throw new NoInterfaceForMonitoredException(beanType);
        }
        Map<Method, Method> implementationByInterfaceMethod = resolveImplementationMethods(beanType, interfaces);
        InvocationHandler handler = (proxy, method, arguments) -> {
            Object[] actualArguments = arguments == null ? new Object[0] : arguments;
            if (method.getDeclaringClass() == Object.class) {
                return invokeDirect(target, method, actualArguments);
            }
            Method implementation = implementationByInterfaceMethod.get(method);
            if (implementation == null || !implementation.isAnnotationPresent(Monitored.class)) {
                return invokeDirect(target, method, actualArguments);
            }
            return new MethodInvocation(target, implementation, actualArguments, interceptors).proceed();
        };
        return Proxy.newProxyInstance(beanType.getClassLoader(), interfaces.toArray(Class<?>[]::new), handler);
    }

    /**
     * 收集实现类及其父类声明的 public 接口，去重并按名称排序以保证代理接口顺序稳定。
     *
     * @param beanType 实现类
     * @return 去重后的接口列表；没有接口时返回空列表
     */
    private static List<Class<?>> collectPublicInterfaces(Class<?> beanType) {
        Map<String, Class<?>> interfaces = new LinkedHashMap<>();
        for (Class<?> current = beanType; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Class<?> candidate : current.getInterfaces()) {
                if (Modifier.isPublic(candidate.getModifiers())) {
                    interfaces.putIfAbsent(candidate.getName(), candidate);
                }
            }
        }
        List<Class<?>> sorted = new ArrayList<>(interfaces.values());
        sorted.sort(Comparator.comparing(Class::getName));
        return sorted;
    }

    /**
     * 建立"接口方法 → 实现方法"的映射，用于判断某次调用是否需要增强。
     *
     * @param beanType   实现类
     * @param interfaces 代理接口列表
     * @return 接口方法到实现方法的映射；无法解析的接口方法不在映射中
     */
    private static Map<Method, Method> resolveImplementationMethods(Class<?> beanType, List<Class<?>> interfaces) {
        Map<Method, Method> mapping = new LinkedHashMap<>();
        for (Class<?> interfaceType : interfaces) {
            for (Method interfaceMethod : interfaceType.getMethods()) {
                try {
                    Method implementation =
                            beanType.getMethod(interfaceMethod.getName(), interfaceMethod.getParameterTypes());
                    mapping.put(interfaceMethod, implementation);
                } catch (NoSuchMethodException ignored) {
                    // 接口方法没有对应实现：调用时直接转发，由 JVM 报告 AbstractMethodError。
                }
            }
        }
        return mapping;
    }

    private static Object invokeDirect(Object target, Method method, Object[] arguments) throws Throwable {
        try {
            return method.invoke(target, arguments);
        } catch (InvocationTargetException exception) {
            throw exception.getCause();
        }
    }
}

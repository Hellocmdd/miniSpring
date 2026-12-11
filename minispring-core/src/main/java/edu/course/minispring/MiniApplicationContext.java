package edu.course.minispring;

import edu.course.minispring.annotation.Component;
import edu.course.minispring.exception.ContainerStateException;
import edu.course.minispring.exception.DuplicateBeanNameException;
import edu.course.minispring.factory.BeanFactory;
import edu.course.minispring.factory.DefaultBeanFactory;
import edu.course.minispring.factory.MetricsBeanFactory;
import edu.course.minispring.scope.PrototypeScope;
import edu.course.minispring.scope.Scope;
import edu.course.minispring.scope.SingletonScope;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * MiniSpring 容器的统一入口。
 *
 * <p>它同时承担两个角色：对业务代码是唯一外观（注册、启动、获取、关闭、读统计），对内部则是装配点
 * ——把 Bean 定义表、作用域策略、默认工厂与统计装饰器组合起来。所有获取请求都经过
 * {@link MetricsBeanFactory} 再到达 {@link DefaultBeanFactory}，因此统计口径与创建逻辑彼此独立。
 *
 * <p>使用顺序固定：
 * <pre>{@code
 * try (MiniApplicationContext context = new MiniApplicationContext()) {
 *     context.register("venueService", VenueService.class, ScopeType.SINGLETON);
 *     context.start();
 *     VenueOperations service = context.getBean(VenueOperations.class);
 *     ...
 * }
 * }</pre>
 *
 * <p>统计口径：只有经装饰器到达工厂的 {@code getBean} 请求才计数；容器状态不符而被直接拒绝的调用不计入，
 * 因为它没有构成一次 Bean 获取。获取失败照常抛异常，异常不会被统计逻辑吞掉。
 */
public class MiniApplicationContext implements BeanFactory, AutoCloseable {

    private final BeanDefinitionRegistry registry = new BeanDefinitionRegistry();
    private final Map<ScopeType, Scope> scopes = new EnumMap<>(ScopeType.class);
    private final ComponentScanner componentScanner = new ComponentScanner(registry);
    private final DefaultBeanFactory beanFactory;
    private final MetricsBeanFactory metricsBeanFactory;

    private ContainerState state = ContainerState.NEW;

    /**
     * 创建空容器：尚未注册任何 Bean，状态为 {@link ContainerState#NEW}。
     */
    public MiniApplicationContext() {
        scopes.put(ScopeType.SINGLETON, new SingletonScope());
        scopes.put(ScopeType.PROTOTYPE, new PrototypeScope());
        this.beanFactory = new DefaultBeanFactory(registry.definitions(), scopes);
        this.metricsBeanFactory = new MetricsBeanFactory(beanFactory);
    }

    /**
     * 注册一个 Bean 定义，只记录元数据，不创建对象。
     *
     * <p>注册顺序即后续按类型查找时的候选顺序；重复名称立即失败，不覆盖已有定义。
     *
     * @param name     Bean 名称，必须非空且在同一容器内唯一
     * @param beanType 实现类，必须是可实例化的具体类
     * @param scope    作用域
     * @throws ContainerStateException    当前状态不是 {@link ContainerState#NEW}
     * @throws DuplicateBeanNameException 名称已被注册
     * @throws IllegalArgumentException   名称为空，或类型是接口/抽象类
     */
    public void register(String name, Class<?> beanType, ScopeType scope) {
        requireState(ContainerState.NEW, "register");
        registry.register(name, beanType, scope);
    }

    /**
     * 扫描包目录，把直接标注 {@link Component} 的具体类登记为 singleton 定义。
     *
     * <p>扫描只是增加一种定义来源：发现的类交给与 {@link #register} 相同的注册表，创建、注入、
     * 生命周期与 AOP 完全复用基础容器流程，本方法不创建任何对象。仅允许在 NEW 状态调用；
     * 只读取普通编译输出目录中的 {@code .class} 文件，不扫描 JAR 或模块路径。
     *
     * @param basePackage 要递归扫描的包名，不能为空
     * @return 本次新登记的定义数量
     * @throws ContainerStateException    当前状态不是 {@link ContainerState#NEW}
     * @throws DuplicateBeanNameException 扫描得到的名称与已有定义重名
     * @throws IllegalArgumentException   包名为空
     */
    public int scan(String basePackage) {
        requireState(ContainerState.NEW, "scan");
        return componentScanner.scan(basePackage);
    }

    /**
     * 启动容器：状态由 {@link ContainerState#NEW} 进入 {@link ContainerState#RUNNING}。
     *
     * <p>启动阶段不预创建任何对象；对象在首次被请求时按需创建，因此启动本身不会暴露依赖配置错误。
     *
     * @throws ContainerStateException 已经启动或已关闭
     */
    public void start() {
        requireState(ContainerState.NEW, "start");
        state = ContainerState.RUNNING;
    }

    /**
     * 按名称获取 Bean。
     *
     * <p>每次调用经统计装饰器计一次请求：成功计入成功数，抛出异常计入失败数，异常原样向外传播。
     *
     * @param name Bean 名称
     * @return singleton 返回同一对外对象（被增强时为同一代理），prototype 返回新建对象
     * @throws ContainerStateException 容器尚未启动或已关闭
     */
    @Override
    public Object getBean(String name) {
        requireRunning();
        return metricsBeanFactory.getBean(name);
    }

    /**
     * 按类型获取唯一匹配的 Bean。
     *
     * @param type 请求的类型，通常是业务接口
     * @param <T>  请求的类型参数
     * @return 可赋给 {@code type} 的对象
     * @throws ContainerStateException 容器尚未启动或已关闭
     */
    @Override
    public <T> T getBean(Class<T> type) {
        Objects.requireNonNull(type, "type 不能为空");
        requireRunning();
        return metricsBeanFactory.getBean(type);
    }

    /**
     * 返回当前请求统计的只读快照。
     *
     * <p>快照与容器生命周期无关：关闭之后仍可读取，且不会因读取而改变计数。
     *
     * @return 三计数自洽的不可变快照
     */
    public BeanAccessStats getBeanAccessStats() {
        return metricsBeanFactory.getBeanAccessStats();
    }

    /**
     * 返回当前生命周期状态。
     *
     * @return 当前状态
     */
    public ContainerState state() {
        return state;
    }

    /**
     * 关闭容器：逆序销毁所有已成功初始化的 singleton，并拒绝后续获取请求。
     *
     * <p>重复调用是安全的：第一次调用后状态即为 {@link ContainerState#CLOSED}，之后的调用直接返回，
     * 不会重复执行销毁回调。单个销毁回调失败不会中断其余清理，第一个异常在清理完成后抛出。
     */
    @Override
    public void close() {
        if (state == ContainerState.CLOSED) {
            return;
        }
        state = ContainerState.CLOSED;
        beanFactory.destroySingletons();
    }

    private void requireState(ContainerState expected, String operation) {
        if (state != expected) {
            throw new ContainerStateException(
                    "容器当前状态为 " + state + "，不允许执行 " + operation + "()");
        }
    }

    private void requireRunning() {
        if (state == ContainerState.NEW) {
            throw new ContainerStateException("容器尚未启动，请先调用 start() 再获取 Bean");
        }
        if (state == ContainerState.CLOSED) {
            throw new ContainerStateException("容器已关闭，不能再获取 Bean");
        }
    }
}

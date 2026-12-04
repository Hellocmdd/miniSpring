package edu.course.minispring.aop;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.logging.Logger;

/**
 * 日志拦截器：位于拦截器链最外层，负责在目标方法前后各输出一条记录。
 *
 * <p>输出目的地是可注入的 {@link Consumer}，默认写入 {@link java.util.logging} 日志，
 * 测试与演示可以传入记录器以断言轨迹顺序。无论目标方法正常返回还是抛出异常，
 * {@code log-exit} 都会执行，因此轨迹始终成对出现。
 */
public class LogInterceptor implements MethodInterceptor {

    private static final Logger LOGGER = Logger.getLogger(LogInterceptor.class.getName());

    private final Consumer<String> sink;

    /**
     * 使用默认日志输出创建拦截器。
     */
    public LogInterceptor() {
        this(LOGGER::info);
    }

    /**
     * 创建拦截器并把轨迹写入指定接收器。
     *
     * @param sink 轨迹接收器，必须非空
     */
    public LogInterceptor(Consumer<String> sink) {
        this.sink = Objects.requireNonNull(sink, "sink 不能为空");
    }

    /**
     * 在目标方法前后各输出一条轨迹。
     *
     * @param invocation 调用上下文
     * @return 目标方法的返回值
     * @throws Throwable 目标方法抛出的异常，原样传播
     */
    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        String methodName = invocation.method().getName();
        sink.accept("log-enter:" + methodName);
        try {
            return invocation.proceed();
        } finally {
            sink.accept("log-exit:" + methodName);
        }
    }
}

package edu.course.minispring.aop;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.logging.Logger;

/**
 * 计时拦截器：位于日志拦截器内层，记录目标方法执行耗时。
 *
 * <p>计时使用 {@link System#nanoTime()}，不受系统时钟回拨影响。目标方法抛异常时
 * {@code timer-end} 仍然输出，保证"开始/结束"记录成对，便于排查失败调用的耗时。
 */
public class TimingInterceptor implements MethodInterceptor {

    private static final Logger LOGGER = Logger.getLogger(TimingInterceptor.class.getName());

    private final Consumer<String> sink;

    /**
     * 使用默认日志输出创建拦截器。
     */
    public TimingInterceptor() {
        this(LOGGER::info);
    }

    /**
     * 创建拦截器并把轨迹写入指定接收器。
     *
     * @param sink 轨迹接收器，必须非空
     */
    public TimingInterceptor(Consumer<String> sink) {
        this.sink = Objects.requireNonNull(sink, "sink 不能为空");
    }

    /**
     * 记录目标方法执行前后的时间点。
     *
     * @param invocation 调用上下文
     * @return 目标方法的返回值
     * @throws Throwable 目标方法抛出的异常，原样传播
     */
    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        String methodName = invocation.method().getName();
        long startNanos = System.nanoTime();
        sink.accept("timer-start:" + methodName);
        try {
            return invocation.proceed();
        } finally {
            long elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000L;
            sink.accept("timer-end:" + methodName + ":" + elapsedMillis + "ms");
        }
    }
}

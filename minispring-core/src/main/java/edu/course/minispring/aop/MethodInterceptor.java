package edu.course.minispring.aop;

/**
 * 方法调用拦截器：位于"业务目标方法"之前的增强单元。
 *
 * <p>框架只装配两个实现：{@link LogInterceptor}（外层）与 {@link TimingInterceptor}（内层）。
 * 拦截器通过调用 {@link MethodInvocation#proceed()} 把调用推向下一环，形成责任链。
 */
@FunctionalInterface
public interface MethodInterceptor {

    /**
     * 拦截一次方法调用。
     *
     * @param invocation 本次调用的上下文，可多次推进；实现中通常只调用一次 {@code proceed()}
     * @return 目标方法（或下一环）的返回值
     * @throws Throwable 目标方法抛出的任何异常，均应原样向外传播
     */
    Object invoke(MethodInvocation invocation) throws Throwable;
}

package edu.course.minispring.aop;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;

/**
 * 一次被增强调用的上下文：保存目标对象、实现方法与拦截器链，按顺序推进。
 *
 * <p>每次代理调用都会新建一个实例，因此拦截器无需担心状态跨调用残留。链推进规则：
 * <ol>
 *   <li>{@link #proceed()} 先看是否还有拦截器未执行，有则交给下一个；</li>
 *   <li>拦截器耗尽后才真正反射调用目标方法；</li>
 *   <li>目标方法至多执行一次，重复推进直接失败，避免拦截器误写导致业务被重复执行。</li>
 * </ol>
 *
 * <p>目标方法抛出的 {@link InvocationTargetException} 会被拆包，运行时异常与错误原样抛出，
 * 受检异常也按原类型抛出，保证调用方看到的异常与直接调用一致。
 */
public final class MethodInvocation {

    private final Object target;
    private final Method method;
    private final Object[] arguments;
    private final List<MethodInterceptor> interceptors;

    private int nextInterceptorIndex;
    private boolean targetInvoked;

    /**
     * 创建调用上下文。
     *
     * @param target       被代理的原始对象
     * @param method       目标实现方法（不是接口方法）
     * @param arguments    实参，允许为空数组
     * @param interceptors 已排好序的拦截器链，第一个先执行
     */
    public MethodInvocation(Object target, Method method, Object[] arguments,
                            List<MethodInterceptor> interceptors) {
        this.target = Objects.requireNonNull(target, "target 不能为空");
        this.method = Objects.requireNonNull(method, "method 不能为空");
        this.arguments = Objects.requireNonNull(arguments, "arguments 不能为空");
        this.interceptors = List.copyOf(Objects.requireNonNull(interceptors, "interceptors 不能为空"));
    }

    /**
     * 推进拦截器链，链尾执行目标方法。
     *
     * @return 目标方法的返回值，或拦截器替换后的返回值
     * @throws Throwable 拦截器或目标方法抛出的异常
     */
    public Object proceed() throws Throwable {
        if (nextInterceptorIndex < interceptors.size()) {
            return interceptors.get(nextInterceptorIndex++).invoke(this);
        }
        if (targetInvoked) {
            throw new IllegalStateException(
                    "目标方法 " + method.getName() + " 已被调用，不允许重复推进拦截器链");
        }
        targetInvoked = true;
        try {
            return method.invoke(target, arguments);
        } catch (InvocationTargetException exception) {
            throw exception.getCause();
        }
    }

    /**
     * 返回目标实现方法，供拦截器生成日志或计算耗时。
     *
     * @return 目标实现方法
     */
    public Method method() {
        return method;
    }

    /**
     * 返回被代理的原始对象。
     *
     * @return 原始目标对象
     */
    public Object target() {
        return target;
    }
}

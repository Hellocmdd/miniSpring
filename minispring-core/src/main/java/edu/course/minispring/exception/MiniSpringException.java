package edu.course.minispring.exception;

/**
 * 容器所有可预期错误的基类。
 *
 * <p>容器只抛出本体系内的异常（或 JDK 的标准 {@link IllegalArgumentException} 表示调用方参数非法），
 * 不把反射层的 {@link java.lang.reflect.InvocationTargetException} 等实现细节泄漏给调用方。
 */
public class MiniSpringException extends RuntimeException {

    /**
     * 构造只含消息的异常。
     *
     * @param message 可被人直接阅读的错误说明，应指明对象与原因
     */
    public MiniSpringException(String message) {
        super(message);
    }

    /**
     * 构造带原因的异常。
     *
     * @param message 可被人直接阅读的错误说明
     * @param cause   导致失败的底层异常
     */
    public MiniSpringException(String message, Throwable cause) {
        super(message, cause);
    }
}

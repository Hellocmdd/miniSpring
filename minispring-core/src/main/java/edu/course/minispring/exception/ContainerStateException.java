package edu.course.minispring.exception;

/**
 * 在错误的容器状态下执行操作时抛出。
 *
 * <p>典型场景：在 {@code start()} 之后调用 {@code register}，在 {@code start()} 之前或
 * {@code close()} 之后调用 {@code getBean}。容器状态是单向推进的，不允许回退。
 */
public class ContainerStateException extends MiniSpringException {

    /**
     * 构造状态错误异常。
     *
     * @param message 说明当前状态与不允许的操作
     */
    public ContainerStateException(String message) {
        super(message);
    }
}

package edu.course.minispring.exception;

/**
 * Bean 无法被创建时抛出：构造器不唯一、参数不受支持、回调签名非法或回调执行失败等。
 *
 * <p>创建失败意味着该对象不会进入 singleton 缓存；异常信息应指明失败的 Bean 与具体原因，
 * 反射异常作为 {@code cause} 保留，便于定位。
 */
public class BeanCreationException extends MiniSpringException {

    /**
     * 构造只含消息的创建失败异常。
     *
     * @param message 说明哪个 Bean 因为什么原因创建失败
     */
    public BeanCreationException(String message) {
        super(message);
    }

    /**
     * 构造带原因的创建失败异常。
     *
     * @param message 说明哪个 Bean 因为什么原因创建失败
     * @param cause   底层异常，通常来自反射调用
     */
    public BeanCreationException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * 构造针对具体类型的创建失败异常。
     *
     * @param beanType 创建失败的实现类
     * @param detail   失败原因，例如"必须恰好有一个 public 构造器"
     * @return 带类型上下文的异常实例
     */
    public static BeanCreationException forType(Class<?> beanType, String detail) {
        return new BeanCreationException("无法创建 " + beanType.getName() + "：" + detail);
    }
}

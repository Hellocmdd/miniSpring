package edu.course.minispring.exception;

/**
 * 需要 {@code @Monitored} 增强、但目标类没有实现任何接口时抛出。
 *
 * <p>本项目只支持 JDK 接口动态代理。没有接口就没有可代理的契约，此时静默返回原始对象
 * 会让"已增强"的假设不成立，因此必须显式失败。
 */
public class NoInterfaceForMonitoredException extends MiniSpringException {

    /**
     * 构造"无接口不可代理"异常。
     *
     * @param beanType 标注了 {@code @Monitored} 却没有实现接口的类
     */
    public NoInterfaceForMonitoredException(Class<?> beanType) {
        super("Bean 类型 " + beanType.getName()
                + " 需要 @Monitored 增强，但未实现任何接口，无法使用 JDK 动态代理");
    }
}

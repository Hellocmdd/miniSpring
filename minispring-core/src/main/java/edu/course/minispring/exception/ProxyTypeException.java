package edu.course.minispring.exception;

/**
 * 对被 {@code @Monitored} 增强的 Bean 按实现类请求时抛出。
 *
 * <p>JDK 动态代理只会实现业务接口，不会继承实现类，因此代理对象不是实现类的实例。
 * 与其让调用方拿到一个含义模糊的类型转换失败，不如明确指出"请按接口获取"。
 */
public class ProxyTypeException extends MiniSpringException {

    /**
     * 构造"代理对象无法按实现类获取"异常。
     *
     * @param beanName  Bean 名称
     * @param beanType  注册时使用的实现类
     */
    public ProxyTypeException(String beanName, Class<?> beanType) {
        super("Bean '" + beanName + "' 的 " + beanType.getName()
                + " 已由 @Monitored 增强为 JDK 接口代理，只能按业务接口类型获取");
    }
}

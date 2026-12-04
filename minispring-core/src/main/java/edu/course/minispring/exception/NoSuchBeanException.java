package edu.course.minispring.exception;

/**
 * 按名称或类型找不到 Bean 时抛出。
 *
 * <p>依赖在注册表中找不到属于错误，容器不得静默 {@code new} 一个未注册对象或注入 {@code null}。
 * 错误信息必须写明"缺的是谁、在哪里缺"，便于定位是漏注册还是名称写错。
 */
public class NoSuchBeanException extends MiniSpringException {

    private NoSuchBeanException(String message) {
        super(message);
    }

    /**
     * 构造"按名称找不到"的异常。
     *
     * @param beanName 请求的名称
     * @return 带请求名称的异常实例
     */
    public static NoSuchBeanException forName(String beanName) {
        return new NoSuchBeanException("容器中没有名为 '" + beanName + "' 的 Bean 定义");
    }

    /**
     * 构造"按类型找不到"的异常。
     *
     * @param requiredType 请求的类型
     * @return 带请求类型的异常实例
     */
    public static NoSuchBeanException forType(Class<?> requiredType) {
        return new NoSuchBeanException(
                "容器中没有可赋给 " + requiredType.getName() + " 的 Bean 定义");
    }

    /**
     * 构造"依赖解析失败"的异常，指明是哪个 Bean 的哪个构造器参数缺失。
     *
     * @param ownerBeanName        正在创建、依赖无法满足的 Bean 名称
     * @param parameterDescription 构造器参数的描述，例如 {@code 参数 'sender'（NoticeSender）}
     * @param requiredType         参数声明的类型
     * @return 带依赖上下文的异常实例
     */
    public static NoSuchBeanException forDependency(
            String ownerBeanName, String parameterDescription, Class<?> requiredType) {
        return new NoSuchBeanException(
                "无法创建 Bean '" + ownerBeanName + "'：构造器" + parameterDescription
                        + " 需要类型 " + requiredType.getName()
                        + "，但注册表中没有可赋值的候选");
    }

    /**
     * 构造"Qualifier 指向的名称不存在"的异常。
     *
     * @param ownerBeanName 正在创建的 Bean 名称
     * @param qualifierName {@code @Qualifier} 指定的名称
     * @return 带 Qualifier 上下文的异常实例
     */
    public static NoSuchBeanException forQualifier(String ownerBeanName, String qualifierName) {
        return new NoSuchBeanException(
                "无法创建 Bean '" + ownerBeanName + "'：@Qualifier(\"" + qualifierName
                        + "\") 指定的 Bean 未注册");
    }

}

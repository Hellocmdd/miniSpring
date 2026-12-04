package edu.course.minispring.exception;

import java.util.List;

/**
 * 按类型查找或构造器依赖匹配出多个候选、且没有 {@code @Qualifier} 消歧时抛出。
 *
 * <p>异常信息必须列出全部候选名称，让调用方知道该给哪个名称加限定。
 */
public class AmbiguousBeanException extends MiniSpringException {

    private final List<String> candidateNames;

    /**
     * 构造歧义异常。
     *
     * @param requiredType   请求的类型
     * @param candidateNames 全部可赋值的候选 Bean 名称，不得为空
     */
    public AmbiguousBeanException(Class<?> requiredType, List<String> candidateNames) {
        super("类型 " + requiredType.getName() + " 匹配到多个 Bean：" + String.join("、", candidateNames)
                + "；请改用按名称获取，或用 @Qualifier 指定依赖");
        this.candidateNames = List.copyOf(candidateNames);
    }

    /**
     * 构造"某个 Bean 的构造器依赖无法消歧"的异常。
     *
     * @param ownerBeanName  正在创建的 Bean 名称
     * @param requiredType   构造器参数声明的类型
     * @param candidateNames 全部可赋值的候选 Bean 名称，不得为空
     */
    public AmbiguousBeanException(String ownerBeanName, Class<?> requiredType, List<String> candidateNames) {
        super("无法创建 Bean '" + ownerBeanName + "'：构造器参数类型 " + requiredType.getName()
                + " 匹配到多个候选：" + String.join("、", candidateNames)
                + "；请用 @Qualifier 指定名称");
        this.candidateNames = List.copyOf(candidateNames);
    }

    /**
     * 返回引发歧义的候选名称。
     *
     * @return 不可变的候选名称列表
     */
    public List<String> candidateNames() {
        return candidateNames;
    }
}

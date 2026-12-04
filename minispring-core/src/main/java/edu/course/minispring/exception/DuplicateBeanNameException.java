package edu.course.minispring.exception;

/**
 * Bean 名称在同一个容器内重复注册时抛出。
 *
 * <p>容器不允许静默覆盖已有定义：覆盖会让后注册的类型顶替先注册的依赖，把配置错误隐藏到运行期。
 */
public class DuplicateBeanNameException extends MiniSpringException {

    /**
     * 构造重复注册异常。
     *
     * @param beanName 冲突的 Bean 名称
     */
    public DuplicateBeanNameException(String beanName) {
        super("Bean 名称已被注册，不允许覆盖：" + beanName);
    }
}

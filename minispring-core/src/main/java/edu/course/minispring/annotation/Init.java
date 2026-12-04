package edu.course.minispring.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记初始化回调：实例化与依赖注入完成之后由容器调用。
 *
 * <p>被标注的方法必须是 public、无参、返回 {@code void}。每个实际创建的目标对象最多执行一次；
 * 若回调抛出异常，该对象视为创建失败，不得进入 singleton 缓存，创建路径上的标记必须复位。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Init {
}

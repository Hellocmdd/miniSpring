package edu.course.minispring.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记销毁回调：容器关闭时对"已成功初始化的 singleton 目标对象"调用。
 *
 * <p>被标注的方法必须是 public、无参、返回 {@code void}。销毁按成功初始化的顺序逆序执行；
 * 某个回调抛出异常后仍要继续清理其余单例，最后统一报告错误。prototype 对象不由容器销毁。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Destroy {
}

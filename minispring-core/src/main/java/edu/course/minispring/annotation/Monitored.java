package edu.course.minispring.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记需要增强的 public 业务实现方法，为经代理调用的方法启用日志与计时拦截器。
 *
 * <p>注解写在实现类的方法上，容器通过接口方法定位到对应实现方法来判断是否增强；
 * 未标注的方法不运行拦截器。只有实现了接口的类才能被增强，否则容器应报告明确异常，
 * 不得静默返回未增强的对象。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Monitored {
}

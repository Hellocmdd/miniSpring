package edu.course.minispring.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 按已注册 Bean 的精确名称限定构造器参数依赖。
 *
 * <p>当某个构造器参数按类型匹配出多个候选时，容器必须依赖本注解消除歧义；
 * 指定的名称在注册表中不存在，或注册类型的实例不能赋给该参数类型，都属于错误，
 * 不得注入 {@code null}。
 *
 * <p>示例：{@code VenueService(@Qualifier("emailNotice") NoticeSender sender)}。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface Qualifier {

    /**
     * 目标 Bean 在注册表中的精确名称。
     *
     * @return Bean 名称，不得为空
     */
    String value();
}

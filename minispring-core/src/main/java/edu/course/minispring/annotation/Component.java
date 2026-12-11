package edu.course.minispring.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标记可由 {@link edu.course.minispring.MiniApplicationContext#scan(String)} 发现的类。
 *
 * <p>这是进阶选做的定义来源：只识别类上直接标注的注解，不处理组合注解、继承注解或自定义名称。
 * 扫描器发现后只生成 singleton 的 BeanDefinition 并交给现有注册表；实例化、依赖注入、生命周期与
 * AOP 仍由基础容器完成。没有扫描时，显式 {@code register} 的规则与语义完全不变。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Component {
}

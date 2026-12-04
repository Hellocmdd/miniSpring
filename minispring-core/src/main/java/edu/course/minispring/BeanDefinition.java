package edu.course.minispring;

import java.lang.reflect.Modifier;
import java.util.Objects;

/**
 * Bean 的元数据定义，由 {@link MiniApplicationContext#register(String, Class, ScopeType)} 产生。
 *
 * <p>注册阶段只保存"叫什么、用哪个类、什么作用域"，不创建对象。真正的实例化、依赖注入、
 * 生命周期回调与增强都发生在首次请求时，由容器按需完成。这一职责分离是本项目的核心设计之一：
 * 注册表只是对象定义的来源，不承担创建逻辑。
 *
 * @param name     Bean 名称，在同一个容器内唯一
 * @param beanType 注册的实现类，必须是可实例化的具体类（不能是接口或抽象类）
 * @param scope    作用域，决定是否缓存与是否由容器销毁
 */
public record BeanDefinition(String name, Class<?> beanType, ScopeType scope) {

    /**
     * 校验元数据的合法性。
     *
     * @throws IllegalArgumentException 名称为空、类型不是可实例化的具体类，或作用域为 {@code null}
     */
    public BeanDefinition {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Bean 名称不能为空");
        }
        Objects.requireNonNull(beanType, "beanType 不能为空");
        if (beanType.isInterface() || Modifier.isAbstract(beanType.getModifiers())) {
            throw new IllegalArgumentException(
                    "Bean '" + name + "' 必须注册可实例化的具体类，实际为 " + beanType.getName());
        }
        Objects.requireNonNull(scope, "scope 不能为空");
    }
}

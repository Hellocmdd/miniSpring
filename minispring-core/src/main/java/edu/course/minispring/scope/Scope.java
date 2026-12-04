package edu.course.minispring.scope;

import edu.course.minispring.ScopeType;

import java.util.function.Supplier;

/**
 * 作用域策略：决定"同一个 Bean 名称被多次请求时如何取得对象"。
 *
 * <p>把作用域差异放在策略对象里，而不是在工厂方法里写 {@code switch (scopeType)}，
 * 新增作用域时只需增加实现类，不必修改创建流程。
 */
public interface Scope {

    /**
     * 返回本策略对应作用域类型。
     *
     * @return 作用域枚举值，用于按注册定义选择策略
     */
    ScopeType type();

    /**
     * 取得对象：可能复用已有实例，也可能调用创建器新建。
     *
     * @param beanName Bean 名称，用于缓存键与错误信息
     * @param creator  创建并初始化目标对象的回调；只有确实需要新建时才会被调用
     * @return 对外提供的对象
     */
    Object get(String beanName, Supplier<Object> creator);
}

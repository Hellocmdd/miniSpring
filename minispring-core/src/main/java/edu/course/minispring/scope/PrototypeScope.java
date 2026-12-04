package edu.course.minispring.scope;

import edu.course.minispring.ScopeType;

import java.util.function.Supplier;

/**
 * 原型作用域：每次请求都调用创建器新建对象，容器不缓存。
 *
 * <p>原型对象的 {@code @Init} 每次创建时各执行一次；容器不负责调用其 {@code @Destroy}，
 * 因为容器没有保存这些对象的引用。原型对象注入的 singleton 依赖只在创建当时取得一次，
 * 不会随后续请求刷新。
 */
public final class PrototypeScope implements Scope {

    /**
     * 返回原型作用域类型。
     *
     * @return {@link ScopeType#PROTOTYPE}
     */
    @Override
    public ScopeType type() {
        return ScopeType.PROTOTYPE;
    }

    /**
     * 每次都创建新对象。
     *
     * @param beanName Bean 名称，仅用于错误上下文
     * @param creator  创建回调
     * @return 新建的对象
     */
    @Override
    public Object get(String beanName, Supplier<Object> creator) {
        return creator.get();
    }
}

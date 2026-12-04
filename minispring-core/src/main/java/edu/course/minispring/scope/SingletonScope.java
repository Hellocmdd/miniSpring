package edu.course.minispring.scope;

import edu.course.minispring.ScopeType;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 单例作用域：同一名称最多创建一个对外对象，之后重复请求返回同一引用。
 *
 * <p>只有创建器正常返回（即构造、注入与 {@code @Init} 全部成功）才把对象放入缓存，
 * 因此创建失败不会污染缓存。缓存保存的是"对外对象"——引入 AOP 后即代理对象；
 * 原始目标对象由创建方另行保存，供销毁回调使用。
 *
 * <p>本项目只要求单线程正确，不做并发控制。
 */
public final class SingletonScope implements Scope {

    private final Map<String, Object> instances = new LinkedHashMap<>();

    /**
     * 返回单例作用域类型。
     *
     * @return {@link ScopeType#SINGLETON}
     */
    @Override
    public ScopeType type() {
        return ScopeType.SINGLETON;
    }

    /**
     * 取得单例：首次调用创建并入池，之后直接返回缓存对象。
     *
     * @param beanName Bean 名称
     * @param creator  首次取得时调用的创建回调
     * @return 缓存中的同一对象
     */
    @Override
    public Object get(String beanName, Supplier<Object> creator) {
        Object existing = instances.get(beanName);
        if (existing != null) {
            return existing;
        }
        Object created = creator.get();
        instances.put(beanName, created);
        return created;
    }

    /**
     * 判断指定名称是否已在缓存中。
     *
     * @param beanName Bean 名称
     * @return 已创建成功时返回 {@code true}
     */
    public boolean contains(String beanName) {
        return instances.containsKey(beanName);
    }
}

package edu.course.minispring;

import edu.course.minispring.exception.DuplicateBeanNameException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Bean 定义表：唯一负责"注册什么、名称是否重复、按什么顺序"的组件。
 *
 * <p>注册只保存 {@link BeanDefinition}，不创建对象——这是任务书"注册与创建分离"的核心约束（T01）。
 * 定义按注册顺序保存在 {@link LinkedHashMap} 中，因为按类型查找时要按这个顺序给出候选；
 * 对外只暴露只读视图，调用方无法绕过重复校验直接改表。
 *
 * <p>它同时是显式注册与 {@link ComponentScanner} 目录扫描共用的入口：两者都只调用
 * {@link #register}，因此名称唯一性只有一份实现。
 */
public final class BeanDefinitionRegistry {

    private final Map<String, BeanDefinition> definitions = new LinkedHashMap<>();

    /**
     * 注册一个 Bean 定义。
     *
     * @param name     Bean 名称，非空且在容器内唯一
     * @param beanType 实现类，必须是可实例化的具体类
     * @param scope    作用域
     * @throws DuplicateBeanNameException 名称已被注册；立即失败而不覆盖，避免静默替换已有定义
     * @throws IllegalArgumentException   名称为空或类型不可实例化，由 {@link BeanDefinition} 校验
     */
    public void register(String name, Class<?> beanType, ScopeType scope) {
        BeanDefinition definition = new BeanDefinition(name, beanType, scope);
        if (definitions.containsKey(definition.name())) {
            throw new DuplicateBeanNameException(definition.name());
        }
        definitions.put(definition.name(), definition);
    }

    /**
     * 返回按注册顺序排列的只读定义视图，供工厂按名称与类型查找。
     *
     * @return 不可修改的视图；新增或替换定义只能通过 {@link #register}
     */
    public Map<String, BeanDefinition> definitions() {
        return Collections.unmodifiableMap(definitions);
    }

    /**
     * 返回已注册定义的数量。
     *
     * @return 当前定义数量
     */
    public int size() {
        return definitions.size();
    }

    /**
     * 判断名称是否已被注册。
     *
     * @param name Bean 名称
     * @return 已注册返回 {@code true}
     */
    public boolean contains(String name) {
        return definitions.containsKey(name);
    }
}

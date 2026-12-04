package edu.course.minispring.internal;

import edu.course.minispring.BeanDefinition;
import edu.course.minispring.annotation.Qualifier;
import edu.course.minispring.exception.AmbiguousBeanException;
import edu.course.minispring.exception.BeanCreationException;
import edu.course.minispring.exception.NoSuchBeanException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 构造器解析器：为注册类型找到唯一的 public 构造器，并把每个参数解析成"要注入哪个 Bean 名称"。
 *
 * <p>解析规则（与任务书 4.2 一致）：
 * <ol>
 *   <li>注册类必须恰好有一个 public 构造器，否则报错；</li>
 *   <li>参数先按类型匹配"注册实现类可赋给参数类型"的候选；</li>
 *   <li>多个候选时必须用 {@code @Qualifier} 指定名称，名称不存在或类型不兼容都报错；</li>
 *   <li>零候选报缺失；不支持原始类型等值类型参数。</li>
 * </ol>
 *
 * <p>本类只负责"解析出依赖名称"，实际创建由工厂递归完成，避免解析与创建互相纠缠。
 */
public final class ConstructorResolver {

    private final Map<String, BeanDefinition> definitions;

    /**
     * 创建解析器。
     *
     * @param definitions 只读使用的 Bean 定义表，键为 Bean 名称
     */
    public ConstructorResolver(Map<String, BeanDefinition> definitions) {
        this.definitions = definitions;
    }

    /**
     * 解析类型的构造器绑定。
     *
     * @param definition 目标 Bean 的注册定义
     * @return 构造器及其按参数顺序排列的依赖 Bean 名称
     * @throws BeanCreationException public 构造器不唯一，或参数为值类型
     * @throws NoSuchBeanException   参数没有可注入的候选，或 {@code @Qualifier} 指向的名称不存在
     * @throws AmbiguousBeanException 参数按类型匹配出多个候选且没有 {@code @Qualifier}
     */
    public Binding resolve(BeanDefinition definition) {
        Class<?> beanType = definition.beanType();
        Constructor<?>[] constructors = beanType.getConstructors();
        if (constructors.length != 1) {
            throw BeanCreationException.forType(beanType,
                    "必须恰好有一个 public 构造器，实际为 " + constructors.length + " 个");
        }
        Constructor<?> constructor = constructors[0];
        List<String> dependencyNames = new ArrayList<>(constructor.getParameterCount());
        for (Parameter parameter : constructor.getParameters()) {
            if (parameter.getType().isPrimitive()) {
                throw BeanCreationException.forType(beanType,
                        "不支持值类型构造器参数 '" + parameter.getName()
                                + "'（" + parameter.getType().getName() + "）");
            }
            dependencyNames.add(resolveDependencyName(definition, parameter));
        }
        return new Binding(constructor, List.copyOf(dependencyNames));
    }

    private String resolveDependencyName(BeanDefinition definition, Parameter parameter) {
        Class<?> requiredType = parameter.getType();
        Qualifier qualifier = parameter.getAnnotation(Qualifier.class);
        if (qualifier != null) {
            return resolveByQualifier(definition, parameter, requiredType, qualifier.value());
        }
        List<BeanDefinition> candidates = candidatesFor(requiredType);
        if (candidates.isEmpty()) {
            throw NoSuchBeanException.forDependency(
                    definition.name(),
                    "参数 '" + parameter.getName() + "'（" + requiredType.getSimpleName() + "）",
                    requiredType);
        }
        if (candidates.size() > 1) {
            throw new AmbiguousBeanException(definition.name(), requiredType,
                    candidates.stream().map(BeanDefinition::name).toList());
        }
        return candidates.get(0).name();
    }

    private String resolveByQualifier(
            BeanDefinition definition, Parameter parameter, Class<?> requiredType, String qualifierName) {
        BeanDefinition target = definitions.get(qualifierName);
        if (target == null) {
            throw NoSuchBeanException.forQualifier(definition.name(), qualifierName);
        }
        if (!requiredType.isAssignableFrom(target.beanType())) {
            throw BeanCreationException.forType(definition.beanType(),
                    "参数 '" + parameter.getName() + "' 声明为 " + requiredType.getName()
                            + "，但 @Qualifier(\"" + qualifierName + "\") 注册的是 "
                            + target.beanType().getName() + "，类型不兼容");
        }
        return qualifierName;
    }

    private List<BeanDefinition> candidatesFor(Class<?> requiredType) {
        return definitions.values().stream()
                .filter(candidate -> requiredType.isAssignableFrom(candidate.beanType()))
                .toList();
    }

    /**
     * 构造器绑定结果。
     *
     * @param constructor     解析出的唯一 public 构造器
     * @param dependencyNames 按参数顺序排列的依赖 Bean 名称
     */
    public record Binding(Constructor<?> constructor, List<String> dependencyNames) {

        /**
         * 校验绑定内容非空。
         *
         * @throws IllegalArgumentException 构造器为空或依赖列表为空引用
         */
        public Binding {
            if (constructor == null) {
                throw new IllegalArgumentException("constructor 不能为空");
            }
            dependencyNames = List.copyOf(dependencyNames);
        }
    }
}

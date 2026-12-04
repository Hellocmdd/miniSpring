package edu.course.minispring;

/**
 * Bean 的作用域类型。
 *
 * <p>作用域决定"同一个 Bean 名称被多次请求时返回什么"：
 * <ul>
 *   <li>{@link #SINGLETON}：容器内按名称最多创建一个目标对象，之后返回同一个对外对象（增强后即同一代理）；</li>
 *   <li>{@link #PROTOTYPE}：每次请求都创建新的目标对象，容器不缓存、也不负责销毁。</li>
 * </ul>
 *
 * <p>作用域不等同于 GoF 单例模式：它描述的是容器对对象生命周期的管理策略，
 * 而不是让类自身保证唯一实例。
 */
public enum ScopeType {

    /** 容器内唯一：首次创建后缓存，后续请求返回同一对外对象。 */
    SINGLETON,

    /** 每次请求新建：容器不缓存，也不执行销毁回调。 */
    PROTOTYPE
}

package edu.course.minispring;

/**
 * 容器生命周期状态。
 *
 * <p>状态迁移是单向的：{@code NEW → RUNNING → CLOSED}，不允许回退：
 * <ul>
 *   <li>{@link #NEW}：只能 {@code register} / {@code scan} 登记定义，此时还没有任何对象被创建；</li>
 *   <li>{@link #RUNNING}：{@code start()} 之后，可以获取 Bean；</li>
 *   <li>{@link #CLOSED}：{@code close()} 之后，所有单例已销毁，任何获取请求都会被拒绝。</li>
 * </ul>
 */
public enum ContainerState {

    /** 注册阶段：接受 Bean 定义，拒绝获取对象。 */
    NEW,

    /** 运行阶段：按需创建并返回 Bean。 */
    RUNNING,

    /** 关闭阶段：单例已销毁，拒绝新的获取请求。 */
    CLOSED
}

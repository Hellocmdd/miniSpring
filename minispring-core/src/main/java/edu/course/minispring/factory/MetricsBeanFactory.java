package edu.course.minispring.factory;

import edu.course.minispring.BeanAccessStats;

import java.util.Objects;

/**
 * Bean 访问统计装饰器：与 {@link DefaultBeanFactory} 实现相同的获取接口，在其外侧记录请求结果。
 *
 * <p>为什么用装饰器而不是把计数写进工厂：创建逻辑与统计口径是两个独立变化点，装饰器可以在不修改
 * 工厂、不影响作用域与代理的前提下替换统计策略。统计只覆盖"应用对容器的显式请求"：
 * <ul>
 *   <li>成功返回计一次成功；抛出运行时异常计一次失败后原样重抛，绝不吞掉异常；</li>
 *   <li>工厂内部为解析依赖而发起的递归获取不经过本装饰器，因此不重复计数；</li>
 *   <li>读取快照、销毁等操作不计数。</li>
 * </ul>
 *
 * @author 张展博（C 负责人：装饰器模式实现）
 */
public class MetricsBeanFactory implements BeanFactory {

    private final BeanFactory delegate;

    private int totalRequests;
    private int successfulRequests;
    private int failedRequests;

    /**
     * 创建统计装饰器。
     *
     * @param delegate 被装饰的工厂，必须非空
     */
    public MetricsBeanFactory(BeanFactory delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate 不能为空");
    }

    /**
     * 按名称获取 Bean，并记录本次请求结果。
     *
     * @param name Bean 名称
     * @return 被装饰工厂返回的对象
     * @throws RuntimeException 被装饰工厂抛出的任何运行时异常，原样传播
     */
    @Override
    public Object getBean(String name) {
        totalRequests++;
        try {
            Object bean = delegate.getBean(name);
            successfulRequests++;
            return bean;
        } catch (RuntimeException exception) {
            failedRequests++;
            throw exception;
        }
    }

    /**
     * 按类型获取 Bean，并记录本次请求结果。
     *
     * <p>本方法不转调 {@link #getBean(String)}，因此一次获取只计一次。
     *
     * @param type 请求的类型
     * @param <T>  请求的类型参数
     * @return 被装饰工厂返回的对象
     * @throws RuntimeException 被装饰工厂抛出的任何运行时异常，原样传播
     */
    @Override
    public <T> T getBean(Class<T> type) {
        totalRequests++;
        try {
            T bean = delegate.getBean(type);
            successfulRequests++;
            return bean;
        } catch (RuntimeException exception) {
            failedRequests++;
            throw exception;
        }
    }

    /**
     * 返回统计的只读快照。
     *
     * @return 三计数自洽的不可变快照
     */
    public BeanAccessStats getBeanAccessStats() {
        return new BeanAccessStats(totalRequests, successfulRequests, failedRequests);
    }
}

package edu.course.minispring.factory;

/**
 * 统一的 Bean 获取接口。
 *
 * <p>该接口把"如何取得对象"抽象出来，使调用方（容器外观层、装饰器、业务代码）不关心对象来自缓存、
 * 新建还是代理。默认实现 {@link DefaultBeanFactory} 负责原有的查找与创建逻辑；
 * 统计装饰器以组合方式包装同一个接口，在不修改获取逻辑的前提下记录请求。
 *
 * <p>实现约定：
 * <ul>
 *   <li>按名称查找精确匹配，只认注册表中的名称；</li>
 *   <li>按类型查找使用"注册实现类可赋给请求类型"的规则；零候选报缺失，多候选报歧义；</li>
 *   <li>找不到依赖时抛出异常，不返回 {@code null}。</li>
 * </ul>
 */
public interface BeanFactory {

    /**
     * 按名称获取 Bean。
     *
     * @param name 注册时使用的 Bean 名称
     * @return 该名称对应的对象；singleton 为同一对外对象，prototype 为每次新建的对象
     * @throws edu.course.minispring.exception.NoSuchBeanException 名称未注册
     * @throws edu.course.minispring.exception.BeanCreationException 对象创建失败
     */
    Object getBean(String name);

    /**
     * 按类型获取唯一匹配的 Bean。
     *
     * @param type 请求的类型，通常是业务接口
     * @param <T>  请求的类型参数
     * @return 可赋给 {@code type} 的对象
     * @throws edu.course.minispring.exception.NoSuchBeanException 没有可赋值的候选
     * @throws edu.course.minispring.exception.AmbiguousBeanException 有多个可赋值的候选
     */
    <T> T getBean(Class<T> type);
}

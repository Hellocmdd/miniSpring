package edu.course.demo.venue;

/**
 * 场地登记业务的对外接口。
 *
 * <p>业务代码只依赖本接口，不依赖实现类；容器注册的是实现类，对外暴露与注入的是接口类型，
 * 这样框架才能在实现类上做接口代理。
 */
public interface VenueOperations {

    /**
     * 登记一次场地使用并通知活动负责人。
     *
     * @param activityId 活动标识，不能为空
     * @param room       场地名称，不能为空
     * @param leader     活动负责人，通知的接收者，不能为空
     * @return 回执文本，格式为 {@code 场地已登记:活动标识:场地名称}
     */
    String reserve(String activityId, String room, String leader);

    /**
     * 返回已登记的场地使用记录数。
     *
     * @return 当前已成功登记的记录条数
     */
    int getRegisteredCount();
}

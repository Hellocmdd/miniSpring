package edu.course.demo.library;

/**
 * 通知发送能力的业务接口。
 *
 * <p>与场地演示中的同名接口是各自模块内的独立契约：两个演示模块互不依赖，
 * 也不允许由框架模块提供业务接口。
 */
public interface NoticeSender {

    /**
     * 发送一条通知。
     *
     * @param recipient 接收者标识
     * @param message   通知正文
     * @throws NotificationFailedException 渠道明确报告发送失败
     */
    void send(String recipient, String message);
}

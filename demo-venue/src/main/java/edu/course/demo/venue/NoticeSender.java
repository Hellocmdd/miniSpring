package edu.course.demo.venue;

/**
 * 通知发送能力的业务接口。
 *
 * <p>业务只声明"把一条消息发给某人"，具体走邮件、短信还是别的渠道由装配时决定。
 * 新增渠道只需实现本接口，不需要修改场地登记流程。
 */
public interface NoticeSender {

    /**
     * 发送一条通知。
     *
     * @param recipient 接收者标识
     * @param message   通知正文
     */
    void send(String recipient, String message);
}

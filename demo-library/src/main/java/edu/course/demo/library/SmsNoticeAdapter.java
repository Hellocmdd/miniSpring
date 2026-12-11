package edu.course.demo.library;

import java.util.Objects;

/**
 * 短信适配器：把 {@link NoticeSender} 调用翻译成 {@link LegacySmsClient#pushText(String, String)}。
 *
 * <p>适配器模式下三方各自的契约都不必改动：业务只认 {@code send(recipient, message)}，
 * 第三方只提供 {@code pushText(phone, text)}，转换与失败映射集中在本类。
 *
 * @author 张展博（C 负责人：适配器模式实现，对接第三方 LegacySmsClient）
 */
public class SmsNoticeAdapter implements NoticeSender {

    private final LegacySmsClient client;

    /**
     * 创建适配器。
     *
     * @param client 被适配的第三方客户端
     */
    public SmsNoticeAdapter(LegacySmsClient client) {
        this.client = Objects.requireNonNull(client, "client 不能为空");
    }

    /**
     * 通过第三方短信通道发送通知。
     *
     * @param recipient 接收者标识，这里作为手机号使用
     * @param message   通知正文
     * @throws NotificationFailedException 第三方返回 {@code false}
     */
    @Override
    public void send(String recipient, String message) {
        if (!client.pushText(recipient, message)) {
            throw new NotificationFailedException("短信发送失败，接收者: " + recipient);
        }
    }
}

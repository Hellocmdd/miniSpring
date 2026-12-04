package edu.course.demo.library;

import java.util.ArrayList;
import java.util.List;

/**
 * 邮件通知发送器：只记录，不真正发送。
 *
 * <p>实现 {@link NoticeSender}，因此可以像任何通知渠道一样被注入监听器；
 * 同时对外暴露发送明细，供测试断言"发给了谁、内容是什么、发了几次"。
 */
public class EmailNoticeSender implements NoticeSender {

    private final List<SentNotice> notices = new ArrayList<>();

    /**
     * 记录一条通知。
     *
     * @param recipient 接收者标识
     * @param message   通知正文
     */
    @Override
    public void send(String recipient, String message) {
        notices.add(new SentNotice(recipient, message));
    }

    /**
     * 返回已发送通知的快照。
     *
     * @return 按发送顺序排列的不可变列表
     */
    public List<SentNotice> sentNotices() {
        return List.copyOf(notices);
    }

    /**
     * 返回已发送通知条数。
     *
     * @return 发送次数
     */
    public int sendCount() {
        return notices.size();
    }

    /**
     * 一条已发送通知。
     *
     * @param recipient 接收者标识
     * @param message   通知正文
     */
    public record SentNotice(String recipient, String message) {
    }
}

package edu.course.demo.venue;

import java.util.ArrayList;
import java.util.List;

/**
 * 邮件通知发送器：记录每次发送，供演示与测试断言，不真正连接任何邮件服务。
 *
 * <p>它实现了 {@link NoticeSender}，因此装配时既能作为通知能力被 {@link VenueService} 注入，
 * 也能被测试当作记录器读取"发给了谁、内容是什么、发了几次"。
 */
public class EmailNoticeSender implements NoticeSender {

    private final List<SentNotice> notices = new ArrayList<>();

    /**
     * 登记一条待发送通知。
     *
     * @param recipient 接收者标识
     * @param message   通知正文
     */
    @Override
    public void send(String recipient, String message) {
        notices.add(new SentNotice(recipient, message));
    }

    /**
     * 返回已发送通知的快照，顺序与发送顺序一致。
     *
     * @return 不可变通知列表
     */
    public List<SentNotice> sentNotices() {
        return List.copyOf(notices);
    }

    /**
     * 返回已发送的通知条数。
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

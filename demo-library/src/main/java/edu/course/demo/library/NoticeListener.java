package edu.course.demo.library;

import java.util.Objects;

/**
 * 通知监听器：借阅成功后给借阅者发一条通知。
 *
 * <p>它不参与借阅判定，也不引用任何渠道实现，只持有 {@link NoticeSender} 接口；
 * 因此切换邮件与短信时，本类不需要任何修改。
 */
public class NoticeListener implements BorrowEventListener {

    private final NoticeSender noticeSender;

    /**
     * 创建监听器。
     *
     * @param noticeSender 通知渠道
     */
    public NoticeListener(NoticeSender noticeSender) {
        this.noticeSender = Objects.requireNonNull(noticeSender, "noticeSender 不能为空");
    }

    /**
     * 发送借阅成功通知。
     *
     * @param event 借阅成功事件
     */
    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        BorrowRecord record = event.record();
        noticeSender.send(record.borrower(),
                "借阅成功:" + record.bookId() + ":" + record.loanDays() + "天");
    }
}

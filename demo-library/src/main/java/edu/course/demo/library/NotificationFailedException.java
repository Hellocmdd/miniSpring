package edu.course.demo.library;

/**
 * 通知发送失败异常。
 *
 * <p>只在"渠道明确报告失败"时抛出；借阅本身被拒绝属于正常业务结果，用 {@link BorrowOutcome} 表达。
 */
public class NotificationFailedException extends RuntimeException {

    /**
     * 创建异常。
     *
     * @param message 失败说明
     */
    public NotificationFailedException(String message) {
        super(message);
    }
}

package edu.course.demo.library;

/**
 * 借阅成功事件。
 *
 * <p>事件只携带最终确定的借阅记录，不携带"是否成功"之类的中间判断——能发布出来就必然成功。
 *
 * @param record 已写入存储的借阅记录
 */
public record BorrowSucceededEvent(BorrowRecord record) {
}

package edu.course.demo.library;

/**
 * 一次成功的借阅记录。
 *
 * <p>它只在借阅真正成功时创建：被拒绝的申请不产生记录，也不进入 {@link BorrowRecordStore}。
 *
 * @param borrower  借阅者标识
 * @param category  借阅者身份
 * @param bookId    图书标识
 * @param loanDays  实际借期天数
 */
public record BorrowRecord(String borrower, UserCategory category, String bookId, int loanDays) {
}

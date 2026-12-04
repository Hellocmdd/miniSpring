package edu.course.demo.library;

/**
 * 借阅流程模板：把"检查 → 定借期 → 改状态 → 存记录 → 发事件 → 返回结果"的固定顺序固化在这里。
 *
 * <p>变化点只有四个：书怎么找、借期怎么算、记录存到哪、成功后通知谁。子类只实现这四个步骤，
 * 无法打乱步骤顺序，也无法跳过"状态检查后才改状态"这类关键约束。
 */
public abstract class AbstractBorrowWorkflow {

    /**
     * 执行一次借阅申请。
     *
     * <p>返回 {@link BorrowOutcome} 而不是抛异常：可借性判断是正常业务分支，
     * 失败时书的状态、记录数与事件数都必须保持不变。
     *
     * @param request 借阅申请
     * @return 成功时带借期，失败时带原因
     */
    protected final BorrowOutcome executeBorrow(BorrowRequest request) {
        Book book = findBook(request.bookId());
        if (book == null) {
            return BorrowOutcome.rejected("图书不存在: " + request.bookId());
        }
        if (!book.state().canBeBorrowed()) {
            return BorrowOutcome.rejected("当前状态不可借: " + book.state().displayName());
        }
        int loanDays = determineLoanDays(request.category());
        book.markBorrowed();
        BorrowRecord record = new BorrowRecord(
                request.borrower(), request.category(), request.bookId(), loanDays);
        persistRecord(record);
        publishSucceeded(record);
        return BorrowOutcome.accepted(loanDays);
    }

    /**
     * 按标识查找图书。
     *
     * @param bookId 图书标识
     * @return 找到时返回图书，否则返回 {@code null}
     */
    protected abstract Book findBook(String bookId);

    /**
     * 计算借期天数。
     *
     * @param category 借阅者身份
     * @return 借期天数
     */
    protected abstract int determineLoanDays(UserCategory category);

    /**
     * 持久化一条成功借阅记录。
     *
     * @param record 借阅记录
     */
    protected abstract void persistRecord(BorrowRecord record);

    /**
     * 发布借阅成功事件。
     *
     * @param record 借阅记录
     */
    protected abstract void publishSucceeded(BorrowRecord record);
}

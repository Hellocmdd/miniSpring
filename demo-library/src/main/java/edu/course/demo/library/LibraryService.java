package edu.course.demo.library;

import edu.course.minispring.annotation.Monitored;

import java.util.Objects;

/**
 * 图书馆业务实现：借阅流程沿用模板，归还只做状态转换。
 *
 * <p>本类只做"把四个变化点接到具体组件上"的装配工作；判定、策略与通知都在各自的类里。
 * {@code borrow} 标注 {@link Monitored}，用于演示框架在接口代理上统一织入日志与计时。
 */
public class LibraryService extends AbstractBorrowWorkflow implements LibraryOperations {

    private final BookCatalog catalog;
    private final BorrowRecordStore recordStore;
    private final BorrowPolicyRouter policyRouter;
    private final BorrowEventPublisher eventPublisher;

    /**
     * 创建图书馆服务。
     *
     * @param catalog       图书目录
     * @param recordStore   借阅记录存储
     * @param policyRouter  借期策略路由器
     * @param eventPublisher 借阅成功事件发布器
     */
    public LibraryService(
            BookCatalog catalog,
            BorrowRecordStore recordStore,
            BorrowPolicyRouter policyRouter,
            BorrowEventPublisher eventPublisher) {
        this.catalog = Objects.requireNonNull(catalog, "catalog 不能为空");
        this.recordStore = Objects.requireNonNull(recordStore, "recordStore 不能为空");
        this.policyRouter = Objects.requireNonNull(policyRouter, "policyRouter 不能为空");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "eventPublisher 不能为空");
    }

    /**
     * 借阅一本书，被监控方法。
     *
     * @param request 借阅申请
     * @return 借阅结果
     */
    @Monitored
    @Override
    public BorrowOutcome borrow(BorrowRequest request) {
        return executeBorrow(request);
    }

    /**
     * 归还一本书：只有已借出的书可以归还。
     *
     * @param bookId 图书标识
     * @return 归还结果
     */
    @Override
    public ReturnOutcome returnBook(String bookId) {
        Book book = catalog.find(bookId);
        if (book == null) {
            return ReturnOutcome.rejected("图书不存在: " + bookId);
        }
        if (!book.state().canBeReturned()) {
            return ReturnOutcome.rejected("当前状态不可归还: " + book.state().displayName());
        }
        book.markReturned();
        return ReturnOutcome.ok();
    }

    @Override
    protected Book findBook(String bookId) {
        return catalog.find(bookId);
    }

    @Override
    protected int determineLoanDays(UserCategory category) {
        return policyRouter.loanDaysFor(category);
    }

    @Override
    protected void persistRecord(BorrowRecord record) {
        recordStore.add(record);
    }

    @Override
    protected void publishSucceeded(BorrowRecord record) {
        eventPublisher.publish(new BorrowSucceededEvent(record));
    }
}

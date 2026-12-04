package edu.course.demo.library;

/**
 * 图书馆业务对外接口。
 *
 * <p>容器注册实现类、对外暴露本接口，因此 {@code borrow} 可以被框架的接口代理增强。
 */
public interface LibraryOperations {

    /**
     * 申请借阅一本书。
     *
     * @param request 借阅申请
     * @return 成功时带借期，失败时带原因
     */
    BorrowOutcome borrow(BorrowRequest request);

    /**
     * 归还一本书。
     *
     * @param bookId 图书标识
     * @return 成功或失败原因
     */
    ReturnOutcome returnBook(String bookId);
}

package edu.course.demo.library;

import java.util.Objects;

/**
 * 借阅命令：把一次 {@link LibraryOperations#borrow} 请求连同参数封装成命令对象。
 */
public final class BorrowCommand implements LibraryCommand {

    private final LibraryOperations operations;
    private final BorrowRequest request;

    /**
     * 创建借阅命令。
     *
     * @param operations 图书馆业务接口，通常是容器返回的代理，不能为空
     * @param request    借阅申请，不能为空
     */
    public BorrowCommand(LibraryOperations operations, BorrowRequest request) {
        this.operations = Objects.requireNonNull(operations, "operations 不能为空");
        this.request = Objects.requireNonNull(request, "request 不能为空");
    }

    /**
     * 调用借阅业务并把业务结果转换为命令结果。
     *
     * @return 借出成功带借期，被拒带原因
     */
    @Override
    public CommandResult execute() {
        BorrowOutcome outcome = operations.borrow(request);
        return outcome.accepted()
                ? CommandResult.ok("借期 " + outcome.loanDays() + " 天")
                : CommandResult.failure(outcome.reason());
    }

    /**
     * 返回包含借阅者、身份和图书的描述。
     *
     * @return 命令描述
     */
    @Override
    public String description() {
        return "借阅 " + request.bookId() + "(" + request.borrower() + "/" + request.category() + ")";
    }
}

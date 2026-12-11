package edu.course.demo.library;

import java.util.Objects;

/**
 * 归还命令：把一次 {@link LibraryOperations#returnBook} 请求封装成命令对象。
 */
public final class ReturnCommand implements LibraryCommand {

    private final LibraryOperations operations;
    private final String bookId;

    /**
     * 创建归还命令。
     *
     * @param operations 图书馆业务接口，通常是容器返回的代理，不能为空
     * @param bookId     要归还的图书标识，不能为空
     */
    public ReturnCommand(LibraryOperations operations, String bookId) {
        this.operations = Objects.requireNonNull(operations, "operations 不能为空");
        this.bookId = Objects.requireNonNull(bookId, "bookId 不能为空");
    }

    /**
     * 调用归还业务并把业务结果转换为命令结果。
     *
     * @return 归还成功或带拒绝原因
     */
    @Override
    public CommandResult execute() {
        ReturnOutcome outcome = operations.returnBook(bookId);
        return outcome.accepted()
                ? CommandResult.ok("归还成功")
                : CommandResult.failure(outcome.reason());
    }

    /**
     * 返回包含图书标识的描述。
     *
     * @return 命令描述
     */
    @Override
    public String description() {
        return "归还 " + bookId;
    }
}

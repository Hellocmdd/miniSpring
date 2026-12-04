package edu.course.demo.library;

import java.util.Objects;

/**
 * 图书：业务对象，由业务代码直接创建，不经过容器。
 *
 * <p>状态转换只暴露语义方法（{@link #markBorrowed()}、{@link #markReturned()}），
 * 不暴露 setter，防止调用方跳过状态校验直接把书改成任意状态。
 */
public final class Book {

    private final String bookId;
    private final String title;
    private BookState state = AvailableState.INSTANCE;

    /**
     * 创建一本可借状态的书。
     *
     * @param bookId 图书标识，不能为空
     * @param title  书名，不能为空
     */
    public Book(String bookId, String title) {
        this.bookId = requireText(bookId, "bookId");
        this.title = requireText(title, "title");
    }

    /**
     * 返回图书标识。
     *
     * @return 图书标识
     */
    public String bookId() {
        return bookId;
    }

    /**
     * 返回书名。
     *
     * @return 书名
     */
    public String title() {
        return title;
    }

    /**
     * 返回当前状态。
     *
     * @return 当前图书状态
     */
    public BookState state() {
        return state;
    }

    /**
     * 把书从可借转为已借出。
     *
     * @throws IllegalStateException 当前状态不是可借
     */
    public void markBorrowed() {
        if (!state.canBeBorrowed()) {
            throw new IllegalStateException("图书 " + bookId + " 当前状态为 " + state.displayName() + "，不能借出");
        }
        state = BorrowedState.INSTANCE;
    }

    /**
     * 把书从已借出恢复为可借。
     *
     * @throws IllegalStateException 当前状态不是已借出
     */
    public void markReturned() {
        if (!state.canBeReturned()) {
            throw new IllegalStateException("图书 " + bookId + " 当前状态为 " + state.displayName() + "，不能归还");
        }
        state = AvailableState.INSTANCE;
    }

    /**
     * 把可借状态的书送修，进入维护中；维护中的书不能借阅。
     *
     * <p>只允许从可借状态发起：已借出的书若直接进维护，会丢失借阅记录与归还路径。
     *
     * @throws IllegalStateException 当前状态不是可借
     */
    public void markMaintenance() {
        if (!state.canBeBorrowed()) {
            throw new IllegalStateException("图书 " + bookId + " 当前状态为 " + state.displayName() + "，不能送修");
        }
        state = MaintenanceState.INSTANCE;
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " 不能为空");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " 不能为空白");
        }
        return value;
    }
}

package edu.course.demo.library;

import java.util.Objects;

/**
 * 借阅申请。
 *
 * @param borrower 借阅者标识
 * @param category 借阅者身份，决定借期
 * @param bookId   图书标识
 */
public record BorrowRequest(String borrower, UserCategory category, String bookId) {

    /**
     * 校验申请内容完整。
     *
     * @throws IllegalArgumentException 标识为空白或身份为空
     */
    public BorrowRequest {
        borrower = requireText(borrower, "borrower");
        bookId = requireText(bookId, "bookId");
        Objects.requireNonNull(category, "category 不能为空");
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " 不能为空");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " 不能为空白");
        }
        return value;
    }
}

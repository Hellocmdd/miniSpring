package edu.course.demo.library;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 图书目录：保存图书对象，按标识查找。
 *
 * <p>它本身是容器管理的 Bean（单例），而 {@link Book} 是普通业务对象，由业务代码创建后通过
 * {@link #add(Book)} 放入目录。容器只负责装配目录，不负责图书数据。
 */
public class BookCatalog {

    private final Map<String, Book> books = new LinkedHashMap<>();

    /**
     * 加入一本图书。
     *
     * @param book 图书对象
     * @throws IllegalArgumentException 标识已存在
     */
    public void add(Book book) {
        if (books.putIfAbsent(book.bookId(), book) != null) {
            throw new IllegalArgumentException("图书标识重复: " + book.bookId());
        }
    }

    /**
     * 按标识查找图书。
     *
     * @param bookId 图书标识
     * @return 找到时返回图书，否则返回 {@code null}
     */
    public Book find(String bookId) {
        return books.get(bookId);
    }

    /**
     * 返回目录中的图书数量。
     *
     * @return 图书总数
     */
    public int size() {
        return books.size();
    }
}

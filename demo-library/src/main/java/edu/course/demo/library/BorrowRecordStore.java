package edu.course.demo.library;

import java.util.ArrayList;
import java.util.List;

/**
 * 借阅记录存储：内存实现，只追加，不修改历史。
 *
 * <p>记录不带主键，也不做去重检查。成功借阅才写入（由模板方法保证），因此记录条数就是成功次数；
 * 同一个图书标识在不同时间被不同人借走时，会自然形成多条记录。
 */
public class BorrowRecordStore {

    private final List<BorrowRecord> records = new ArrayList<>();

    /**
     * 追加一条成功借阅记录。
     *
     * @param record 借阅记录
     */
    public void add(BorrowRecord record) {
        records.add(record);
    }

    /**
     * 返回当前记录数。
     *
     * @return 成功借阅次数
     */
    public int count() {
        return records.size();
    }

    /**
     * 返回记录快照，顺序与写入顺序一致。
     *
     * @return 不可变记录列表
     */
    public List<BorrowRecord> records() {
        return List.copyOf(records);
    }
}

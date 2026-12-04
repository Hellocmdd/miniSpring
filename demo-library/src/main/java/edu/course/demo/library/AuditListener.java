package edu.course.demo.library;

import java.util.ArrayList;
import java.util.List;

/**
 * 审计监听器：把每次借阅成功写成一行审计文本。
 *
 * <p>与通知监听器一样只是观察者；两者互不感知，新增第三个观察者不需要改动任何已有类。
 */
public class AuditListener implements BorrowEventListener {

    private final List<String> auditLines = new ArrayList<>();

    /**
     * 记录一行审计文本。
     *
     * @param event 借阅成功事件
     */
    @Override
    public void onBorrowSucceeded(BorrowSucceededEvent event) {
        BorrowRecord record = event.record();
        auditLines.add(record.borrower() + "|" + record.category() + "|"
                + record.bookId() + "|" + record.loanDays());
    }

    /**
     * 返回审计行快照。
     *
     * @return 按写入顺序排列的不可变列表
     */
    public List<String> auditLines() {
        return List.copyOf(auditLines);
    }

    /**
     * 返回审计行数。
     *
     * @return 记录条数
     */
    public int count() {
        return auditLines.size();
    }
}

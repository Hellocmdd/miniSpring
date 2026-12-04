package edu.course.demo.library;

/**
 * 借阅成功事件监听器。
 *
 * <p>观察者角色：实现者只关心"借阅成功后要做什么"，不参与借阅判定，也不知道谁发布了事件。
 */
public interface BorrowEventListener {

    /**
     * 处理一次借阅成功事件。
     *
     * @param event 借阅成功事件
     */
    void onBorrowSucceeded(BorrowSucceededEvent event);
}

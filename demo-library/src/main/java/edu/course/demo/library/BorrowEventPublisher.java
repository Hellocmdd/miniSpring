package edu.course.demo.library;

import java.util.ArrayList;
import java.util.List;

/**
 * 借阅成功事件发布器：同步通知所有已注册监听器。
 *
 * <p>发布器维护自己的监听器列表，由业务装配入口（演示或测试）决定挂哪些监听器；
 * 发布使用快照遍历，监听器在回调中增删监听器不会破坏本次遍历。
 *
 * <p>每次成功借阅只允许发布一次，发布次数由 {@link #publishCount()} 暴露，便于断言"没有重复通知"。
 */
public class BorrowEventPublisher {

    private final List<BorrowEventListener> listeners = new ArrayList<>();
    private int publishCount;

    /**
     * 注册监听器。
     *
     * @param listener 监听器，按注册顺序接收事件
     */
    public void addListener(BorrowEventListener listener) {
        listeners.add(listener);
    }

    /**
     * 同步发布一次借阅成功事件。
     *
     * @param event 借阅成功事件
     */
    public void publish(BorrowSucceededEvent event) {
        publishCount++;
        for (BorrowEventListener listener : List.copyOf(listeners)) {
            listener.onBorrowSucceeded(event);
        }
    }

    /**
     * 返回累计发布次数。
     *
     * @return 发布次数
     */
    public int publishCount() {
        return publishCount;
    }
}

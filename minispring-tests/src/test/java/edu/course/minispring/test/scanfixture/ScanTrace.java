package edu.course.minispring.test.scanfixture;

import java.util.ArrayList;
import java.util.List;

/**
 * 扫描用例的共享轨迹：记录构造、初始化、目标调用与销毁的先后顺序。
 *
 * <p>本类不标注 {@code @Component}，用于验证扫描器不会登记未标注的类。
 */
public final class ScanTrace {

    private static final List<String> EVENTS = new ArrayList<>();

    private ScanTrace() {
    }

    /**
     * 追加一个轨迹事件。
     *
     * @param event 事件文本，约定为"阶段:对象"形式
     */
    public static void record(String event) {
        EVENTS.add(event);
    }

    /**
     * 返回轨迹快照。
     *
     * @return 不可变副本
     */
    public static List<String> events() {
        return List.copyOf(EVENTS);
    }

    /**
     * 清空轨迹，保证测试之间不共享可变状态。
     */
    public static void clear() {
        EVENTS.clear();
    }
}

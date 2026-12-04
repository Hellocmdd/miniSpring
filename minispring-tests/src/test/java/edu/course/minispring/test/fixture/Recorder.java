package edu.course.minispring.test.fixture;

import java.util.ArrayList;
import java.util.List;

/**
 * 测试记录器：把事件按发生顺序记录下来，供断言轨迹与顺序。
 *
 * <p>作为容器 Bean 注册时只应注册一次，业务替身通过构造器注入拿到同一个实例。
 */
public class Recorder {

    private final List<String> events = new ArrayList<>();

    /**
     * 创建空记录器。
     */
    public Recorder() {
        // 无状态创建：事件列表只属于本实例。
    }

    /**
     * 记录一个事件。
     *
     * @param event 事件文本，约定为"阶段:对象"形式
     */
    public void record(String event) {
        events.add(event);
    }

    /**
     * 返回事件快照。
     *
     * @return 不可变副本
     */
    public List<String> events() {
        return List.copyOf(events);
    }

    /**
     * 统计以指定前缀开头的事件数量。
     *
     * @param prefix 事件前缀
     * @return 匹配数量
     */
    public long count(String prefix) {
        return events.stream().filter(event -> event.startsWith(prefix)).count();
    }
}

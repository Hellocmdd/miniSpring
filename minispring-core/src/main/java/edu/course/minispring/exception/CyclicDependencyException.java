package edu.course.minispring.exception;

import java.util.List;

/**
 * 构造器依赖形成环（例如 A → B → A）时抛出。
 *
 * <p>容器不尝试自动解决循环依赖，只负责给出完整路径。抛出前必须把创建路径上的标记复位，
 * 使失败之后重新请求不会误判，也不会留下半初始化对象。
 */
public class CyclicDependencyException extends MiniSpringException {

    private final List<String> path;

    /**
     * 构造循环依赖异常。
     *
     * @param path 从环的入口到再次出现的 Bean 名称，例如 {@code [a, b, a]}
     */
    public CyclicDependencyException(List<String> path) {
        super("检测到构造器循环依赖：" + String.join(" -> ", path));
        this.path = List.copyOf(path);
    }

    /**
     * 返回完整的循环路径。
     *
     * @return 不可变路径，首尾为同一个 Bean 名称
     */
    public List<String> path() {
        return path;
    }
}

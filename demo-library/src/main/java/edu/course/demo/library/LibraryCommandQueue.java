package edu.course.demo.library;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * 内存命令队列：按入队顺序执行命令，单条失败被记录后继续执行下一条。
 *
 * <p>这是任务书进阶选做 A 的顺序执行器，不实现撤销、回滚、异步、数据库或事务。
 * 业务正常拒绝由 {@link CommandResult} 表达；执行器额外捕获运行时异常并转成失败记录，
 * 防止意外故障中断整批请求。
 */
public final class LibraryCommandQueue {

    private final Deque<LibraryCommand> pending = new ArrayDeque<>();
    private final List<Execution> history = new ArrayList<>();

    /**
     * 一条执行记录，把命令描述与结果绑定在一起。
     *
     * @param description 命令描述
     * @param result      执行结果
     */
    public record Execution(String description, CommandResult result) {
    }

    /**
     * 在队尾暂存一条命令；本方法不执行命令。
     *
     * @param command 要暂存的命令，不能为空
     */
    public void enqueue(LibraryCommand command) {
        pending.addLast(Objects.requireNonNull(command, "command 不能为空"));
    }

    /**
     * 返回尚未执行的命令数量。
     *
     * @return 待执行命令数
     */
    public int pendingCount() {
        return pending.size();
    }

    /**
     * 顺序执行并清空待执行队列。
     *
     * @return 本轮执行记录，顺序与入队顺序一致；命令抛出的运行时异常记为失败记录
     */
    public List<Execution> executeAll() {
        List<Execution> round = new ArrayList<>();
        while (!pending.isEmpty()) {
            LibraryCommand command = pending.removeFirst();
            CommandResult result;
            try {
                result = command.execute();
            } catch (RuntimeException exception) {
                result = CommandResult.failure("执行异常: " + exception.getMessage());
            }
            Execution execution = new Execution(command.description(), result);
            history.add(execution);
            round.add(execution);
        }
        return List.copyOf(round);
    }

    /**
     * 返回该执行器创建以来的全部执行记录。
     *
     * @return 不可变的历史记录副本
     */
    public List<Execution> executions() {
        return List.copyOf(history);
    }
}

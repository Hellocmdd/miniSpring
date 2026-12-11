package edu.course.demo.library;

import java.util.Objects;

/**
 * 命令执行结果：成功或失败都保留可读消息，便于队列逐条记录。
 *
 * @param success 是否执行成功
 * @param message 成功说明或失败原因；成功时也不能为 {@code null}
 */
public record CommandResult(boolean success, String message) {

    /**
     * 校验结果消息存在，失败时调用方能稳定读取原因。
     */
    public CommandResult {
        Objects.requireNonNull(message, "message 不能为空");
    }

    /**
     * 构造成功结果。
     *
     * @param message 成功说明
     * @return 成功结果
     */
    public static CommandResult ok(String message) {
        return new CommandResult(true, message);
    }

    /**
     * 构造失败结果。
     *
     * @param message 失败原因
     * @return 失败结果
     */
    public static CommandResult failure(String message) {
        return new CommandResult(false, message);
    }
}

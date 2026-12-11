package edu.course.demo.library;

/**
 * 可暂存的图书业务命令：把"一次请求"封装成对象，供内存执行器统一顺序执行。
 *
 * <p>任务书进阶选做 A 不要求撤销、回滚、异步或事务，因此接口只暴露执行与描述两个动作。
 * 业务拒绝（如图书已借出）由 {@link CommandResult} 表达，不通过异常打断队列。
 */
public interface LibraryCommand {

    /**
     * 执行一次业务请求。
     *
     * @return 成功或失败的结果；实现不应把正常业务拒绝抛成异常
     */
    CommandResult execute();

    /**
     * 返回用于执行记录的可读描述。
     *
     * @return 命令描述，不能为 {@code null}
     */
    String description();
}

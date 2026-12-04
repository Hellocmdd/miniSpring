package edu.course.demo.library;

/**
 * 图书状态（状态模式）：每个状态自己回答"能不能借、能不能还"。
 *
 * <p>{@link Book} 只持有当前状态并在动作完成后替换成下一个状态，不写 {@code if}/{@code switch}
 * 分支，因此新增状态只需要新增实现类，不改已有代码。状态对象无数据、可共享，
 * 三个实现各自用 {@code INSTANCE} 常量暴露，避免重复创建。
 *
 * <p>允许的转换：{@link AvailableState} → {@link BorrowedState} → {@link AvailableState}；
 * {@link AvailableState} → {@link MaintenanceState}。维护中的书没有任何出向转换：
 * 送修期间不允许借阅，也不存在"归还"语义。
 *
 * @see Book#state()
 */
public interface BookState {

    /**
     * 面向使用者的状态名称，会出现在错误消息与演示输出中。
     *
     * @return 中文状态名，例如"可借"
     */
    String displayName();

    /**
     * 当前状态是否允许借出。
     *
     * @return 允许借出返回 {@code true}
     */
    boolean canBeBorrowed();

    /**
     * 当前状态是否允许归还。
     *
     * @return 允许归还返回 {@code true}
     */
    boolean canBeReturned();
}

package edu.course.demo.library;

/**
 * 已借出状态：不允许再次借出，允许归还。
 *
 * <p>对应任务书 B04、B05：重复借阅被拒绝；只有已借出的书能归还。
 */
public final class BorrowedState implements BookState {

    /**
     * 共享实例：状态对象无数据，全局一个即可。
     */
    public static final BorrowedState INSTANCE = new BorrowedState();

    private BorrowedState() {
    }

    /**
     * 返回状态名称。
     *
     * @return 固定为"已借出"
     */
    @Override
    public String displayName() {
        return "已借出";
    }

    /**
     * 已借出的书不能被再次借出。
     *
     * @return 固定为 {@code false}
     */
    @Override
    public boolean canBeBorrowed() {
        return false;
    }

    /**
     * 已借出的书允许归还。
     *
     * @return 固定为 {@code true}
     */
    @Override
    public boolean canBeReturned() {
        return true;
    }
}

package edu.course.demo.library;

/**
 * 可借状态：允许借出，不允许归还。
 *
 * <p>对应任务书 B02：只有可借状态的书能被借出。这是新建图书的默认状态。
 */
public final class AvailableState implements BookState {

    /**
     * 共享实例：状态对象无数据，全局一个即可。
     */
    public static final AvailableState INSTANCE = new AvailableState();

    private AvailableState() {
    }

    /**
     * 返回状态名称。
     *
     * @return 固定为"可借"
     */
    @Override
    public String displayName() {
        return "可借";
    }

    /**
     * 可借状态允许借出。
     *
     * @return 固定为 {@code true}
     */
    @Override
    public boolean canBeBorrowed() {
        return true;
    }

    /**
     * 可借状态没有"归还"语义。
     *
     * @return 固定为 {@code false}
     */
    @Override
    public boolean canBeReturned() {
        return false;
    }
}

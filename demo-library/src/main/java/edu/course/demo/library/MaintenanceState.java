package edu.course.demo.library;

/**
 * 维护中状态：既不能借出，也不能归还。
 *
 * <p>对应任务书 V08 的"维护中不可借"场景：送修期间图书不参与借阅流程，
 * 且没有出向转换——维护结束后由业务重新建一本或补一条显式转换，不在本状态内部隐式恢复。
 */
public final class MaintenanceState implements BookState {

    /**
     * 共享实例：状态对象无数据，全局一个即可。
     */
    public static final MaintenanceState INSTANCE = new MaintenanceState();

    private MaintenanceState() {
    }

    /**
     * 返回状态名称。
     *
     * @return 固定为"维护中"
     */
    @Override
    public String displayName() {
        return "维护中";
    }

    /**
     * 维护中的书不能借出。
     *
     * @return 固定为 {@code false}
     */
    @Override
    public boolean canBeBorrowed() {
        return false;
    }

    /**
     * 维护中的书没有"归还"语义。
     *
     * @return 固定为 {@code false}
     */
    @Override
    public boolean canBeReturned() {
        return false;
    }
}

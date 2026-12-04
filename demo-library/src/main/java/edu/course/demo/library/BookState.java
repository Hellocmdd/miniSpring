package edu.course.demo.library;

/**
 * 图书状态：可借、已借出、维护中。
 *
 * <p>三个常量与各自的判定能力放在一起，使"某状态下能否借/能否还"只有一处定义；
 * 新增状态时必须同时补齐这两个判断，编译器会强制补全 switch，避免漏分支。
 */
public enum BookState {

    /** 可借：仅该状态允许借出。 */
    AVAILABLE("可借"),

    /** 已借出：仅该状态允许归还。 */
    BORROWED("已借出"),

    /** 维护中：既不接受借出也不接受归还。 */
    MAINTENANCE("维护中");

    private final String displayName;

    BookState(String displayName) {
        this.displayName = displayName;
    }

    /**
     * 返回中文显示名，用于回执与异常消息。
     *
     * @return 状态的中文名称
     */
    public String displayName() {
        return displayName;
    }

    /**
     * 判断当前状态是否允许借出。
     *
     * @return 仅 {@link #AVAILABLE} 返回 {@code true}
     */
    public boolean canBeBorrowed() {
        return this == AVAILABLE;
    }

    /**
     * 判断当前状态是否允许归还。
     *
     * @return 仅 {@link #BORROWED} 返回 {@code true}
     */
    public boolean canBeReturned() {
        return this == BORROWED;
    }
}

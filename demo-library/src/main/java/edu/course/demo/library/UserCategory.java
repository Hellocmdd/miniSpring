package edu.course.demo.library;

/**
 * 借阅者身份：决定借期长短。
 *
 * <p>把"身份 → 天数"的映射放在常量上，策略实现只需读取它，避免在多个类里重复写 14 和 30。
 */
public enum UserCategory {

    /** 学生：借期 14 天。 */
    STUDENT(14),

    /** 教师：借期 30 天。 */
    TEACHER(30);

    private final int loanDays;

    UserCategory(int loanDays) {
        this.loanDays = loanDays;
    }

    /**
     * 返回该身份的默认借期天数。
     *
     * @return 学生 14，教师 30
     */
    public int loanDays() {
        return loanDays;
    }
}

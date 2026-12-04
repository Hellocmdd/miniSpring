package edu.course.demo.library;

/**
 * 借期策略：一个身份对应一种借期算法。
 *
 * <p>策略以接口形式声明，路由器只认识本接口。新增身份或特殊借期规则时新增实现并注册，
 * 借阅流程不需要改动任何一个字符。
 */
public interface BorrowPolicy {

    /**
     * 返回本策略适用的身份。
     *
     * @return 借阅者身份
     */
    UserCategory category();

    /**
     * 计算借期。
     *
     * @return 借期天数，必须为正数
     */
    int loanDays();
}

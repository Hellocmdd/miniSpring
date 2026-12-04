package edu.course.demo.library;

/**
 * 借阅结果：接受时带借期，拒绝时带原因。
 *
 * <p>用显式结果代替抛异常，是因为"拒绝"属于正常业务分支，调用方需要稳定地读原因，
 * 而不是解析异常消息。
 *
 * @param accepted 是否借出成功
 * @param loanDays 借期天数；拒绝时为 0
 * @param reason   拒绝原因；成功时为空字符串
 */
public record BorrowOutcome(boolean accepted, int loanDays, String reason) {

    /**
     * 构造成功结果。
     *
     * @param loanDays 借期天数
     * @return 成功结果
     */
    public static BorrowOutcome accepted(int loanDays) {
        return new BorrowOutcome(true, loanDays, "");
    }

    /**
     * 构造拒绝结果。
     *
     * @param reason 拒绝原因
     * @return 拒绝结果
     */
    public static BorrowOutcome rejected(String reason) {
        return new BorrowOutcome(false, 0, reason);
    }
}

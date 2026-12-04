package edu.course.demo.library;

/**
 * 归还结果。
 *
 * @param accepted 是否归还成功
 * @param reason   拒绝原因；成功时为空字符串
 */
public record ReturnOutcome(boolean accepted, String reason) {

    /**
     * 构造成功结果。
     *
     * @return 成功结果
     */
    public static ReturnOutcome ok() {
        return new ReturnOutcome(true, "");
    }

    /**
     * 构造拒绝结果。
     *
     * @param reason 拒绝原因
     * @return 拒绝结果
     */
    public static ReturnOutcome rejected(String reason) {
        return new ReturnOutcome(false, reason);
    }
}

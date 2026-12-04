package edu.course.minispring;

/**
 * 容器对外 {@code getBean} 请求的只读统计快照。
 *
 * <p>统计范围只包含应用代码对容器发起的显式请求：{@code getBean(String)} 与
 * {@code getBean(Class)} 每次各计一次；框架内部为解析构造器依赖而发起的递归获取不计数。
 * 无论成功还是失败都要计数，且失败时原异常照常抛出，统计不得吞掉异常。
 *
 * <p>三者恒满足 {@code totalRequests == successfulRequests + failedRequests}。
 *
 * @param totalRequests      对外请求总数
 * @param successfulRequests 成功返回对象的请求数
 * @param failedRequests     抛出异常的请求数
 */
public record BeanAccessStats(int totalRequests, int successfulRequests, int failedRequests) {

    /**
     * 校验统计值自洽且非负。
     *
     * @throws IllegalArgumentException 计数为负，或总数不等于成功数与失败数之和
     */
    public BeanAccessStats {
        if (totalRequests < 0 || successfulRequests < 0 || failedRequests < 0) {
            throw new IllegalArgumentException("统计计数不能为负数");
        }
        if (totalRequests != successfulRequests + failedRequests) {
            throw new IllegalArgumentException(
                    "统计不自洽：total=" + totalRequests
                            + "，successful=" + successfulRequests
                            + "，failed=" + failedRequests);
        }
    }
}

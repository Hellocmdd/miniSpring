package edu.course.demo.library;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * 借期路由器：按身份选择 {@link BorrowPolicy}。
 *
 * <p>路由器是策略模式中的上下文角色——它不知道任何具体算法，只做"身份 → 策略"的查表。
 * 缺少对应策略时立刻失败，而不是退化成某个默认天数，避免悄悄给错借期。
 */
public class BorrowPolicyRouter {

    private final Map<UserCategory, BorrowPolicy> policies = new EnumMap<>(UserCategory.class);

    /**
     * 创建含默认两条策略（学生 14 天、教师 30 天）的路由器。
     *
     * <p>只保留一个 public 构造器：容器要求每个注册类恰好一个 public 构造器，
     * 追加自定义策略请使用 {@link #register(BorrowPolicy)}，而不是第二个构造器。
     */
    public BorrowPolicyRouter() {
        register(new StudentBorrowPolicy());
        register(new TeacherBorrowPolicy());
    }

    /**
     * 注册或替换一条策略。
     *
     * @param policy 借期策略
     */
    public void register(BorrowPolicy policy) {
        Objects.requireNonNull(policy, "policy 不能为空");
        policies.put(policy.category(), policy);
    }

    /**
     * 计算指定身份的借期。
     *
     * @param category 借阅者身份
     * @return 借期天数
     * @throws IllegalStateException 该身份没有对应策略
     */
    public int loanDaysFor(UserCategory category) {
        BorrowPolicy policy = policies.get(Objects.requireNonNull(category, "category 不能为空"));
        if (policy == null) {
            throw new IllegalStateException("缺少身份 " + category + " 的借期策略");
        }
        return policy.loanDays();
    }
}

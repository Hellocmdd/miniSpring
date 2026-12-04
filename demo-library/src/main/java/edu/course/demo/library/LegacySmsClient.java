package edu.course.demo.library;

import java.util.ArrayList;
import java.util.List;

/**
 * 第三方短信客户端：课堂提供的既有类，禁止修改。
 *
 * <p>它是 {@code final} 类，方法签名固定，且返回值是 {@code boolean} 而不是异常；
 * 业务接口 {@link NoticeSender} 与它并不一致，这正是需要适配器的原因。
 *
 * <p>本实现不联网：每次调用只记录参数并按构造时指定的结果返回，便于演示成功与失败两条路径。
 */
public final class LegacySmsClient {

    private boolean pushSucceeds = true;
    private final List<Push> pushes = new ArrayList<>();

    /**
     * 创建客户端，默认每次推送都成功。
     *
     * <p>只保留一个 public 构造器，因为它需要被容器当作 Bean 注册（容器要求唯一 public 构造器）。
     */
    public LegacySmsClient() {
    }

    /**
     * 设置模拟的推送结果。
     *
     * <p>仅供演示与测试模拟第三方返回 {@code false} 的场景，不属于原第三方契约的一部分。
     *
     * @param pushSucceeds 后续推送是否成功
     */
    public void setPushSucceeds(boolean pushSucceeds) {
        this.pushSucceeds = pushSucceeds;
    }

    /**
     * 推送一条短信。
     *
     * @param phone 手机号
     * @param text  短信正文
     * @return 是否推送成功
     */
    public boolean pushText(String phone, String text) {
        pushes.add(new Push(phone, text));
        return pushSucceeds;
    }

    /**
     * 返回已发起的推送快照，用于证明"第三方被调用了几次、参数是什么"。
     *
     * @return 按调用顺序排列的不可变列表
     */
    public List<Push> pushes() {
        return List.copyOf(pushes);
    }

    /**
     * 一次短信推送。
     *
     * @param phone 手机号
     * @param text  短信正文
     */
    public record Push(String phone, String text) {
    }
}

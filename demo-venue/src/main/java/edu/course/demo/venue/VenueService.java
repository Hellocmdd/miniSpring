package edu.course.demo.venue;

import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.annotation.Qualifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 场地登记业务实现。
 *
 * <p>实现刻意保持"纯业务"：没有日志、没有计时、没有来源判断。记录与通知按任务书固定顺序执行
 * （先保存记录，再生成回执，最后把同一回执发给负责人），这样失败发生在哪一步是明确的。
 *
 * <p>{@code reserve} 标注 {@link Monitored}，执行"保存 → 回执 → 通知 → 返回回执"；
 * 通知渠道由构造器上的 {@link Qualifier} 固定为 {@code emailNotice}，切换渠道只需要换注册的 Bean，
 * 不需要改本类。
 *
 * @author 张展博（C 负责人：demo-venue 场地登记业务装配）
 */
public class VenueService implements VenueOperations {

    private final NoticeSender noticeSender;
    private final List<String> registrations = new ArrayList<>();

    /**
     * 创建场地登记服务。
     *
     * @param noticeSender 通知渠道，必须由容器按名称 {@code emailNotice} 注入
     */
    public VenueService(@Qualifier("emailNotice") NoticeSender noticeSender) {
        this.noticeSender = Objects.requireNonNull(noticeSender, "noticeSender 不能为空");
    }

    /**
     * 登记场地使用并通知负责人。
     *
     * @param activityId 活动标识
     * @param room       场地名称
     * @param leader     活动负责人
     * @return 与发送内容一致的回执
     */
    @Monitored
    @Override
    public String reserve(String activityId, String room, String leader) {
        String registration = activityId + ":" + room;
        registrations.add(registration);
        String receipt = "场地已登记:" + registration;
        noticeSender.send(leader, receipt);
        return receipt;
    }

    /**
     * 返回已登记记录数。
     *
     * @return 记录条数
     */
    @Override
    public int getRegisteredCount() {
        return registrations.size();
    }
}

package edu.course.demo.venue;

import edu.course.minispring.BeanAccessStats;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;

/**
 * 场地登记演示入口：手动装配容器并跑通 V01 场景。
 *
 * <p>运行命令（在项目根目录）：
 * <pre>{@code
 * mvn -B -q -DskipTests compile
 * java -cp "minispring-core\target\classes;demo-venue\target\classes" edu.course.demo.venue.VenueDemo
 * }</pre>
 *
 * <p>演示内容：注册通知渠道与业务服务 → 启动 → 按接口类型获取 → 登记活动 A-801 的场地 →
 * 打印回执、登记数、通知明细与访问统计 → 关闭容器。
 */
public final class VenueDemo {

    private VenueDemo() {
    }

    /**
     * 演示程序入口。
     *
     * @param args 未使用
     */
    public static void main(String[] args) {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("emailNotice", EmailNoticeSender.class, ScopeType.SINGLETON);
            context.register("venueService", VenueService.class, ScopeType.SINGLETON);
            context.start();

            VenueOperations venue = context.getBean(VenueOperations.class);
            String receipt = venue.reserve("A-801", "教学楼201", "小林");

            System.out.println("回执：" + receipt);
            System.out.println("登记数：" + venue.getRegisteredCount());

            EmailNoticeSender sender = context.getBean(EmailNoticeSender.class);
            System.out.println("通知数：" + sender.sendCount());
            for (EmailNoticeSender.SentNotice notice : sender.sentNotices()) {
                System.out.println("通知：" + notice.recipient() + " <- " + notice.message());
            }

            BeanAccessStats stats = context.getBeanAccessStats();
            System.out.println("获取统计：总计=" + stats.totalRequests()
                    + "，成功=" + stats.successfulRequests()
                    + "，失败=" + stats.failedRequests());
        }
    }
}

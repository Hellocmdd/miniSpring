package edu.course.demo.venue;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 场地预约验收测试（对应 V01–V02 与 6.1）。
 */
class VenueTest {

    @Test
    void V01_预约生成回执并保存登记记录且向负责人发通知() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("emailNotice", EmailNoticeSender.class, ScopeType.SINGLETON);
            context.register("venueService", VenueService.class, ScopeType.SINGLETON);
            context.start();

            VenueOperations operations = context.getBean(VenueOperations.class);
            String receipt = operations.reserve("A-801", "教学楼201", "小林");

            assertEquals("场地已登记:A-801:教学楼201", receipt);
            assertEquals(1, operations.getRegisteredCount());

            EmailNoticeSender sender = context.getBean(EmailNoticeSender.class);
            assertEquals(1, sender.sendCount());
            EmailNoticeSender.SentNotice notice = sender.sentNotices().get(0);
            assertEquals("小林", notice.recipient());
            assertEquals(receipt, notice.message());
        }
    }

    @Test
    void V02_两次获取场地服务是同一实例且被监控增强() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("emailNotice", EmailNoticeSender.class, ScopeType.SINGLETON);
            context.register("venueService", VenueService.class, ScopeType.SINGLETON);
            context.start();

            VenueOperations first = context.getBean(VenueOperations.class);
            VenueOperations second = context.getBean(VenueOperations.class);

            assertSame(first, second);
            assertTrue(Proxy.isProxyClass(first.getClass()), "业务接口应拿到 JDK 代理");
        }
    }
}

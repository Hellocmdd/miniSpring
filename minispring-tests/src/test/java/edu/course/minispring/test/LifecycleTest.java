package edu.course.minispring.test;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;
import edu.course.minispring.test.fixture.LifecycleBeans;
import edu.course.minispring.test.fixture.Recorder;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 生命周期测试：初始化次数、销毁逆序、重复关闭与初始化失败（对应 T08 与 4.3）。
 */
class LifecycleTest {

    @Test
    void T08_销毁按初始化完成顺序逆序执行且重复关闭不重复释放() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("recorder", Recorder.class, ScopeType.SINGLETON);
        context.register("greeting", LifecycleBeans.GreetingService.class, ScopeType.SINGLETON);
        context.register("second", LifecycleBeans.SecondService.class, ScopeType.SINGLETON);
        context.start();

        context.getBean(LifecycleBeans.Greeting.class);
        context.getBean(LifecycleBeans.SecondService.class);
        Recorder recorder = context.getBean(Recorder.class);

        context.close();

        List<String> lifecycleEvents = recorder.events().stream()
                .filter(event -> event.startsWith("init:") || event.startsWith("destroy:"))
                .toList();
        assertEquals(List.of("init:greeting", "init:second", "destroy:second", "destroy:greeting"),
                lifecycleEvents);

        context.close();
        assertEquals(2, recorder.count("destroy:"), "重复关闭不应再次执行销毁回调");
    }

    @Test
    void 原型对象即使有销毁回调也不会被容器销毁() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("recorder", Recorder.class, ScopeType.SINGLETON);
        context.register("prototype", LifecycleBeans.PrototypeService.class, ScopeType.PROTOTYPE);
        context.start();
        context.getBean("prototype");
        Recorder recorder = context.getBean(Recorder.class);

        context.close();

        assertEquals(1, recorder.count("init:prototype"));
        assertEquals(0, recorder.count("destroy:prototype"));
    }

    @Test
    void 初始化失败的对象不进入缓存且下次仍会重新尝试() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("recorder", Recorder.class, ScopeType.SINGLETON);
            context.register("failing", LifecycleBeans.FailingInit.class, ScopeType.SINGLETON);
            context.start();
            Recorder recorder = context.getBean(Recorder.class);

            assertThrows(IllegalStateException.class, () -> context.getBean("failing"));
            assertThrows(IllegalStateException.class, () -> context.getBean("failing"));

            assertEquals(2, recorder.count("init:failing"), "失败对象不得被缓存");
            assertTrue(context.getBeanAccessStats().failedRequests() >= 2);
        }
    }
}

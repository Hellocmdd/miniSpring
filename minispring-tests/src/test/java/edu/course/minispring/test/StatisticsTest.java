package edu.course.minispring.test;

import edu.course.minispring.BeanAccessStats;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;
import edu.course.minispring.exception.NoSuchBeanException;
import edu.course.minispring.test.fixture.AopBeans;
import edu.course.minispring.test.fixture.DependencyBeans;
import edu.course.minispring.test.fixture.LifecycleBeans;
import edu.course.minispring.test.fixture.Recorder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 统计测试：计数口径、失败不吞异常、内部递归不计数（对应 T12–T13 与 4.5）。
 */
class StatisticsTest {

    @Test
    void T12_两次成功加一次失败时统计准确且异常不被吞掉() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("recorder", Recorder.class, ScopeType.SINGLETON);
            context.register("greeting", LifecycleBeans.GreetingService.class, ScopeType.SINGLETON);
            context.register("broken", edu.course.minispring.test.fixture.BrokenBean.class, ScopeType.SINGLETON);
            context.start();

            context.getBean("greeting");
            assertThrows(IllegalStateException.class, () -> context.getBean("broken"));
            context.getBean(LifecycleBeans.Greeting.class);

            BeanAccessStats stats = context.getBeanAccessStats();
            assertEquals(3, stats.totalRequests());
            assertEquals(2, stats.successfulRequests());
            assertEquals(1, stats.failedRequests());
            assertEquals(stats.totalRequests(), stats.successfulRequests() + stats.failedRequests());
        }
    }

    @Test
    void T13_内部递归解析依赖不增加统计且装饰器不改变作用域() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("recorder", Recorder.class, ScopeType.SINGLETON);
            context.register("greeting", LifecycleBeans.GreetingService.class, ScopeType.SINGLETON);
            context.start();

            context.getBean(LifecycleBeans.Greeting.class);

            BeanAccessStats stats = context.getBeanAccessStats();
            assertEquals(1, stats.totalRequests(), "依赖递归不应被计数");

            LifecycleBeans.Greeting again = context.getBean(LifecycleBeans.Greeting.class);
            assertEquals(2, context.getBeanAccessStats().totalRequests());
            assertSame(again, context.getBean(LifecycleBeans.Greeting.class),
                    "装饰器不改变 singleton 语义");
        }
    }

    @Test
    void 统计与代理可同时生效且按类型获取只计一次() {
        AopBeans.clearTrace();
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("ops", AopBeans.MonitoredOps.class, ScopeType.SINGLETON);
            context.start();

            AopBeans.Ops ops = context.getBean(AopBeans.Ops.class);
            assertEquals("done:z", ops.work("z"));

            assertEquals(1, context.getBeanAccessStats().totalRequests());
            assertTrue(AopBeans.traceEvents().contains("target:work"), "统计装饰器不应绕过代理");
        }
    }

    @Test
    void 关闭后读取统计不改变计数() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("shared", DependencyBeans.SharedDependency.class, ScopeType.SINGLETON);
        context.start();
        context.getBean(DependencyBeans.SharedDependency.class);

        assertThrows(NoSuchBeanException.class, () -> context.getBean("missing"));
        BeanAccessStats before = context.getBeanAccessStats();
        context.close();

        assertEquals(before, context.getBeanAccessStats());
        assertEquals(2, before.totalRequests());
        assertEquals(1, before.failedRequests());
    }
}

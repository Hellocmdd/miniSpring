package edu.course.minispring.test;

import edu.course.minispring.BeanDefinition;
import edu.course.minispring.ScopeType;
import edu.course.minispring.aop.LogInterceptor;
import edu.course.minispring.aop.TimingInterceptor;
import edu.course.minispring.exception.NoInterfaceForMonitoredException;
import edu.course.minispring.exception.ProxyTypeException;
import edu.course.minispring.factory.DefaultBeanFactory;
import edu.course.minispring.scope.PrototypeScope;
import edu.course.minispring.scope.Scope;
import edu.course.minispring.scope.SingletonScope;
import edu.course.minispring.test.fixture.AopBeans;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * AOP 测试：拦截器顺序、异常路径、依赖注入仍走代理、按实现类获取被拒绝（对应 T09–T11 与 4.4）。
 */
class AopTest {

    @BeforeEach
    void clearTrace() {
        AopBeans.clearTrace();
    }

    private static DefaultBeanFactory factoryWith(BeanDefinition... definitions) {
        Map<String, BeanDefinition> map = new LinkedHashMap<>();
        for (BeanDefinition definition : definitions) {
            map.put(definition.name(), definition);
        }
        Map<ScopeType, Scope> scopes = new EnumMap<>(ScopeType.class);
        scopes.put(ScopeType.SINGLETON, new SingletonScope());
        scopes.put(ScopeType.PROTOTYPE, new PrototypeScope());
        return new DefaultBeanFactory(map, scopes,
                List.of(new LogInterceptor(AopBeans::trace), new TimingInterceptor(AopBeans::trace)));
    }

    @Test
    void T09_监控方法按固定顺序输出轨迹且目标只执行一次() {
        DefaultBeanFactory factory = factoryWith(
                new BeanDefinition("ops", AopBeans.MonitoredOps.class, ScopeType.SINGLETON));

        AopBeans.Ops ops = (AopBeans.Ops) factory.getBean("ops");
        assertEquals("done:ok", ops.work("ok"));

        List<String> trace = AopBeans.traceEvents();
        assertEquals(List.of("log-enter:work", "timer-start:work", "target:work"), trace.subList(0, 3));
        assertTrue(trace.get(3).startsWith("timer-end:work"), "计时结束应带耗时");
        assertEquals("log-exit:work", trace.get(4));
        assertEquals(1, AopBeans.traceEvents().stream().filter("target:work"::equals).count(),
                "目标方法只应执行一次");
    }

    @Test
    void T10_业务异常原样传播且两层finally仍执行() {
        DefaultBeanFactory factory = factoryWith(
                new BeanDefinition("ops", AopBeans.MonitoredOps.class, ScopeType.SINGLETON));
        AopBeans.Ops ops = (AopBeans.Ops) factory.getBean("ops");

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> ops.work("boom"));

        assertEquals("业务故意失败", exception.getMessage());
        assertTrue(AopBeans.traceEvents().stream().anyMatch(event -> event.startsWith("timer-end:work")));
        assertTrue(AopBeans.traceEvents().contains("log-exit:work"));
    }

    @Test
    void T11_经接口依赖注入的仍是代理且按实现类获取被明确拒绝() {
        DefaultBeanFactory factory = factoryWith(
                new BeanDefinition("ops", AopBeans.MonitoredOps.class, ScopeType.SINGLETON),
                new BeanDefinition("consumer", AopBeans.OpsConsumer.class, ScopeType.SINGLETON));

        AopBeans.OpsConsumer consumer = (AopBeans.OpsConsumer) factory.getBean("consumer");
        assertEquals("done:x", consumer.run("x"));
        assertTrue(AopBeans.traceEvents().contains("log-enter:work"), "依赖注入拿到的应是代理");

        ProxyTypeException exception = assertThrows(ProxyTypeException.class,
                () -> factory.getBean(AopBeans.MonitoredOps.class));
        assertTrue(exception.getMessage().contains("只能按业务接口类型获取"));
    }

    @Test
    void 未标注监控方法的Bean不进入拦截器链() {
        DefaultBeanFactory factory = factoryWith(
                new BeanDefinition("plain", AopBeans.PlainOps.class, ScopeType.SINGLETON));

        AopBeans.Ops ops = (AopBeans.Ops) factory.getBean("plain");

        assertEquals("plain:y", ops.work("y"));
        assertTrue(AopBeans.traceEvents().isEmpty(), "未标注 @Monitored 的方法不应产生拦截轨迹");
    }

    @Test
    void 需要增强却没有接口时直接失败() {
        DefaultBeanFactory factory = factoryWith(
                new BeanDefinition("noIface", AopBeans.MonitoredWithoutInterface.class, ScopeType.SINGLETON));

        assertThrows(NoInterfaceForMonitoredException.class, () -> factory.getBean("noIface"));
    }
}

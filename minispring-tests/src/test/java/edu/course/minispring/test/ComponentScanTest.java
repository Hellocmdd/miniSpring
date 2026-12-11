package edu.course.minispring.test;

import edu.course.minispring.ContainerState;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;
import edu.course.minispring.exception.ContainerStateException;
import edu.course.minispring.exception.DuplicateBeanNameException;
import edu.course.minispring.exception.NoSuchBeanException;
import edu.course.minispring.test.scanfixture.ScanTrace;
import edu.course.minispring.test.scanfixture.ScannedDependency;
import edu.course.minispring.test.scanfixture.ScannedOps;
import edu.course.minispring.test.scanfixture.ScannedService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 进阶选做 B：限定目录的 {@code @Component} 扫描（S01–S04）。
 */
class ComponentScanTest {

    private static final String BASE_PACKAGE = "edu.course.minispring.test.scanfixture";

    @BeforeEach
    void setUp() {
        ScanTrace.clear();
    }

    @Test
    void S01_扫描登记定义后按名称与接口获取并完成依赖注入() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            int registered = context.scan(BASE_PACKAGE);
            context.start();

            assertEquals(2, registered, "只登记两个可实例化的 @Component 类");
            Object byName = context.getBean("scannedService");
            ScannedOps byType = context.getBean(ScannedOps.class);
            assertSame(byName, byType, "扫描得到的 singleton 与显式注册遵守同一作用域规则");
            assertTrue(Proxy.isProxyClass(byType.getClass()), "@Monitored 方法仍应生成接口代理");
            assertEquals("done:A-801", byType.work("A-801"));
            assertTrue(ScanTrace.events().contains("init:dependency"));
            assertTrue(ScanTrace.events().contains("init:service"));

            assertThrows(NoSuchBeanException.class, () -> context.getBean("scanTrace"), "未标注的类不应被登记");
            assertThrows(NoSuchBeanException.class, () -> context.getBean("abstractScanned"), "抽象类不应被登记");
            assertThrows(NoSuchBeanException.class, () -> context.getBean("innerComponent"), "非静态成员类不应被登记");
        }
    }

    @Test
    void S02_扫描与显式注册具有相同的初始化代理和销毁行为() {
        boolean explicitProxy;
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("scannedDependency", ScannedDependency.class, ScopeType.SINGLETON);
            context.register("scannedService", ScannedService.class, ScopeType.SINGLETON);
            context.start();
            ScannedOps ops = context.getBean(ScannedOps.class);
            explicitProxy = Proxy.isProxyClass(ops.getClass());
            ops.work("A-801");
        }
        List<String> explicitEvents = ScanTrace.events();

        ScanTrace.clear();
        boolean scannedProxy;
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.scan(BASE_PACKAGE);
            context.start();
            ScannedOps ops = context.getBean(ScannedOps.class);
            scannedProxy = Proxy.isProxyClass(ops.getClass());
            ops.work("A-801");
        }
        List<String> scannedEvents = ScanTrace.events();

        assertEquals(explicitProxy, scannedProxy, "两种定义来源应产生相同的增强结果");
        assertTrue(scannedProxy);
        assertEquals(List.of("ctor:dependency", "init:dependency", "ctor:service", "init:service",
                "target:A-801", "destroy:service", "destroy:dependency"), scannedEvents);
        assertEquals(explicitEvents, scannedEvents);
    }

    @Test
    void S03_扫描名称与显式注册重名时立即失败() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("scannedService", ScannedDependency.class, ScopeType.SINGLETON);

            assertThrows(DuplicateBeanNameException.class, () -> context.scan(BASE_PACKAGE));
        }
    }

    @Test
    void S04_启动后扫描被拒绝且状态保持不变() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.start();

            assertThrows(ContainerStateException.class, () -> context.scan(BASE_PACKAGE));
            assertEquals(ContainerState.RUNNING, context.state());
        }
    }
}

package edu.course.minispring.test;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;
import edu.course.minispring.exception.ContainerStateException;
import edu.course.minispring.exception.DuplicateBeanNameException;
import edu.course.minispring.exception.NoSuchBeanException;
import edu.course.minispring.test.fixture.DependencyBeans;
import edu.course.minispring.test.fixture.LifecycleBeans;
import edu.course.minispring.test.fixture.Recorder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 容器基础能力测试：注册、查找、作用域与状态机（对应 T01–T04 与 4.1 的异常路径）。
 */
class ContainerBasicsTest {

    @Test
    void T01_注册后按名称与业务接口类型均可获取() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("recorder", Recorder.class, ScopeType.SINGLETON);
            context.register("greeting", LifecycleBeans.GreetingService.class, ScopeType.SINGLETON);
            context.start();

            Object byName = context.getBean("greeting");
            LifecycleBeans.Greeting byType = context.getBean(LifecycleBeans.Greeting.class);

            assertEquals("hello:A-801", byType.greet("A-801"));
            assertSame(byName, byType, "按名称与按接口获取的应是同一个单例对象");
        }
    }

    @Test
    void T02_单例两次获取返回同一对象且构造与初始化各执行一次() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("recorder", Recorder.class, ScopeType.SINGLETON);
            context.register("greeting", LifecycleBeans.GreetingService.class, ScopeType.SINGLETON);
            context.start();
            Recorder recorder = context.getBean(Recorder.class);

            LifecycleBeans.Greeting first = context.getBean(LifecycleBeans.Greeting.class);
            LifecycleBeans.Greeting second = context.getBean(LifecycleBeans.Greeting.class);

            assertSame(first, second);
            assertEquals(1, recorder.count("ctor:greeting"), "构造器只应执行一次");
            assertEquals(1, recorder.count("init:greeting"), "@Init 只应执行一次");
        }
    }

    @Test
    void T03_原型每次获取都是新实例并各自初始化() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("recorder", Recorder.class, ScopeType.SINGLETON);
            context.register("prototype", LifecycleBeans.PrototypeService.class, ScopeType.PROTOTYPE);
            context.start();
            Recorder recorder = context.getBean(Recorder.class);

            Object first = context.getBean("prototype");
            Object second = context.getBean("prototype");

            assertNotSame(first, second);
            assertEquals(2, recorder.count("init:prototype"));
            assertEquals(0, recorder.count("destroy:prototype"), "原型对象不应由容器销毁");
        }
    }

    @Test
    void T04_构造器依赖按类型解析且单例依赖被复用() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("shared", DependencyBeans.SharedDependency.class, ScopeType.SINGLETON);
            context.register("one", DependencyBeans.ConsumerOne.class, ScopeType.SINGLETON);
            context.register("two", DependencyBeans.ConsumerTwo.class, ScopeType.SINGLETON);
            context.start();

            DependencyBeans.ConsumerOne one = context.getBean(DependencyBeans.ConsumerOne.class);
            DependencyBeans.ConsumerTwo two = context.getBean(DependencyBeans.ConsumerTwo.class);

            assertEquals("shared", one.dependency().id());
            assertSame(one.dependency(), two.dependency(), "单例依赖应被复用，而不是各创建一份");
        }
    }

    @Test
    void 重复注册同名立即失败且不覆盖原定义() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("greeting", LifecycleBeans.GreetingService.class, ScopeType.SINGLETON);

            DuplicateBeanNameException exception = assertThrows(DuplicateBeanNameException.class,
                    () -> context.register("greeting", LifecycleBeans.SecondService.class, ScopeType.SINGLETON));

            assertEquals(true, exception.getMessage().contains("greeting"));
        }
    }

    @Test
    void 获取未注册名称抛出缺失异常() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.start();

            assertThrows(NoSuchBeanException.class, () -> context.getBean("missing"));
        }
    }

    @Test
    void 启动前获取与启动后注册都被拒绝() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("greeting", LifecycleBeans.GreetingService.class, ScopeType.SINGLETON);
            assertThrows(ContainerStateException.class, () -> context.getBean("greeting"));

            context.start();
            assertThrows(ContainerStateException.class,
                    () -> context.register("late", Recorder.class, ScopeType.SINGLETON));
        }
    }

    @Test
    void 关闭后获取被拒绝且重复关闭安全() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("recorder", Recorder.class, ScopeType.SINGLETON);
        context.start();
        context.getBean(Recorder.class);

        context.close();
        assertThrows(ContainerStateException.class, () -> context.getBean("recorder"));
        context.close();
    }
}

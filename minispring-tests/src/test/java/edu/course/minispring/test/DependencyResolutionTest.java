package edu.course.minispring.test;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;
import edu.course.minispring.exception.AmbiguousBeanException;
import edu.course.minispring.exception.BeanCreationException;
import edu.course.minispring.exception.CyclicDependencyException;
import edu.course.minispring.exception.NoSuchBeanException;
import edu.course.minispring.test.fixture.DependencyBeans;
import edu.course.minispring.test.fixture.Recorder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 依赖解析测试：多候选消歧、循环依赖与非法构造器（对应 T05–T07 与 4.2）。
 */
class DependencyResolutionTest {

    @Test
    void T05_同类型多候选且无限定符时报歧义() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("workerA", DependencyBeans.WorkerA.class, ScopeType.SINGLETON);
            context.register("workerB", DependencyBeans.WorkerB.class, ScopeType.SINGLETON);
            context.register("holder", DependencyBeans.AmbiguousWorkerHolder.class, ScopeType.SINGLETON);
            context.start();

            AmbiguousBeanException exception = assertThrows(AmbiguousBeanException.class,
                    () -> context.getBean("holder"));

            assertTrue(exception.getMessage().contains("workerA"), "错误信息应列出候选名称");
            assertTrue(exception.getMessage().contains("workerB"), "错误信息应列出候选名称");
        }
    }

    @Test
    void T06_限定符命中时注入指定实现() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("workerA", DependencyBeans.WorkerA.class, ScopeType.SINGLETON);
            context.register("workerB", DependencyBeans.WorkerB.class, ScopeType.SINGLETON);
            context.register("holder", DependencyBeans.WorkerHolder.class, ScopeType.SINGLETON);
            context.start();

            DependencyBeans.WorkerHolder holder = context.getBean(DependencyBeans.WorkerHolder.class);

            assertEquals("A", holder.worker().name());
        }
    }

    @Test
    void T06_限定符名称不存在时报缺失() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("missing", DependencyBeans.MissingQualifierHolder.class, ScopeType.SINGLETON);
            context.start();

            NoSuchBeanException exception = assertThrows(NoSuchBeanException.class,
                    () -> context.getBean("missing"));

            assertTrue(exception.getMessage().contains("missingWorker"));
        }
    }

    @Test
    void T06_限定符名称存在但类型不兼容时报创建失败() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("recorder", Recorder.class, ScopeType.SINGLETON);
            context.register("mismatch", DependencyBeans.MismatchedQualifierHolder.class, ScopeType.SINGLETON);
            context.start();

            BeanCreationException exception = assertThrows(BeanCreationException.class,
                    () -> context.getBean("mismatch"));

            assertTrue(exception.getMessage().contains("类型不兼容"));
        }
    }

    @Test
    void T07_循环依赖报完整路径且失败后创建标记复位() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("cycleA", DependencyBeans.CycleA.class, ScopeType.SINGLETON);
            context.register("cycleB", DependencyBeans.CycleB.class, ScopeType.SINGLETON);
            context.register("cycleC", DependencyBeans.CycleC.class, ScopeType.SINGLETON);
            context.register("shared", DependencyBeans.SharedDependency.class, ScopeType.SINGLETON);
            context.start();

            CyclicDependencyException exception = assertThrows(CyclicDependencyException.class,
                    () -> context.getBean("cycleA"));

            assertEquals(java.util.List.of("cycleA", "cycleB", "cycleC", "cycleA"), exception.path());
            assertTrue(exception.getMessage().contains("cycleA -> cycleB -> cycleC -> cycleA"));

            DependencyBeans.SharedDependency shared = context.getBean(DependencyBeans.SharedDependency.class);
            assertEquals("shared", shared.id(), "失败之后创建链必须复位，否则会误报循环依赖");
        }
    }

    @Test
    void 多个public构造器的类无法被创建() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("shared", DependencyBeans.SharedDependency.class, ScopeType.SINGLETON);
            context.register("twoCtors", DependencyBeans.TwoConstructors.class, ScopeType.SINGLETON);
            context.start();

            BeanCreationException exception = assertThrows(BeanCreationException.class,
                    () -> context.getBean("twoCtors"));

            assertTrue(exception.getMessage().contains("恰好有一个 public 构造器"));
        }
    }
}

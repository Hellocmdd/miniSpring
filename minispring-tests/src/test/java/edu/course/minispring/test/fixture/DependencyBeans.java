package edu.course.minispring.test.fixture;

import edu.course.minispring.annotation.Qualifier;

/**
 * 依赖解析测试替身：覆盖共享依赖、多候选消歧、循环依赖与非法构造器。
 */
public final class DependencyBeans {

    private DependencyBeans() {
    }

    /**
     * 被多个 Bean 共享的无状态依赖。
     */
    public static class SharedDependency {

        /**
         * 创建共享依赖。
         */
        public SharedDependency() {
        }

        /**
         * 返回固定标识，便于断言拿到的确实是同一个对象。
         *
         * @return 标识
         */
        public String id() {
            return "shared";
        }
    }

    /**
     * 第一个持有共享依赖的 Bean。
     */
    public static class ConsumerOne {

        private final SharedDependency dependency;

        /**
         * 创建持有者。
         *
         * @param dependency 共享依赖
         */
        public ConsumerOne(SharedDependency dependency) {
            this.dependency = dependency;
        }

        /**
         * 返回注入的依赖。
         *
         * @return 共享依赖
         */
        public SharedDependency dependency() {
            return dependency;
        }
    }

    /**
     * 第二个持有共享依赖的 Bean。
     */
    public static class ConsumerTwo {

        private final SharedDependency dependency;

        /**
         * 创建持有者。
         *
         * @param dependency 共享依赖
         */
        public ConsumerTwo(SharedDependency dependency) {
            this.dependency = dependency;
        }

        /**
         * 返回注入的依赖。
         *
         * @return 共享依赖
         */
        public SharedDependency dependency() {
            return dependency;
        }
    }

    /**
     * 多候选消歧用的接口。
     */
    public interface Worker {

        /**
         * 返回实现名。
         *
         * @return 实现名
         */
        String name();
    }

    /**
     * 候选实现一。
     */
    public static class WorkerA implements Worker {

        /**
         * 创建候选一。
         */
        public WorkerA() {
        }

        @Override
        public String name() {
            return "A";
        }
    }

    /**
     * 候选实现二。
     */
    public static class WorkerB implements Worker {

        /**
         * 创建候选二。
         */
        public WorkerB() {
        }

        @Override
        public String name() {
            return "B";
        }
    }

    /**
     * 用 {@code @Qualifier} 指定候选的持有者。
     */
    public static class WorkerHolder {

        private final Worker worker;

        /**
         * 创建持有者。
         *
         * @param worker 按名称选定的候选
         */
        public WorkerHolder(@Qualifier("workerA") Worker worker) {
            this.worker = worker;
        }

        /**
         * 返回选中的候选。
         *
         * @return 候选对象
         */
        public Worker worker() {
            return worker;
        }
    }

    /**
     * 未消歧的持有者：注入时应报歧义。
     */
    public static class AmbiguousWorkerHolder {

        private final Worker worker;

        /**
         * 创建持有者。
         *
         * @param worker 候选接口，存在多个实现
         */
        public AmbiguousWorkerHolder(Worker worker) {
            this.worker = worker;
        }
    }

    /**
     * {@code @Qualifier} 指向不存在名称的持有者。
     */
    public static class MissingQualifierHolder {

        /**
         * 创建持有者。
         *
         * @param worker 名称不存在的候选
         */
        public MissingQualifierHolder(@Qualifier("missingWorker") Worker worker) {
            // 构造本身不会被执行：解析阶段就应该失败。
        }
    }

    /**
     * {@code @Qualifier} 名称存在但类型不兼容的持有者。
     */
    public static class MismatchedQualifierHolder {

        /**
         * 创建持有者。
         *
         * @param worker 名称指向记录器，类型不兼容
         */
        public MismatchedQualifierHolder(@Qualifier("recorder") Worker worker) {
            // 构造本身不会被执行：解析阶段就应该失败。
        }
    }

    /**
     * 循环依赖链的第一个节点。
     */
    public static class CycleA {

        /**
         * 创建节点。
         *
         * @param b 下一节点
         */
        public CycleA(CycleB b) {
        }
    }

    /**
     * 循环依赖链的第二个节点。
     */
    public static class CycleB {

        /**
         * 创建节点。
         *
         * @param c 下一节点
         */
        public CycleB(CycleC c) {
        }
    }

    /**
     * 循环依赖链的第三个节点，指回第一个节点。
     */
    public static class CycleC {

        /**
         * 创建节点。
         *
         * @param a 回到起点
         */
        public CycleC(CycleA a) {
        }
    }

    /**
     * 有两个 public 构造器的类：违反"恰好一个 public 构造器"的约束。
     */
    public static class TwoConstructors {

        /**
         * 空构造器。
         */
        public TwoConstructors() {
        }

        /**
         * 带依赖的构造器。
         *
         * @param dependency 共享依赖
         */
        public TwoConstructors(SharedDependency dependency) {
        }
    }
}

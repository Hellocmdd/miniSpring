package edu.course.minispring.test.fixture;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;

/**
 * 生命周期测试替身：覆盖构造计数、初始化、销毁与初始化失败。
 */
public final class LifecycleBeans {

    private LifecycleBeans() {
    }

    /**
     * 业务接口，用于验证按接口类型获取。
     */
    public interface Greeting {

        /**
         * 生成问候语。
         *
         * @param who 被问候者
         * @return 问候语
         */
        String greet(String who);
    }

    /**
     * 单例业务实现：构造、初始化、销毁都会写入记录器。
     */
    public static class GreetingService implements Greeting {

        private final Recorder recorder;

        /**
         * 创建服务。
         *
         * @param recorder 记录器 Bean
         */
        public GreetingService(Recorder recorder) {
            this.recorder = recorder;
            recorder.record("ctor:greeting");
        }

        /**
         * 初始化回调。
         */
        @Init
        public void onInit() {
            recorder.record("init:greeting");
        }

        /**
         * 销毁回调。
         */
        @Destroy
        public void onDestroy() {
            recorder.record("destroy:greeting");
        }

        @Override
        public String greet(String who) {
            return "hello:" + who;
        }
    }

    /**
     * 第二个单例，用于验证销毁顺序与逆序清理。
     */
    public static class SecondService {

        private final Recorder recorder;

        /**
         * 创建服务。
         *
         * @param recorder 记录器 Bean
         */
        public SecondService(Recorder recorder) {
            this.recorder = recorder;
        }

        /**
         * 初始化回调。
         */
        @Init
        public void onInit() {
            recorder.record("init:second");
        }

        /**
         * 销毁回调。
         */
        @Destroy
        public void onDestroy() {
            recorder.record("destroy:second");
        }
    }

    /**
     * 原型作用域实现：每次获取都新建并初始化。
     */
    public static class PrototypeService {

        private final Recorder recorder;

        /**
         * 创建原型对象。
         *
         * @param recorder 记录器 Bean
         */
        public PrototypeService(Recorder recorder) {
            this.recorder = recorder;
        }

        /**
         * 初始化回调。
         */
        @Init
        public void onInit() {
            recorder.record("init:prototype");
        }

        /**
         * 销毁回调：容器不应调用它，因为原型对象不归容器管理。
         */
        @Destroy
        public void onDestroy() {
            recorder.record("destroy:prototype");
        }
    }

    /**
     * 初始化即失败的实现：用于验证失败对象不进入缓存、创建链标记复位。
     */
    public static class FailingInit {

        private final Recorder recorder;

        /**
         * 创建对象。
         *
         * @param recorder 记录器 Bean
         */
        public FailingInit(Recorder recorder) {
            this.recorder = recorder;
        }

        /**
         * 必定失败的初始化回调。
         */
        @Init
        public void onInit() {
            recorder.record("init:failing");
            throw new IllegalStateException("初始化失败：故意抛出");
        }
    }
}

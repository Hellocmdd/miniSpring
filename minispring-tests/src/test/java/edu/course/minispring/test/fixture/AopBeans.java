package edu.course.minispring.test.fixture;

import edu.course.minispring.annotation.Monitored;

import java.util.ArrayList;
import java.util.List;

/**
 * 代理增强测试替身：覆盖监控方法的正常/异常路径、未标注方法与"无接口"错误。
 */
public final class AopBeans {

    private static final List<String> TRACE = new ArrayList<>();

    private AopBeans() {
    }

    /**
     * 记录一个轨迹事件，供拦截器与业务目标共用以断言全局顺序。
     *
     * @param event 事件文本
     */
    public static void trace(String event) {
        TRACE.add(event);
    }

    /**
     * 返回轨迹快照。
     *
     * @return 不可变副本
     */
    public static List<String> traceEvents() {
        return List.copyOf(TRACE);
    }

    /**
     * 清空轨迹，测试之间互不影响。
     */
    public static void clearTrace() {
        TRACE.clear();
    }

    /**
     * 被测业务接口。
     */
    public interface Ops {

        /**
         * 执行一次业务操作。
         *
         * @param input 输入，{@code boom} 表示要求抛出异常
         * @return 结果
         */
        String work(String input);
    }

    /**
     * 标注了 {@code @Monitored} 的实现：每次调用都写入轨迹。
     */
    public static class MonitoredOps implements Ops {

        /**
         * 创建被增强的实现。
         */
        public MonitoredOps() {
        }

        @Monitored
        @Override
        public String work(String input) {
            trace("target:work");
            if ("boom".equals(input)) {
                throw new IllegalStateException("业务故意失败");
            }
            return "done:" + input;
        }
    }

    /**
     * 未标注 {@code @Monitored} 的实现：不应进入拦截器链。
     */
    public static class PlainOps implements Ops {

        /**
         * 创建未增强的实现。
         */
        public PlainOps() {
        }

        @Override
        public String work(String input) {
            return "plain:" + input;
        }
    }

    /**
     * 通过业务接口依赖被增强 Bean 的调用者。
     */
    public static class OpsConsumer {

        private final Ops ops;

        /**
         * 创建调用者。
         *
         * @param ops 业务接口依赖，实际可能是代理
         */
        public OpsConsumer(Ops ops) {
            this.ops = ops;
        }

        /**
         * 转调业务接口。
         *
         * @param input 输入
         * @return 业务结果
         */
        public String run(String input) {
            return ops.work(input);
        }
    }

    /**
     * 标注了 {@code @Monitored} 却没有实现任何接口：无法使用 JDK 代理，必须报错。
     */
    public static class MonitoredWithoutInterface {

        /**
         * 创建无接口实现。
         */
        public MonitoredWithoutInterface() {
        }

        /**
         * 被标注的业务方法。
         *
         * @return 固定结果
         */
        @Monitored
        public String work() {
            return "no-interface";
        }
    }
}

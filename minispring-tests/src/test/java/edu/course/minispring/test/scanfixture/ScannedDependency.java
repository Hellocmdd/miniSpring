package edu.course.minispring.test.scanfixture;

import edu.course.minispring.annotation.Component;
import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;

/**
 * 被扫描发现的依赖 Bean：默认 singleton，带初始化与销毁回调。
 */
@Component
public class ScannedDependency {

    /**
     * 创建依赖对象并写入轨迹。
     */
    public ScannedDependency() {
        ScanTrace.record("ctor:dependency");
    }

    /**
     * 初始化回调，验证扫描不改生命周期流程。
     */
    @Init
    public void onInit() {
        ScanTrace.record("init:dependency");
    }

    /**
     * 销毁回调，验证扫描得到的单例仍由容器销毁。
     */
    @Destroy
    public void onDestroy() {
        ScanTrace.record("destroy:dependency");
    }

    /**
     * 非静态成员类：虽然直接标注了 {@code @Component}，但容器无法创建，扫描器应跳过。
     */
    @Component
    public class InnerComponent {
    }
}

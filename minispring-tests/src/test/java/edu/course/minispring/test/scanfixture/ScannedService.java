package edu.course.minispring.test.scanfixture;

import edu.course.minispring.annotation.Component;
import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.annotation.Monitored;

import java.util.Objects;

/**
 * 被扫描发现的服务 Bean：依赖另一个扫描 Bean，且带有被监控方法。
 */
@Component
public class ScannedService implements ScannedOps {

    private final ScannedDependency dependency;

    /**
     * 创建服务并注入扫描得到的依赖。
     *
     * @param dependency 构造器依赖，必须非空
     */
    public ScannedService(ScannedDependency dependency) {
        this.dependency = Objects.requireNonNull(dependency, "dependency 不能为空");
        ScanTrace.record("ctor:service");
    }

    /**
     * 初始化回调，验证扫描不改生命周期流程。
     */
    @Init
    public void onInit() {
        ScanTrace.record("init:service");
    }

    /**
     * 销毁回调，验证扫描得到的单例按逆序清理。
     */
    @Destroy
    public void onDestroy() {
        ScanTrace.record("destroy:service");
    }

    /**
     * 被监控的业务方法，用于验证扫描 Bean 仍走基础 AOP 流程。
     *
     * @param input 输入文本
     * @return 处理结果
     */
    @Monitored
    @Override
    public String work(String input) {
        ScanTrace.record("target:" + input);
        return "done:" + input;
    }

    /**
     * 返回注入的依赖，供断言引用身份。
     *
     * @return 创建时注入的依赖对象
     */
    public ScannedDependency dependency() {
        return dependency;
    }
}

package edu.course.minispring.test.scanfixture;

/**
 * 扫描得到的业务接口：用于验证扫描 Bean 仍按基础容器规则生成接口代理。
 */
public interface ScannedOps {

    /**
     * 执行一次业务操作。
     *
     * @param input 输入文本
     * @return 处理结果
     */
    String work(String input);
}

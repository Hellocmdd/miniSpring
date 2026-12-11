package edu.course.minispring.test.scanfixture;

import edu.course.minispring.annotation.Component;

/**
 * 标注了 {@code @Component} 的抽象类：不可实例化，扫描器应跳过。
 */
@Component
public abstract class AbstractScanned {
}

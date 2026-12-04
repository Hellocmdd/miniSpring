package edu.course.minispring.test.fixture;

/**
 * 构造即失败的 Bean：用于验证失败对象不进入 singleton 缓存。
 */
public class BrokenBean {

    /**
     * 创建时立即抛异常。
     */
    public BrokenBean() {
        throw new IllegalStateException("构造失败：故意抛出");
    }
}

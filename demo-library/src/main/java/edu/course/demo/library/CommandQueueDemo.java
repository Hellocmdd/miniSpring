package edu.course.demo.library;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;

import java.util.List;

/**
 * 进阶选做 A 演示：暂存借阅/归还命令并统一顺序执行，单条失败不阻断后续命令。
 *
 * <p>运行命令（在项目根目录）：
 * <pre>{@code
 * mvn -B -q -DskipTests compile
 * java -cp "minispring-core\target\classes;demo-library\target\classes" edu.course.demo.library.CommandQueueDemo
 * }</pre>
 *
 * <p>观察点：重复借阅与归还从未借出的书被记为失败，后续归还和教师借阅仍照常执行。
 */
public final class CommandQueueDemo {

    private CommandQueueDemo() {
    }

    /**
     * 演示程序入口。
     *
     * @param args 未使用
     */
    public static void main(String[] args) {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("bookCatalog", BookCatalog.class, ScopeType.SINGLETON);
            context.register("borrowRecordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
            context.register("borrowPolicyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
            context.register("borrowEventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
            context.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
            context.register("commandQueue", LibraryCommandQueue.class, ScopeType.SINGLETON);
            context.start();

            BookCatalog catalog = context.getBean(BookCatalog.class);
            catalog.add(new Book("BOOK-1", "设计模式"));
            catalog.add(new Book("BOOK-2", "Java 编程思想"));
            LibraryOperations library = context.getBean(LibraryOperations.class);
            LibraryCommandQueue queue = context.getBean(LibraryCommandQueue.class);

            queue.enqueue(new BorrowCommand(library,
                    new BorrowRequest("S-001", UserCategory.STUDENT, "BOOK-1")));
            queue.enqueue(new BorrowCommand(library,
                    new BorrowRequest("S-002", UserCategory.STUDENT, "BOOK-1")));
            queue.enqueue(new ReturnCommand(library, "BOOK-1"));
            queue.enqueue(new BorrowCommand(library,
                    new BorrowRequest("T-001", UserCategory.TEACHER, "BOOK-1")));
            queue.enqueue(new ReturnCommand(library, "BOOK-2"));

            System.out.println("待执行命令数：" + queue.pendingCount());
            List<LibraryCommandQueue.Execution> executions = queue.executeAll();
            for (int index = 0; index < executions.size(); index++) {
                LibraryCommandQueue.Execution execution = executions.get(index);
                System.out.println((index + 1) + ". " + execution.description() + " -> "
                        + (execution.result().success() ? "成功：" : "失败：") + execution.result().message());
            }
            System.out.println("执行后待执行命令数：" + queue.pendingCount());
            System.out.println("借阅记录数：" + context.getBean(BorrowRecordStore.class).count());
        }
    }
}

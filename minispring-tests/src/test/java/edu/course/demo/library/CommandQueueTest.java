package edu.course.demo.library;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 进阶选做 A：命令模式与内存顺序执行器（S05–S06）。
 */
class CommandQueueTest {

    private MiniApplicationContext context;
    private LibraryOperations library;
    private LibraryCommandQueue queue;
    private BookCatalog catalog;
    private BorrowRecordStore recordStore;

    @BeforeEach
    void setUp() {
        context = new MiniApplicationContext();
        context.register("bookCatalog", BookCatalog.class, ScopeType.SINGLETON);
        context.register("borrowRecordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
        context.register("borrowPolicyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
        context.register("borrowEventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
        context.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
        context.register("commandQueue", LibraryCommandQueue.class, ScopeType.SINGLETON);
        context.start();

        catalog = context.getBean(BookCatalog.class);
        catalog.add(new Book("BOOK-1", "设计模式"));
        catalog.add(new Book("BOOK-2", "Java 编程思想"));
        library = context.getBean(LibraryOperations.class);
        queue = context.getBean(LibraryCommandQueue.class);
        recordStore = context.getBean(BorrowRecordStore.class);
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    private static BorrowRequest request(String borrower, UserCategory category, String bookId) {
        return new BorrowRequest(borrower, category, bookId);
    }

    @Test
    void S05_失败命令被记录且后续命令继续执行() {
        queue.enqueue(new BorrowCommand(library, request("S-001", UserCategory.STUDENT, "BOOK-1")));
        queue.enqueue(new BorrowCommand(library, request("S-002", UserCategory.STUDENT, "BOOK-1")));
        queue.enqueue(new ReturnCommand(library, "BOOK-1"));
        queue.enqueue(new BorrowCommand(library, request("T-001", UserCategory.TEACHER, "BOOK-1")));
        queue.enqueue(new ReturnCommand(library, "BOOK-2"));

        List<LibraryCommandQueue.Execution> results = queue.executeAll();

        assertEquals(5, results.size());
        assertEquals("借期 14 天", results.get(0).result().message());
        assertTrue(results.get(0).result().success());
        assertFalse(results.get(1).result().success());
        assertEquals("当前状态不可借: 已借出", results.get(1).result().message());
        assertTrue(results.get(2).result().success());
        assertTrue(results.get(3).result().success());
        assertEquals("借期 30 天", results.get(3).result().message());
        assertFalse(results.get(4).result().success());
        assertTrue(results.get(4).result().message().contains("不可归还"));
        assertEquals(List.of("借阅 BOOK-1(S-001/STUDENT)", "借阅 BOOK-1(S-002/STUDENT)",
                "归还 BOOK-1", "借阅 BOOK-1(T-001/TEACHER)", "归还 BOOK-2"),
                results.stream().map(LibraryCommandQueue.Execution::description).toList());
        assertEquals(0, queue.pendingCount());
        assertEquals(5, queue.executions().size());
        assertEquals(2, recordStore.count());
        assertEquals(BorrowedState.INSTANCE, catalog.find("BOOK-1").state());
    }

    @Test
    void S06_命令抛出运行时异常时记为失败且不中断队列() {
        queue.enqueue(new LibraryCommand() {
            @Override
            public CommandResult execute() {
                throw new IllegalStateException("故意失败");
            }

            @Override
            public String description() {
                return "故障命令";
            }
        });
        queue.enqueue(new BorrowCommand(library, request("T-001", UserCategory.TEACHER, "BOOK-2")));

        List<LibraryCommandQueue.Execution> results = queue.executeAll();

        assertEquals(2, results.size());
        assertEquals("故障命令", results.get(0).description());
        assertFalse(results.get(0).result().success());
        assertEquals("执行异常: 故意失败", results.get(0).result().message());
        assertTrue(results.get(1).result().success());
        assertEquals("借期 30 天", results.get(1).result().message());
        assertEquals(1, recordStore.count());
    }
}

package edu.course.demo.library;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 图书馆业务验收测试（对应 L01–L06 与 6.2 的借期、状态机、记录与事件）。
 */
class LibraryTest {

    private MiniApplicationContext context;
    private BookCatalog catalog;
    private BorrowRecordStore recordStore;
    private BorrowEventPublisher publisher;
    private EmailNoticeSender noticeSender;
    private AuditListener auditListener;
    private LibraryOperations operations;

    @BeforeEach
    void setUp() {
        context = new MiniApplicationContext();
        context.register("emailNotice", EmailNoticeSender.class, ScopeType.SINGLETON);
        context.register("bookCatalog", BookCatalog.class, ScopeType.SINGLETON);
        context.register("borrowRecordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
        context.register("borrowPolicyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
        context.register("borrowEventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
        context.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
        context.start();

        catalog = context.getBean(BookCatalog.class);
        recordStore = context.getBean(BorrowRecordStore.class);
        publisher = context.getBean(BorrowEventPublisher.class);
        noticeSender = context.getBean(EmailNoticeSender.class);
        auditListener = new AuditListener();
        publisher.addListener(new NoticeListener(noticeSender));
        publisher.addListener(auditListener);
        operations = context.getBean(LibraryOperations.class);

        catalog.add(new Book("BOOK-1", "设计模式"));
        catalog.add(new Book("BOOK-2", "Java 编程思想"));
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    private static BorrowRequest request(String borrower, UserCategory category, String bookId) {
        return new BorrowRequest(borrower, category, bookId);
    }

    @Test
    void L01_学生借可借图书成功且借期14天并记录状态() {
        BorrowOutcome outcome = operations.borrow(request("S-001", UserCategory.STUDENT, "BOOK-1"));

        assertTrue(outcome.accepted());
        assertEquals(14, outcome.loanDays());
        assertEquals(BorrowedState.INSTANCE, catalog.find("BOOK-1").state());
        assertEquals(1, recordStore.count());
        assertEquals(1, publisher.publishCount());
    }

    @Test
    void L02_教师借阅借期为30天() {
        BorrowOutcome outcome = operations.borrow(request("T-001", UserCategory.TEACHER, "BOOK-2"));

        assertTrue(outcome.accepted());
        assertEquals(30, outcome.loanDays());
        assertEquals(BorrowedState.INSTANCE, catalog.find("BOOK-2").state());
    }

    @Test
    void L03_重复借阅已借出图书被拒且状态记录与事件都不变() {
        operations.borrow(request("S-001", UserCategory.STUDENT, "BOOK-1"));

        BorrowOutcome outcome = operations.borrow(request("S-002", UserCategory.STUDENT, "BOOK-1"));

        assertFalse(outcome.accepted());
        assertEquals("当前状态不可借: 已借出", outcome.reason());
        assertEquals(BorrowedState.INSTANCE, catalog.find("BOOK-1").state());
        assertEquals(1, recordStore.count());
        assertEquals(1, publisher.publishCount());
        assertEquals(1, noticeSender.sendCount());
        assertEquals(1, auditListener.count());
    }

    @Test
    void L04_维护中的图书不能被借阅() {
        Book maintained = new Book("BOOK-3", "重构");
        maintained.markMaintenance();
        catalog.add(maintained);

        BorrowOutcome outcome = operations.borrow(request("S-001", UserCategory.STUDENT, "BOOK-3"));

        assertFalse(outcome.accepted());
        assertTrue(outcome.reason().contains("维护中"));
        assertEquals(0, recordStore.count());
        assertEquals(0, publisher.publishCount());
    }

    @Test
    void L05_已借出的图书归还后恢复可借并可再次借出() {
        operations.borrow(request("S-001", UserCategory.STUDENT, "BOOK-1"));

        ReturnOutcome returned = operations.returnBook("BOOK-1");

        assertTrue(returned.accepted());
        assertEquals(AvailableState.INSTANCE, catalog.find("BOOK-1").state());

        BorrowOutcome again = operations.borrow(request("S-002", UserCategory.STUDENT, "BOOK-1"));
        assertTrue(again.accepted());
        assertEquals(2, recordStore.count());
    }

    @Test
    void L06_未借出的图书不能归还() {
        ReturnOutcome outcome = operations.returnBook("BOOK-2");

        assertFalse(outcome.accepted());
        assertTrue(outcome.reason().contains("不可归还"));
        assertEquals(AvailableState.INSTANCE, catalog.find("BOOK-2").state());
    }

    @Test
    void 成功事件通知与审计各触发一次失败则不触发() {
        operations.borrow(request("S-001", UserCategory.STUDENT, "BOOK-1"));

        assertEquals(1, noticeSender.sendCount());
        assertEquals("借阅成功:BOOK-1:14天", noticeSender.sentNotices().get(0).message());
        assertEquals(1, auditListener.count());
        assertEquals("S-001|STUDENT|BOOK-1|14", auditListener.auditLines().get(0));

        operations.borrow(request("S-002", UserCategory.STUDENT, "BOOK-1"));

        assertEquals(1, noticeSender.sendCount(), "失败不应再发通知");
        assertEquals(1, auditListener.count(), "失败不应再写审计");
        assertEquals(1, publisher.publishCount(), "失败不应发布事件");
    }
}

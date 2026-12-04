package edu.course.demo.library;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 通知渠道适配测试（对应 L07–L08、T17–T18 与 6.2 的适配器要求）。
 */
class SmsAdapterTest {

    @Test
    void T17_适配器调用第三方一次并原样传递手机号与正文() {
        LegacySmsClient client = new LegacySmsClient();
        SmsNoticeAdapter adapter = new SmsNoticeAdapter(client);

        adapter.send("13800000000", "借阅成功:BOOK-1:14天");

        assertEquals(1, client.pushes().size());
        assertEquals("13800000000", client.pushes().get(0).phone());
        assertEquals("借阅成功:BOOK-1:14天", client.pushes().get(0).text());
    }

    @Test
    void T17_第三方返回失败时适配器抛出可识别异常() {
        LegacySmsClient client = new LegacySmsClient();
        client.setPushSucceeds(false);
        SmsNoticeAdapter adapter = new SmsNoticeAdapter(client);

        NotificationFailedException exception = assertThrows(NotificationFailedException.class,
                () -> adapter.send("13800000000", "借阅成功:BOOK-1:14天"));

        assertTrue(exception.getMessage().contains("13800000000"));
        assertEquals(1, client.pushes().size(), "失败也要记录一次第三方调用尝试");
    }

    @Test
    void T18_不改框架与借阅流程即可装配短信渠道() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("legacySmsClient", LegacySmsClient.class, ScopeType.SINGLETON);
            context.register("smsNotice", SmsNoticeAdapter.class, ScopeType.SINGLETON);
            context.register("bookCatalog", BookCatalog.class, ScopeType.SINGLETON);
            context.register("borrowRecordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
            context.register("borrowPolicyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
            context.register("borrowEventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
            context.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
            context.start();

            context.getBean(BookCatalog.class).add(new Book("BOOK-1", "设计模式"));
            context.getBean(BorrowEventPublisher.class)
                    .addListener(new NoticeListener(context.getBean(SmsNoticeAdapter.class)));

            BorrowOutcome outcome = context.getBean(LibraryOperations.class)
                    .borrow(new BorrowRequest("S-009", UserCategory.STUDENT, "BOOK-1"));

            assertTrue(outcome.accepted());
            LegacySmsClient client = context.getBean(LegacySmsClient.class);
            assertEquals(1, client.pushes().size());
            assertEquals("S-009", client.pushes().get(0).phone());
            assertEquals("借阅成功:BOOK-1:14天", client.pushes().get(0).text());
        }
    }
}

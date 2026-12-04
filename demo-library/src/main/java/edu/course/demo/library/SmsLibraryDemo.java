package edu.course.demo.library;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;

/**
 * 图书馆演示入口（短信渠道）：证明不改借阅流程、不改监听器即可切换通知渠道。
 *
 * <p>与 {@link LibraryDemo} 的唯一差别是"注册哪个通知实现"：这里注册第三方客户端与适配器，
 * 借阅服务、模板流程、监听器全部复用。
 *
 * <p>运行命令（在项目根目录）：
 * <pre>{@code
 * mvn -B -q -DskipTests compile
 * java -cp "minispring-core\target\classes;demo-library\target\classes" edu.course.demo.library.SmsLibraryDemo
 * }</pre>
 */
public final class SmsLibraryDemo {

    private SmsLibraryDemo() {
    }

    /**
     * 演示程序入口。
     *
     * @param args 未使用
     */
    public static void main(String[] args) {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("legacySmsClient", LegacySmsClient.class, ScopeType.SINGLETON);
            context.register("smsNotice", SmsNoticeAdapter.class, ScopeType.SINGLETON);
            context.register("bookCatalog", BookCatalog.class, ScopeType.SINGLETON);
            context.register("borrowRecordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
            context.register("borrowPolicyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
            context.register("borrowEventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
            context.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
            context.start();

            BookCatalog catalog = context.getBean(BookCatalog.class);
            catalog.add(new Book("BOOK-1", "设计模式"));

            LegacySmsClient smsClient = context.getBean(LegacySmsClient.class);
            BorrowEventPublisher publisher = context.getBean(BorrowEventPublisher.class);
            publisher.addListener(new NoticeListener(context.getBean(SmsNoticeAdapter.class)));

            LibraryOperations library = context.getBean(LibraryOperations.class);
            BorrowOutcome outcome = library.borrow(
                    new BorrowRequest("S-009", UserCategory.STUDENT, "BOOK-1"));
            System.out.println("借阅结果：" + (outcome.accepted()
                    ? "成功，借期 " + outcome.loanDays() + " 天"
                    : "拒绝，" + outcome.reason()));

            for (LegacySmsClient.Push push : smsClient.pushes()) {
                System.out.println("短信推送：phone=" + push.phone() + "，text=" + push.text());
            }
        }
    }
}

package edu.course.demo.library;

import edu.course.minispring.BeanAccessStats;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.ScopeType;

/**
 * 图书馆演示入口（邮件渠道）：装配容器并演示借阅、拒绝、归还与通知。
 *
 * <p>运行命令（在项目根目录）：
 * <pre>{@code
 * mvn -B -q -DskipTests compile
 * java -cp "minispring-core\target\classes;demo-library\target\classes" edu.course.demo.library.LibraryDemo
 * }</pre>
 *
 * <p>观察点：同一本书第二次借阅被拒绝且不新增记录、不产生事件；教师借期 30 天、学生 14 天；
 * 归还后重新可借；维护中的书不可借、未借出的书不可归还（状态模式的拒绝路径）；
 * 监听器与容器统计的数值。
 */
public final class LibraryDemo {

    private LibraryDemo() {
    }

    /**
     * 演示程序入口。
     *
     * @param args 未使用
     */
    public static void main(String[] args) {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("emailNotice", EmailNoticeSender.class, ScopeType.SINGLETON);
            context.register("bookCatalog", BookCatalog.class, ScopeType.SINGLETON);
            context.register("borrowRecordStore", BorrowRecordStore.class, ScopeType.SINGLETON);
            context.register("borrowPolicyRouter", BorrowPolicyRouter.class, ScopeType.SINGLETON);
            context.register("borrowEventPublisher", BorrowEventPublisher.class, ScopeType.SINGLETON);
            context.register("libraryService", LibraryService.class, ScopeType.SINGLETON);
            context.start();

            BookCatalog catalog = context.getBean(BookCatalog.class);
            catalog.add(new Book("BOOK-1", "设计模式"));
            catalog.add(new Book("BOOK-2", "Java 编程思想"));
            catalog.add(new Book("BOOK-3", "重构"));
            catalog.add(new Book("BOOK-4", "领域驱动设计"));
            catalog.find("BOOK-3").markMaintenance();

            EmailNoticeSender sender = context.getBean(EmailNoticeSender.class);
            AuditListener auditListener = new AuditListener();
            BorrowEventPublisher publisher = context.getBean(BorrowEventPublisher.class);
            publisher.addListener(new NoticeListener(sender));
            publisher.addListener(auditListener);

            LibraryOperations library = context.getBean(LibraryOperations.class);
            print("学生借阅 BOOK-1", library.borrow(
                    new BorrowRequest("S-001", UserCategory.STUDENT, "BOOK-1")));
            print("教师借阅 BOOK-2", library.borrow(
                    new BorrowRequest("T-001", UserCategory.TEACHER, "BOOK-2")));
            print("重复借阅 BOOK-1", library.borrow(
                    new BorrowRequest("S-002", UserCategory.STUDENT, "BOOK-1")));
            printReturn("归还 BOOK-1", library.returnBook("BOOK-1"));
            print("归还后再次借阅 BOOK-1", library.borrow(
                    new BorrowRequest("S-002", UserCategory.STUDENT, "BOOK-1")));
            print("借阅维护中的 BOOK-3", library.borrow(
                    new BorrowRequest("S-003", UserCategory.STUDENT, "BOOK-3")));
            printReturn("归还从未借出的 BOOK-4", library.returnBook("BOOK-4"));

            BorrowRecordStore store = context.getBean(BorrowRecordStore.class);
            System.out.println("借阅记录数：" + store.count());
            for (BorrowRecord record : store.records()) {
                System.out.println("记录：" + record);
            }
            System.out.println("通知数：" + sender.sendCount());
            for (EmailNoticeSender.SentNotice notice : sender.sentNotices()) {
                System.out.println("通知：" + notice.recipient() + " <- " + notice.message());
            }
            System.out.println("审计行数：" + auditListener.count());
            for (String line : auditListener.auditLines()) {
                System.out.println("审计：" + line);
            }
            BeanAccessStats stats = context.getBeanAccessStats();
            System.out.println("获取统计：总计=" + stats.totalRequests()
                    + "，成功=" + stats.successfulRequests()
                    + "，失败=" + stats.failedRequests());
        }
    }

    private static void print(String title, BorrowOutcome outcome) {
        System.out.println(title + "：" + (outcome.accepted()
                ? "成功，借期 " + outcome.loanDays() + " 天"
                : "拒绝，" + outcome.reason()));
    }

    private static void printReturn(String title, ReturnOutcome outcome) {
        System.out.println(title + "：" + (outcome.accepted() ? "成功" : "拒绝，" + outcome.reason()));
    }
}

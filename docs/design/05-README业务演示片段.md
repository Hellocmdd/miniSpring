# README 业务演示片段（供汇总）

README 由 C 牵头编写，本节是 A 只负责的部分：环境要求、构建命令、四个演示入口（场地登记、图书借阅、短信适配、命令队列）的运行方式。
内容均为实际执行过的命令与真实输出，可直接粘贴进 README。

## 业务演示命令

```bash
# 环境：JDK 21、Maven 3.9+，在项目根目录执行
mvn -B -DskipTests compile
```

Windows（PowerShell / cmd，类路径分隔符为 `;`）：

```powershell
java -Dstdout.encoding=UTF-8 -cp "minispring-core\target\classes;demo-venue\target\classes" edu.course.demo.venue.VenueDemo
java -Dstdout.encoding=UTF-8 -cp "minispring-core\target\classes;demo-library\target\classes" edu.course.demo.library.LibraryDemo
java -Dstdout.encoding=UTF-8 -cp "minispring-core\target\classes;demo-library\target\classes" edu.course.demo.library.SmsLibraryDemo
java -Dstdout.encoding=UTF-8 -cp "minispring-core\target\classes;demo-library\target\classes" edu.course.demo.library.CommandQueueDemo
```

Linux / macOS（类路径分隔符为 `:`）：

```bash
java -Dstdout.encoding=UTF-8 -cp "minispring-core/target/classes:demo-venue/target/classes" edu.course.demo.venue.VenueDemo
java -Dstdout.encoding=UTF-8 -cp "minispring-core/target/classes:demo-library/target/classes" edu.course.demo.library.LibraryDemo
java -Dstdout.encoding=UTF-8 -cp "minispring-core/target/classes:demo-library/target/classes" edu.course.demo.library.SmsLibraryDemo
java -Dstdout.encoding=UTF-8 -cp "minispring-core/target/classes:demo-library/target/classes" edu.course.demo.library.CommandQueueDemo
```

说明：

- 控制台为 GBK 时必须带 `-Dstdout.encoding=UTF-8`，否则中文回执与通知内容乱码。
- `LibraryDemo` 用邮件通知渠道，`SmsLibraryDemo` 用短信适配器（`LegacySmsClient` 为模拟实现），
  两个入口装配的是同一套借阅主流程。
- 全量测试用 `mvn -B clean verify`（10 个测试类、44 个用例）。

## VenueDemo 关键输出

```
回执：场地已登记:A-801:教学楼201
登记数：1
通知数：1
通知：小林 <- 场地已登记:A-801:教学楼201
获取统计：总计=2，成功=2，失败=0
```

## LibraryDemo 关键输出

```
学生借阅 BOOK-1：成功，借期 14 天
教师借阅 BOOK-2：成功，借期 30 天
重复借阅 BOOK-1：拒绝，当前状态不可借: 已借出
归还 BOOK-1：成功
归还后再次借阅 BOOK-1：成功，借期 14 天
借阅维护中的 BOOK-3：拒绝，当前状态不可借: 维护中
归还从未借出的 BOOK-4：拒绝，当前状态不可归还: 可借
借阅记录数：3
通知数：3
审计行数：3
获取统计：总计=5，成功=5，失败=0
```

> 上面的输出是关掉了 JUL 行首（`-Djava.util.logging.SimpleFormatter.format=%5$s%n`）后的结果。
> 不关时拦截器日志以 `log-enter:borrow`、`timer-start:borrow`、`timer-end:borrow:12ms`、
> `log-exit:borrow` 的形式输出在业务结果之前，正好展示了 AOP 的执行顺序。

## SmsLibraryDemo 关键输出

```
借阅结果：成功，借期 14 天
短信推送：phone=S-009，text=借阅成功:BOOK-1:14天
```

## CommandQueueDemo 关键输出

```
待执行命令数：5
1. 借阅 BOOK-1(S-001/STUDENT) -> 成功：借期 14 天
2. 借阅 BOOK-1(S-002/STUDENT) -> 失败：当前状态不可借: 已借出
3. 归还 BOOK-1 -> 成功：归还成功
4. 借阅 BOOK-1(T-001/TEACHER) -> 成功：借期 30 天
5. 归还 BOOK-2 -> 失败：当前状态不可归还: 可借
执行后待执行命令数：0
借阅记录数：2
```

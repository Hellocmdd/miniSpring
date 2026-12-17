# MiniSpring

用 JDK 反射与动态代理实现的一个迷你 IoC / AOP 容器，另附场地预约（demo-venue）与图书借阅（demo-library）两个演示业务，作为《软件开发框架与设计模式实践》综合大作业的代码部分。

- `minispring-core` 只依赖 JDK 与 JUnit 5（测试），不依赖 Spring、Guice 或任何演示模块。
- 容器通过**显式注册**启动：业务类先登记为 `BeanDefinition`，容器启动后才按需创建实例。
- 对象增强只使用 JDK 接口代理，固定「日志在外、计时在内」两层拦截器。

## 环境要求

| 项目 | 版本 / 说明 |
| --- | --- |
| JDK | 21（源码与编译目标均为 21） |
| Maven | 3.9 及以上 |
| 测试框架 | JUnit 5（版本由父 POM 的 BOM 统一管理） |

Windows PowerShell 下若 `java -version` 是 17 而 Maven 读的是默认 `JAVA_HOME`，请在每条命令前显式指定：

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'   # 按本机 JDK 21 安装目录修改
```

## 构建

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'   # 按本机 JDK 21 安装目录修改
mvn -B clean verify
```

`verify` 会依次编译四个模块并运行 `minispring-tests` 中的全部测试。只编译不跑测试：

```powershell
mvn -B -q -DskipTests compile
```

## 运行演示

先编译，再直接以 `target\classes` 为 classpath 运行四个入口（无需 `exec` 插件）：

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'   # 按本机 JDK 21 安装目录修改
mvn -B -q -DskipTests compile

java -cp "minispring-core\target\classes;demo-venue\target\classes" edu.course.demo.venue.VenueDemo
java -cp "minispring-core\target\classes;demo-library\target\classes" edu.course.demo.library.LibraryDemo
java -cp "minispring-core\target\classes;demo-library\target\classes" edu.course.demo.library.SmsLibraryDemo
java -cp "minispring-core\target\classes;demo-library\target\classes" edu.course.demo.library.CommandQueueDemo
```

`LibraryDemo` 走邮件通知渠道，`SmsLibraryDemo` 走第三方短信适配器；两者注册的业务类相同，只有「注册哪个 `NoticeSender`」不同。`CommandQueueDemo` 演示命令队列：失败命令被逐条记录，后续命令继续执行。

组件扫描无独立演示入口，用法见 `ComponentScanTest`：在 `start()` 前调用 `context.scan("包名")`，再按名称或接口 `getBean()`。

控制台为 GBK 时中文日志可能乱码，可追加参数只输出日志正文：

```powershell
java '-Dstdout.encoding=UTF-8' '-Djava.util.logging.SimpleFormatter.format=%5$s%n' -cp "minispring-core\target\classes;demo-venue\target\classes" edu.course.demo.venue.VenueDemo
```

## 模块说明

| 模块 | 职责 | 依赖 |
| --- | --- | --- |
| `minispring-core` | 容器：注册/扫描、状态机、构造器注入、作用域、生命周期、JDK 代理、拦截器、访问统计 | JDK；JUnit 5（仅测试） |
| `demo-venue` | 场地预约：登记记录、回执、通知负责人 | `minispring-core` |
| `demo-library` | 图书借阅：借期策略、图书状态机、借阅记录、成功事件与监听器、短信适配器、命令队列 | `minispring-core` |
| `minispring-tests` | 独立测试 Bean、故障场景与集成测试（T01–T18、V01–V02、L01–L08、S01–S06） | core、两个 demo、JUnit 5 |

依赖方向单向：`demo-* → minispring-core`，core 不反向依赖任何演示模块。

## 已实现能力

- **注册与状态**：`register(name, type, scope)` 只保存定义；`start()` 后进入 `RUNNING` 才能创建；`close()` 幂等，关闭后拒绝获取。
- **查找**：按名称精确匹配；按类型使用「注册实现类可赋值」关系；零候选报缺失、多候选报歧义。
- **依赖注入**：只支持「恰好一个 public 构造器」的构造器参数注入，多候选用 `@Qualifier` 指定；循环依赖检测并输出完整路径。
- **作用域**：`singleton` 缓存最终对外对象（可能是代理），`prototype` 每次新建；容器保存原始目标用于销毁。
- **生命周期**：`@Init` / `@Destroy` 每个目标对象最多各执行一次；销毁按初始化完成顺序逆序执行，单个异常不影响其余清理。
- **AOP**：`@Monitored` 标记实现类 public 方法，框架自动生成接口代理；固定「日志外层、计时内层」，业务异常原样传播且两层 finally 都执行。
- **访问统计**：`BeanFactory` 统一获取接口 + `MetricsBeanFactory` 装饰器，统计总数/成功/失败，递归依赖解析不重复计数。
- **业务**：场地登记回执与通知；学生 14 天、教师 30 天借期；可借/已借出/维护中三态；借阅成功事件通知与审计各一次；短信适配器把 `NoticeSender.send` 翻译为 `LegacySmsClient.pushText`。
- **进阶选做**：`scan("包名")` 发现 `@Component` 类并只登记 singleton 定义（仅 NEW 状态、仅普通编译输出目录，不扫 JAR/模块路径）；`LibraryCommand` + `LibraryCommandQueue` 暂存借阅/归还命令，顺序执行、失败记录后继续，不做撤销/回滚。

## 测试

`minispring-tests` 现有 44 个用例，覆盖任务书 T01–T18、V01–V02、L01–L08 与两项选做 S01–S06，并包含重复注册、缺失 Bean、多个 public 构造器、关闭后获取、无接口却标注 `@Monitored` 等异常路径。

## 已知限制

- 只保证单线程正确，没有并发容器语义。
- 只支持构造器注入，不支持字段 / Setter 注入、集合注入、可选依赖。
- 只支持 JDK 接口代理：无接口的类不能增强，不支持类代理、切点表达式、事务。
- 不处理 `this.self()` 形式的自调用。
- 使用 `prototype` 的对象由使用方负责丢弃，容器不调用其 `@Destroy`。
- 事件发布器与监听器在业务模块装配，框架本身不提供事件总线。
- 扫描不处理组合/继承注解与自定义 Bean 名称；命令队列不撤销、不回滚、不异步。
- 业务数据全在内存，无数据库、无 HTTP 接口、无真实邮件/短信发送。

## 目录约定

`.agent/` 存放本项目给 AI 协作使用的规范与提示词（角色、代码风格、Javadoc 注释规范、测试与文档写作、Git 流程），随仓库提交但不属于交付物、不参与构建。

## 许可证

MIT，见 [LICENSE](LICENSE)。

# AGENT.md —— MiniSpring 仓库协作约定

本文件面向所有参与本项目的人与 AI 助手。**先读本文件，再按"规范索引"按需加载**其余文件；不要一次读完整个 `.agent/`。

---

## 1. 角色

你在这个仓库里是**协作者，不是决策者**。

- 你可以提出方案、写代码、跑测试、写文档，但**不能代替课程组决定需求边界**。需求只来自任务书 `docs/大作业.docx` 与已冻结的契约文档。
- **只做自己角色范围内的工作**：角色与负责模块以 `docs/分工与个人贡献率.md` 为准；不属于本角色的模块，只做只读分析与提出建议，不改实现、不改契约。
- **结论必须可核查**：说"已通过"就必须有真实命令与输出；没跑过就写"未验证"，并列出验证命令。无法验证的设计取舍写成 `TODO(<模块>): 待确认 —— <问题>`。
- **不得代填**分工、贡献率、个人总结、答辩陈述；这些只能由本人确认后落笔。
- 岗位不固定：同一个人可以今天写 core、明天写测试。不要用身份限制谁能改哪个文件，用**模块边界**限制。

---

## 2. 项目速览

**目标**：实现一个简化版 IoC/AOP 容器（MiniSpring），并用两套业务演示它：场地登记（demo-venue）、图书借阅（demo-library）。框架层与业务层都必须体现任务书要求的十一处设计模式。

| 模块 | 职责 | 允许依赖 |
|------|------|---------|
| `minispring-core` | 容器、DI、作用域、生命周期、代理、统计装饰器 | 仅 JDK + JUnit5(test) |
| `demo-venue` | 场地登记业务与演示入口 | core |
| `demo-library` | 图书借阅业务与短信适配器演示 | core |
| `minispring-tests` | 框架/业务/集成测试与故障场景 Bean | core、demo-venue、demo-library、JUnit5 |

**关键事实**

- 构建：Maven 多模块，`maven.compiler.release=21`；测试 JUnit 5（junit-bom 5.10.2）。
- 本机 `mvn` 默认使用 `JAVA_HOME=D:\DevelopesKits\Java\jdk17`，**跑构建前必须切到 JDK 21**：
  `$env:JAVA_HOME='D:\DevelopesKits\Java\jdk21'`。
- 公开入口：`edu.course.minispring.MiniApplicationContext`（`register` / `start` / `getBean(String)` / `getBean(Class)` / `getBeanAccessStats` / `close`）。
- 注解：`@Qualifier`（构造器参数）、`@Init`、`@Destroy`（public 无参 void）、`@Monitored`（public 业务实现方法）。
- 业务契约细节（借期 14/30 天、三状态、事件只发一次、短信适配失败映射）见任务书第 6 章，**不得擅自改动**。

**常用命令**（在项目根目录执行）

```powershell
# 编译 + 测试（必须 JDK 21）
$env:JAVA_HOME='D:\DevelopesKits\Java\jdk21'
mvn -B clean verify

# 只编译
mvn -B -DskipTests compile

# 场地演示
java -cp "minispring-core\target\classes;demo-venue\target\classes" edu.course.demo.venue.VenueDemo

# 图书演示（邮件 / 短信两种装配）
java -cp "minispring-core\target\classes;demo-library\target\classes" edu.course.demo.library.LibraryDemo
java -cp "minispring-core\target\classes;demo-library\target\classes" edu.course.demo.library.SmsLibraryDemo
```

> Windows 控制台若出现中文乱码，先执行 `chcp 65001`，并给 `java` 加 `'-Dstdout.encoding=UTF-8'`。

**当前实现状态（写于 2026-12-04，改动后请同步本节）**

- 已实现：显式注册与状态机、单构造器 DI、`@Qualifier` 消歧、循环依赖路径检测、singleton/prototype、`@Init`/`@Destroy`（逆序、重复 close 不重复销毁）、统计计数（在 `MiniApplicationContext` 外层）。
- 未实现：`@Monitored` 的 JDK 接口代理与日志/计时拦截器、`MetricsBeanFactory` 装饰器、`minispring-tests` 用例。**在补完前，任何"代理已生效"的说法都是不成立的。**

---

## 3. 角色与任务

开工前先用一句话确认本次任务类型，并对照"完成条件"：

| 类型 | 典型请求 | 完成条件 |
|------|---------|---------|
| `[实现]` | 实现某接口/某模式/某 Bean | 代码可编译；相关测试通过；Javadoc 齐全；说明改了哪些文件 |
| `[测试]` | 补测试/复现缺陷 | 失败先复现，再修；给出真实运行输出；不放宽断言 |
| `[审查]` | 审查某个改动 | 按 `review.md` 输出结论与位置，不写"LGTM" |
| `[文档]` | README / 设计文档 | 事实与命令真实可执行；结构符合 `docs-style.md` |
| `[发布]` | 打包、提交 | 按 `release.md` 与 `commit-push-confirm.md` 逐次确认 |
| `[Git]` | 分支、提交、合并 | 写操作逐次确认；说明影响范围 |
| `[其它]` | 讨论、答疑 | 先给结论，再给依据 |

模块归属不清时：**只读分析，不落盘**，先问清楚再改。

---

## 4. 规范索引（按需加载）

| 场景 | 加载 |
|------|------|
| 写 Java 代码 | `conventions/code-style.md` |
| 写注释/Javadoc | `conventions/comment-style.md`（本项目强制 Javadoc 规范） |
| 写文档/README | `conventions/docs-style.md` |
| 提交、分支、合并 | `conventions/git-workflow.md`、`conventions/commit-push-confirm.md` |
| 审查改动 | `review.md` |
| 写测试 | `test-writer.md` |
| 写交付文档 | `docs-writer.md` |
| 打包发布 | `release.md` |

---

## 5. 硬性约束

- **N1 不得违反已冻结契约**：`MiniApplicationContext` 的公开方法签名、四个注解的语义、任务书第 6 章的业务规则表，一经确认不得单方面修改；确需修改先改契约文档并说明影响面。
- **N2 不得越界依赖**：`minispring-core` 不得依赖 Spring/Guice/任何第三方 IoC，也不得依赖任一 demo 模块；demo 模块之间不得互相依赖；测试模块可以被 demo 依赖之外的任何东西依赖，但业务模块不得反向依赖测试。
- **N3 不得把业务规则写进框架**：core 里不允许出现"借期""场地""图书"等业务词汇；业务差异只能通过接口与注册表体现。
- **N4 不得编造事实**：测试结果、命令输出、性能数字必须来自真实执行；没跑就写"未执行"。
- **N5 不得改变给定业务规则**：14/30 天、三状态转换、成功事件只发一次、被拒不改状态不加记录不发事件、`pushText` 返回 false 抛 `NotificationFailedException`。
- **N6 不得擅自引入依赖**：可用技术栈只有 JDK 21 + JUnit 5；新增依赖必须先说明理由并获得确认。
- **N7 不得实现范围外功能**：`@Component` 扫描、命令队列属于选做，未确认前不实现；不要顺手加"更好用"的 API。
- **N8 不得留下不稳定输出**：core 内不允许 `System.out`/`printStackTrace`，需要日志用 `java.util.logging`；控制台输出只允许出现在 demo 的 `main` 与测试断言消息里。
- **N9 不得擅自做 Git 写操作**：`commit`、`push`、`merge`、`rebase`、`tag` 均需逐次确认。
- **N10 不得把提示词/内部约定写进业务代码**：业务类只描述业务。
- **N11 不在 `.agent` 里写死真实姓名与分工**：分工写进 `docs/分工与个人贡献率.md`，本目录只写角色与规则。
- **N12 不提交构建产物与敏感物**：`target/`、`.idea/`、`*.iml`、密钥、临时解析文件一律不进版本库。

---

## 6. 默认工作流

1. 确认任务类型与范围（第 3 节表格），一句话复述目标。
2. 取上下文：读相关源码与契约文档，不要凭记忆改代码。
3. 按"规范索引"只加载本次需要的规范。
4. 找冲突：新需求是否与 N1/N2/N5 冲突？冲突先停下来说明。
5. 落盘实现或文档。
6. 自检：`mvn clean verify`（或说明为何无法运行），检查 Javadoc 与模块边界。
7. 输出变更说明：改了什么、为什么、如何验证、剩余风险。

---

## 7. 输出格式

- 代码：给出完整文件与相对路径；不要只给片段。
- 文档：Markdown，标题层级从 `##` 开始，避免与文档标题冲突。
- 命令：注明执行目录与所需环境变量（尤其 `JAVA_HOME`）。
- 结论：第一行给结论（"通过 / 需修改 / 阻断"），随后才是依据。

---

## 8. 交付前自检

- [ ] `mvn -B clean verify` 真实跑过，输出可复述
- [ ] 没有 core → demo、demo → demo 的依赖
- [ ] 新增 public 类型/方法都有 Javadoc 摘要、`@param`、`@return`、`@throws`
- [ ] 没有 `System.out` 进入 core；没有注释掉的死代码
- [ ] 失败路径有测试或至少有诚实的"未覆盖"说明
- [ ] `.agent/` 与 README 中的命令与当前代码一致（命令改了就同步改）
- [ ] 没有把 `target/`、`.idea/`、密钥带进提交

---

## 9. 禁区

- 不复制 Spring/Guice 源码，不导入其包。
- 不为了"演示通过"写死业务输出或跳过断言。
- 不在测试里 mock 被测对象本身（容器、业务服务必须用真实实例）。
- 不修改 `LegacySmsClient` 的 `final` 声明与 `pushText(String, String)` 签名。
- 不把 `@Monitored` 用在没有接口的实现类上并假装能工作。
- 不在未确认的情况下删除他人正在使用的公开方法。

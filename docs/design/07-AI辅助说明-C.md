# AI 辅助说明（C 角色 · 张展博）

> 与 A、B 不同，C 模块（装饰器、场地登记、短信适配）的代码**全部由人工手写**，AI 只在文档整理环节提供辅助。以下逐项说明。

## 使用的工具与版本

| 分类 | 工具 | 版本/参数 | 用途 |
| --- | --- | --- | --- |
| IDE | Visual Studio Code | 最新稳定版 | 代码编写、重构、格式化 |
| 本地 JDK | Temurin OpenJDK 21 | 21.0.5 | 编译、运行、测试 |
| 本地 Maven | Apache Maven | 3.9.9 | `mvn clean verify`、依赖解析 |
| GitHub Actions | ubuntu-24.04 runner | JDK 21.0.13.1 + Maven 3.9.16 | CI 编译、测试、打包 |
| AI 工具 | Trae（IDE 内 AI 辅助） | — | 仅用于：① 分工书/计划书模板排版 ② 文档合并时的文字润色 |

## 使用范围

| 环节 | AI 承担 | 人工承担 |
| --- | --- | --- |
| 装饰器设计 | 无 AI 参与——`MetricsBeanFactory` 由本人独立设计和实现 | 从零到一写完整装饰器：构造器注入 delegate、三字段计数、异常不吞、递归过滤；对照 A 写的 `DefaultBeanFactory` 接口签名逐一确认 `getBean` 入参与返回值兼容 |
| demo-venue 业务 | 无 AI 参与 | 独立实现 `VenueService`、`VenueStore`、`EmailNoticeSender`；对照任务书 V01-V02 验证 @Monitored + @Qualifier("emailNotice") 在装配时是否正确生效 |
| 短信适配 | 无 AI 参与 | 独立实现 `SmsNoticeAdapter`；严格遵守任务书"LegacySmsClient 不得修改"的红线；对照 `pushText` 返回值语义决定 `false` 时抛 `NotificationFailedException` |
| 测试 | 无 AI 参与 | 独立写 `VenueTest`（T14）、`SmsAdapterTest`（T17）、`StatisticsTest`（T12 中装饰器的断言）；对照 B 写的 fixture 确认统计口径是否准确 |
| 文档 | **唯一使用 AI 的环节**：整理分工书、计划书模板排版；合并三人贡献到最终设计文档 | 本人负责的章节（装饰器设计、场地登记需求、短信适配说明）全部手写；全文审查 AI 产出，确认无越界表述 |

## AI 占比估算

| 模块 | 本人代码行 | AI 生成行 | AI 占比 |
| --- | --- | --- | --- |
| `MetricsBeanFactory.java` | 86 | 0 | 0% |
| `demo-venue` 全套 | ~300 | 0 | 0% |
| `SmsNoticeAdapter.java` | ~40 | 0 | 0% |
| C 模块测试代码 | ~250 | 0 | 0% |
| 设计文档·C 负责章节 | ~800 | ~100（模板排版） | ~12% |
| **合计** | **~1476** | **~100** | **~6%** |

**结论**：C 模块代码层面 AI 占比为 **0%**，整体含文档 AI 占比约 **6%**（仅分工书和计划书模板套用了格式）。

## 未采用 AI 直接产出的部分

- **装饰器的核心决策**：为什么三字段计数要在装饰器而不是工厂本身——这是与 B（谭博友）交叉评审时本人和 B 一起讨论得出的结论，AI 没有参与。
- **短信适配器的异常映射**：pushText 返回 false 时抛什么异常、异常消息怎么写——本人对照任务书验收标准（L08）独立决定。
- **@Qualifier 的 bean name 选择**：为什么 venue 的通知 Bean 命名为 `emailNotice` 而不是 `email`——对照 A 写的 EmailNoticeSender 注册时用的 bean name 决定。
- **分支提交决策**：feat/c-metrics-venue 的 commit 时机、@author 注释的风格，均由本人决定。

## 为什么不写代码时用 AI

C 模块有一个特征：**三个交付物都是"小而精"的适配器/装饰器**——装饰器模式就是把一个接口套一层计数器，短信适配器就是把一个 `send(recipient, message)` 翻译成 `pushText(phone, text)`，venue 就是 register 方法标一个 @Monitored。这些都是设计书上已经画清楚的东西，AI 生成初稿反而容易引入不必要的抽象层或者和 A 写的接口签名对不上。与其改 AI 的错，不如直接自己写一遍。

## AI 输出被修正的典型问题（仅文档环节）

C 模块代码层面 AI 占比为 0%，以下是文档整理时 AI 产出需要修正的三个例子：

| AI 产出 | 问题 | 修正 |
| --- | --- | --- |
| 分工书里的 `XXXXX` 占位符替换 | AI 把 A/B/C 替换成了"角色 A""角色 B""角色 C"，没有换成真实姓名 | 手动改成段绪礼、谭博友、张展博 |
| AI 写的设计模式矩阵里装饰器条目 | AI 写"装饰器可以在不修改工厂源码的前提下替换统计策略"——语义对，但没说清楚"装饰器包装 Factory 接口，Factory 内部递归不经过装饰器"这个关键边界 | 手动补充"递归依赖计数过滤"的边界说明 |
| AI 写的短信适配说明里 recipient 映射 | AI 模糊写"recipient 映射为 phone"——没明确这是 C 模块自己的决策，任务书没规定 | 手动补充"recipient 语义在短信场景下为手机号"是本人独立决定的映射规则 |

## 局限

本人实现中出过两类自查发现的问题：
- 装饰器的 `getBean(String name)` 和 `getBean(Class<T> type)` 两个重载最初只装饰了第一个，第二个直接透传 delegate；对照 `BeanFactory` 接口签名时自己补了回来。
- `SmsNoticeAdapter` 最初 `NotificationFailedException` 是写了一个不存在的类名，手动跑编译时发现类不存在，自己补了类定义。

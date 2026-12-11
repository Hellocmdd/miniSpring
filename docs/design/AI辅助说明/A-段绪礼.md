# AI 辅助开发说明（A · 段绪礼）

> 用途：最终 docx「AI 辅助开发说明」章节的 A 段落。负责范围：框架核心 + 图书借阅业务核心。

## 使用范围

| 环节 | AI 承担 | 人工承担 |
| --- | --- | --- |
| 工程骨架 | 生成父 pom 与四个子模块 pom、目录结构、`.gitignore` | 核对 JDK 21 与依赖版本、确认模块边界 |
| 容器核心 | 起草 `MiniApplicationContext`、`BeanDefinitionRegistry`、`ConstructorResolver`、两个 `Scope`、`InitDestroyLifecycle` 初稿 | 按契约逐条核对（唯一构造器、限定符、循环依赖路径、销毁逆序）、补边界用例 |
| 业务模块 | 起草 `LibraryService`、`AbstractBorrowWorkflow`、`BookState` 状态对象、事件与监听器 | 裁定借期与状态规则、确定拒绝语义与事件次数 |
| 测试 | 生成 T01–T08、L01–L06 用例骨架与夹具 | 复核断言是否真能失败、确认失败路径覆盖 |
| 文档 | 整理实现映射表、计算模型伪代码、决策记录 | 确认数字来自真实运行、审查结论表述 |

## 未直接采信的部分

- 所有「测试通过」「演示输出」数字来自本机实际执行（`mvn -B clean verify` 与 demo 日志），没有采信 AI 转述。
- 对外 API、注解契约、A/B/C 模块归属以任务书与 `docs/分工与个人贡献率.md` 为准，AI 只做实现与整理。
- 分支、提交时机、是否推送由组员确认后执行。

## 局限

AI 初稿出现过三类问题，均由人工发现并修正：状态枚举无法表达拒绝原因（改为状态对象）、`ReturnOutcome` 静态工厂与 record 访问器重名、演示命令未配 `exec` 插件导致不可执行。

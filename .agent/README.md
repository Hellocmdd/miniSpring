# .agent 目录说明

本目录存放**给 AI 助手与人共用的协作约定**。它随仓库一起提交，但：

- 不属于项目交付物，不写入设计文档，不参与构建（不在任何 Maven 模块的编译路径内）；
- **不要**加入 `.gitignore`；
- 目录内文件可以随时修订，修订不需要改版本号。

## 文件索引

| 文件 | 用途 |
|------|------|
| `AGENT.md` | 总入口：角色、项目速览、硬性约束、默认工作流 |
| `README.md` | 本文件：目录用途与修改规则 |
| `review.md` | 代码审查的检查顺序与输出格式 |
| `test-writer.md` | 测试矩阵、断言要求、运行方式 |
| `docs-writer.md` | README 与设计文档的写作骨架 |
| `release.md` | 打包、校验、提交清单 |
| `conventions/code-style.md` | Java 编码规范 |
| `conventions/comment-style.md` | Javadoc 注释规范（本项目强制） |
| `conventions/docs-style.md` | 文档写作规范 |
| `conventions/git-workflow.md` | 分支模型、提交信息、合并流程 |
| `conventions/commit-push-confirm.md` | Git 写操作的逐次确认协议 |

## 两类提示词

- **场景型**（放在本目录根）：`review.md`、`test-writer.md`、`docs-writer.md`、`release.md`。描述"某类任务怎么做"。
- **规范型**（放在 `conventions/`）：`code-style.md`、`comment-style.md`、`docs-style.md`、`git-workflow.md`、`commit-push-confirm.md`。描述"任何任务都要遵守的规则"。

## 使用方式

1. 任何任务先读 `AGENT.md`；
2. 按 `AGENT.md` 第 4 节的规范索引，只加载本次需要的文件；
3. 与用户已明确的要求冲突时，以用户当前指令为准，并在回复中说明冲突点。

## 修改规则

- 新增场景型文件：在 `AGENT.md` 第 4 节索引与本节文件索引**同时登记**。
- 新增规范型文件：先放进 `conventions/`，再在两处索引登记。
- 不写死成员真实姓名与贡献率（见 `AGENT.md` N11）。
- 不复制课程/他人的内部规则原文；需要引用时写"依据任务书第 X 章"。

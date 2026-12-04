# conventions 目录说明

本目录存放**规范型**提示词：与具体任务无关、任何一次改动都要遵守的规则。

| 文件 | 约束什么 | 何时加载 |
|------|---------|---------|
| `code-style.md` | Java 代码结构与风格 | 写/改 Java 代码 |
| `comment-style.md` | Javadoc 注释（本项目强制） | 新增或修改任何 public 成员 |
| `docs-style.md` | README 与设计文档 | 写文档 |
| `git-workflow.md` | 分支、提交信息、合并 | 任何 Git 操作前 |
| `commit-push-confirm.md` | Git 写操作确认协议 | 执行 commit/push/merge 前 |

使用规则：

- 按需加载，不要预读全部；
- 与 `AGENT.md` 冲突时以 `AGENT.md` 的硬性约束为准；
- 与用户当前指令冲突时以用户指令为准，并在回复中说明冲突点；
- 新增规范文件要在 `AGENT.md` 第 4 节与本文件同时登记。

# Git 写操作确认协议

AI 助手在 Git 上的**任何写操作都必须逐次确认**，不得因为"上次已确认"而直接执行。

## 1. 必须逐次确认的操作

- `git add`（含 `git add -A`）
- `git commit`
- `git push`（含强制推送，默认禁止 `--force`）
- `git merge`、`git rebase`、`git cherry-pick`
- `git reset`（任何模式）、`git restore`、`git checkout -- <文件>`
- `git branch -d/-D`、`git tag`、`git stash drop/clear`
- 修改 `.gitignore` 导致已跟踪文件被忽略

## 2. 无需确认的操作

`git status`、`git log`、`git diff`、`git show`、`git branch --list`、`git rev-parse` 等只读查询。

## 3. 确认请求格式

执行写操作前，先输出一段确认请求：

```text
[待确认] 操作：git commit
- 变更范围：3 个文件（core/...、tests/...、README.md）
- 提交信息：<完整信息>
- 风险：无破坏性变更；不影响公开 API
- 请确认是否执行？
```

## 4. 分批规则

- `commit` 与 `push` **分开确认**，不得合并成一次确认。
- 一次涉及多个逻辑改动的提交，先拆分为多个提交并分别确认。
- 同一会话中，每次新的写操作都要重新确认；之前的同意不覆盖新的操作。

## 5. 例外与升级

- 用户明确要求"直接提交并推送"时，可在该次请求范围内执行，但仍要在执行后报告实际命令与结果。
- 遇到 merge/rebase 冲突、需要强推、需要改写历史（`reset --hard`、`rebase -i`）时，**停止并询问**，不得自行决策。
- 撤销已推送的提交只能通过新提交（`revert`），不得强推覆盖 `main`。

## 6. 执行前自检

- [ ] 已展示 `git status` 与 `git diff --stat`
- [ ] 没有把 `target/`、`.tmp/`、密钥带进暂存区
- [ ] 提交信息符合 `git-workflow.md` 第 3 节
- [ ] 确认请求已发出并获得同意
- [ ] 执行后报告实际输出（hash、分支、是否推送成功）

# AI 辅助开发说明（C · 张展博）

> 用途：最终 docx「AI 辅助开发说明」章节的 C 段落。负责范围：装饰器 + 场地登记 + 短信适配 + 设计文档。

## 使用范围

| 环节 | AI 承担 | 人工承担 |
| --- | --- | --- |
| 访问统计 | 起草 `BeanFactory` / `MetricsBeanFactory` / `BeanAccessStats` | 裁定统计口径只覆盖对外 `getBean`，递归依赖不计数、异常不吞、快照不可变 |
| 场地登记 | 起草 `VenueService`、`NoticeSender` / `EmailNoticeSender` 与 `VenueDemo` | 定死「保存 → 回执 → 通知 → 返回」顺序、`@Qualifier("emailNotice")` 与回执文本；记录列表内联在 `VenueService` |
| 短信适配 | 起草 `SmsNoticeAdapter`、`NotificationFailedException` | 确认不修改 `LegacySmsClient` 签名，`pushText` 返回 false 映射为明确异常 |
| 设计文档 | 汇总四模型、四张图、十一处模式矩阵与 README 片段 | 核对每个结论有代码或真实执行支撑，压缩重复表述 |

## 未直接采信的部分

- 演示输出与测试结果以本机真实运行为准，未使用 AI 生成的「示例输出」。
- 第三方 `LegacySmsClient` 的不可修改性、core 不反向依赖 demo 的边界由任务书直接约束，AI 不得绕过。
- 封面与成员信息由组员提供，AI 不编造学号或教师姓名。

## 局限

AI 初稿的问题：装饰器曾把内部递归也计数（通过 T13 发现并改为只在容器对外入口包一层）；短信适配曾把「成功」直接当 boolean 返回，未定义失败异常；场地登记的通知与回执顺序曾颠倒。三处均以测试或任务书原文核对后修正。

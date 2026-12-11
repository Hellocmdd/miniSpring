# 个人总结（C · 张展博）

> 负责范围：装饰器 + 场地登记 + 短信适配 + 设计文档。

**负责范围**：`BeanFactory` / `MetricsBeanFactory` / `BeanAccessStats`、demo-venue 场地登记、`SmsNoticeAdapter` 短信适配、设计文档汇总。

**涉及的设计模式**：

- **装饰器模式**（`MetricsBeanFactory`）：解决"无侵入统计 Bean 获取情况"的需求。`MetricsBeanFactory` 与被装饰的 `DefaultBeanFactory` 实现同一个 `BeanFactory` 接口，容器只在对外 `getBean` 处包一层。改变是统计逻辑与创建逻辑分离，不改工厂、不影响作用域与代理；代价是多一层间接调用，且必须保证内部递归不经过装饰器，否则会多计。
- **适配器模式**（`SmsNoticeAdapter`）：解决"第三方 `LegacySmsClient.pushText` 与业务 `NoticeSender.send` 契约不兼容"且第三方类不可修改的问题。`send(recipient, message)` 翻译成 `pushText(phone, text)`，返回 false 抛 `NotificationFailedException`。改变是变化被限制在适配层，第三方类与借阅主流程都不用改；代价是失败语义由适配器定义，业务要约定哪些异常可识别。

**设计与实现总结**：统计需求用装饰器实现而不改容器内部——`MiniApplicationContext` 只在对外 `getBean` 处包一层 `MetricsBeanFactory`，工厂内部递归解析依赖直接走 `DefaultBeanFactory`，因此一次外部请求只计一次，异常原样抛出不被吞。场地登记保持纯业务：`reserve` 标 `@Monitored`，按「保存 → 回执 → 通知 → 返回」固定顺序执行，通知渠道用 `@Qualifier("emailNotice")` 固定，增强由框架负责、业务不写一行日志。短信适配把 `NoticeSender.send` 翻译成 `LegacySmsClient.pushText`，返回 false 抛 `NotificationFailedException`，第三方类与借阅主流程都不用改——这是适配器模式隔离变化的直接证据。

**体会**：装饰器与代理结构相似但意图不同，前者为无侵入加统计、后者为无侵入加增强，写文档时要把这个区别讲清。设计文档的四张图要区分静态结构与运行时调用顺序，不能把类图当时序图用。

**已知不足**：统计只保证单线程正确；场地登记没有审批与冲突检测；短信适配的手机号直接用接收者标识，是演示级占位；设计文档仍需补齐四张图与最终 docx 汇总。

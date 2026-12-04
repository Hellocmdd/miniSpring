# 注释规范（Javadoc）

本项目的注释**统一采用 Javadoc 规范**：注释是 API 契约的一部分，会被 IDE 提示、被 `javadoc` 提取，也必须能被不熟悉实现的读者直接读懂。

## 1. 语言与基本要求

- 注释正文用中文；`@param`、`@return`、`@throws` 等标签名用英文。
- 专业术语首次出现时附英文，例如"构造器注入（constructor injection）"。
- 注释解释**为什么**与**契约边界**，不复述代码字面含义。反例：`// 设置 name`。正例：`// 只接受非空名称：空名称会让后续查找与错误消息失去定位信息`。
- 注释随代码一起维护：改了签名、约束、异常就同步改注释，不留过期注释。

## 2. 必须写 Javadoc 的位置

- 所有 `public`/`protected` 类型（class、interface、enum、record、annotation）；
- 所有 `public`/`protected` 方法，包括构造器；
- 所有枚举常量（单行 Javadoc）；
- 任何会抛出**契约异常**（调用方需要处理/预期的异常）的方法；
- 记录类型（record）的每个组件，以及 record 上的校验逻辑说明。

`private` 方法与字段不需要 Javadoc，但关键决策点应有一行行内注释说明"为什么这样做"。

## 3. 格式

```java
/**
 * 唯一句摘要：说明这个类型/方法做什么，以句号结尾。
 *
 * <p>必要时的补充段落：契约边界、前置条件、与其它组件的关系、为什么不采用另一种做法。
 * 段落之间用空行分隔，并用 <p> 开头。
 *
 * <pre>{@code
 * MiniApplicationContext context = new MiniApplicationContext();
 * context.register("venueService", VenueService.class, ScopeType.SINGLETON);
 * context.start();
 * }</pre>
 *
 * @param name      参数的非空/格式/语义约束；说明"不能是什么"，而不只是"是什么"
 * @param beanType  注册实现类，必须是可实例化的具体类
 * @return 返回值的语义与可能的取值；不返回 null 时要写明
 * @throws NoSuchBeanException 名称未注册时抛出
 */
```

- 首句摘要是**一句话**，供 IDE 悬浮提示；细节放后续段落。
- 参数列表用 `<ul><li>` 或 `-` 分点，便于阅读。
- 引用其它类型用 `{@link Type}` 或 `{@link Type#method}`；引用字面量、代码片段用 `{@code ...}`。
- 断言类说明（"必然""仅当"）要能追溯到任务书条款或测试用例编号（如 T07、B04）。

## 4. 标签使用规则

| 标签 | 用法 |
|------|------|
| `@param` | 只写约束与含义，不写类型（类型已在签名里）；多个参数按签名顺序排列 |
| `@return` | 写语义与边界（何时为空、是否可变）；`void` 方法不写 |
| `@throws` | 只列**契约异常**，每个异常写触发条件；`IllegalArgumentException` 等由参数校验产生的一般也列出 |
| `@see` | 关联类型或任务书条款时使用 |
| `{@link}` / `{@code}` | 见上 |

**禁止使用**：`@author`、`@version`、`@since`、日期、修改历史、`@deprecated`（除非真的废弃并给出替代）。这些信息属于版本库，不属于源码。

## 5. 待办与未定项

格式固定为：

```java
// TODO(<模块>): <要做什么> —— <阻塞原因/需要的决策>
```

例如：

```java
// TODO(core): 阶段三在此判断 @Monitored 并返回 JDK 接口代理 —— 代理工厂尚未实现
```

- 禁止 `TODO`、`TODO(TBD)`、`FIXME` 单独出现。
- 交付前必须清零：要么完成，要么改为 `.agent` 讨论记录里的一条风险。

## 6. 注释与文档分工

- 源码注释回答"这段代码的契约是什么"；
- `README.md` 回答"怎么构建、怎么运行、已知限制"；
- 设计文档回答"为什么这样设计、模式落在哪里"；
- 三者不互相复制整段文字；改契约时至少同步前两者。

## 7. 自检清单

- [ ] 所有 `public`/`protected` 类型与成员都有 Javadoc，首句是一句摘要
- [ ] `@param` 覆盖全部参数，`@return` 覆盖非 void 方法，`@throws` 覆盖契约异常
- [ ] 没有 `@author`/`@version`/`@since`/日期
- [ ] 没有孤立的 `TODO`/`FIXME`；所有 TODO 都带 `(模块)` 与原因
- [ ] `javadoc` 生成无警告（至少无"缺少注释"类警告）
- [ ] 注释内容与代码行为一致（改了行为就必须改注释）

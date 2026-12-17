# Java 编码规范

## 1. 语言与文件

- JDK 21；源文件 UTF-8；缩进 4 空格，不用 Tab；行宽建议 ≤ 120。
- 一个文件一个顶层 public 类型；文件名与类型名一致。
- 包结构：`edu.course.minispring.*`（框架）、`edu.course.demo.venue.*`、`edu.course.demo.library.*`、测试放 `edu.course.minispring.test.*` 或与被测业务同包。

## 2. 命名

| 元素 | 规则 | 示例 |
|------|------|------|
| 类/接口/枚举/record | 大驼峰，名词 | `ConstructorResolver`、`BorrowPolicyRouter` |
| 方法 | 小驼峰，动词开头 | `resolveDependencyName`、`loanDaysFor` |
| 常量 | 全大写下划线 | `METHOD_ORDER` |
| 局部变量/参数 | 小驼峰，含义完整；不用 `a`、`tmp` | `dependencyNames` |
| 布尔 | `is`/`has`/`can`/`should` 或语义形容词 | `canBeBorrowed`、`accepted` |
| 包 | 全小写，单数 | `edu.course.minispring.scope` |

接口名不加 `I` 前缀，实现类加后缀说明角色（`DefaultBeanFactory`、`EmailNoticeSender`）。

## 3. 类型与不可变

- 纯数据用 `record`；需要校验就在紧凑构造器里校验并抛出 `IllegalArgumentException`。
- 对外暴露集合一律返回 `List.copyOf(...)` 之类的不可变快照，不返回内部字段。
- 字段尽量 `final`；能 `private` 就不给包可见。
- 不用 `Optional` 做字段类型；"找不到"用 `null` 返回并写清 Javadoc，或抛契约异常。

## 4. 集合与确定性

- 需要稳定顺序时用 `LinkedHashMap`/`List`，**不得依赖 `HashMap`/`HashSet` 的迭代顺序**。
- 反射方法/候选集合在影响行为前必须排序或去重（本项目回调按方法名排序）。
- 判空用 `Objects.requireNonNull(value, "消息")`，消息写清哪个参数为空。

## 5. 异常

- 框架自定义异常继承 `MiniSpringException`；业务异常放各自 demo 包。
- 异常消息必须包含**对象标识 + 期望 + 实际**，例如：
  `容器当前状态为 NEW，不允许执行 start()`。
- 捕获后要么处理，要么包装并保留 cause；**禁止吞异常**、禁止空的 `catch`。
- 不用异常做正常业务分支（借阅被拒返回 `BorrowOutcome`，而不是抛异常）。

## 6. 日志与输出

- `minispring-core` **不允许** `System.out`/`System.err`/`printStackTrace`；需要日志用 `java.util.logging.Logger`。
- 控制台输出只允许出现在 demo 的 `main` 与测试断言消息里。
- 日志消息不要拼接敏感信息；演示数据用假数据（如 `S-001`、`BOOK-1`）。

## 7. 模块边界

- core 不得 import `edu.course.demo.*`；demo 之间不得互相 import。
- 业务接口定义在业务模块，框架只认泛型/反射与自身注解。
- 新增跨模块共享代码前先问：它属于框架还是业务？都不属于就说明设计有问题。

## 8. 测试代码

- 测试方法名用中文或英文均可，但必须描述"场景 + 期望"，如 `register_同名重复_抛重名异常`。
- 一个测试只断言一个行为；断言消息写清实际值。
- 禁止 mock 被测对象本身；测试替身只能替代外部协作者（通知渠道、第三方客户端）。
- 测试之间不共享可变状态：每个测试自己建容器、自己注册 Bean。

## 9. 风格门禁

- `$env:JAVA_HOME='C:\Program Files\Java\jdk-21'; mvn -B clean verify` 必须通过。
- 新增 public 类型/方法必须同时提交 Javadoc（见 `comment-style.md`）。

## 10. 硬性禁止

- 通配符 import（`import java.util.*`）；
- 注释掉的死代码；
- 方法超过 40 行或嵌套超过 3 层而不拆分；
- 魔法字符串/魔法数字散落（状态名、天数、名称常量应集中定义）；
- 写死绝对路径、端口、密钥；
- 在 core 里 `new` 业务对象或用 `switch` 处理业务规则。

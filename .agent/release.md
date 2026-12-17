# 场景：打包发布（release）

## 触发

- 课程交付前
- 需要产出 `小组名_MiniSpring.zip`

## 前置条件

- `main` 分支干净，`git status` 无未提交改动；
- `mvn -B clean verify` 全绿，并保留输出；
- 两套业务演示（邮件版、短信版）均实际运行过，输出已留存；
- `README.md` 的构建/运行命令与实际一致；
- 设计文档已包含四张图、11 模式矩阵、测试结果、决策记录、分工与贡献率。

## 打包步骤

1. 清理构建产物：

   ```powershell
   $env:JAVA_HOME='C:\Program Files\Java\jdk-21'
   mvn -B clean
   ```

2. 生成源码压缩包（根目录即项目根）：

   ```powershell
   Compress-Archive -Path pom.xml,minispring-core,demo-venue,demo-library,minispring-tests,README.md,.agent,.gitignore -DestinationPath MiniSpring源代码.zip -Force
   ```

3. 检查压缩包内容：根目录下有 `pom.xml`、`README.md`、四个模块目录、`.agent/`；**不含** `target/`、`.idea/`、`*.iml`、`.tmp/`、`.acl-recovery/`。

4. 按提交要求组织总包：

   ```text
   小组名_MiniSpring.zip
   ├── MiniSpring项目设计文档.docx
   └── MiniSpring源代码.zip
   ```

5. 在临时目录解压总包，按 `README.md` 从零执行一次构建与两条演示命令，确认可复现。

## 交付前检查

- [ ] 总包根目录只有 docx 与源码 zip 两个文件
- [ ] 源码 zip 解压后 `mvn clean verify` 可跑通
- [ ] 演示输出与文档中记录的一致
- [ ] 文档末页为封面（课程、题目、小组、成员、日期）
- [ ] 分工与个人贡献率由成员确认，未被代填
- [ ] 包内无密钥、无绝对路径、无他人隐私数据

## 禁止

- 把 `target/` 或 IDE 配置打进包；
- 交付后才补测试结果；
- 用截图代替可执行命令说明；
- 未经确认就替换文档中的测试数字。

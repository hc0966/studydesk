# 参考文献与第三方说明

本文档是 StudyDesk 的参考文献、第三方依赖、许可证和原创性说明的汇总。项目报告中的引用编号与本文档一致。

---

## 1. 学术与产品参考

以下资料用于理解番茄工作法、任务管理、自我调节学习以及同类产品的设计，不包含被复制的项目源码。

[1] Cirillo, F. *The Pomodoro Technique: The Acclaimed Time-Management System That Has Transformed How We Work*. Currency, 2018.

[2] Cirillo, F. *The Pomodoro Technique*（官方网站）. https://francescocirillo.com/pages/pomodoro-technique（访问日期：2026-11-30）.

[3] Allen, D. *Getting Things Done: The Art of Stress-Free Productivity*. Penguin Books, 2001.

[4] Zimmerman, B. J. Becoming a Self-Regulated Learner: An Overview. *Theory Into Practice*, 2002, 41(2): 64–70. DOI: 10.1207/s15430421tip4102_2.

[5] Oracle. *The Java Tutorials: Creating a GUI With Swing*. https://docs.oracle.com/javase/tutorial/uiswing/（访问日期：2026-11-30）.

[6] Oracle. *The Java Tutorials: Concurrency in Swing*. https://docs.oracle.com/javase/tutorial/uiswing/concurrency/（访问日期：2026-11-30）.

[7] Oracle. *The Java Tutorials: JDBC Basics*. https://docs.oracle.com/javase/tutorial/jdbc/basics/（访问日期：2026-11-30）.

[8] Oracle. *Java SE 17 API Specification*. https://docs.oracle.com/en/java/javase/17/docs/api/（访问日期：2026-11-30）.

[9] SQLite. *SQLite Documentation*. https://www.sqlite.org/docs.html（访问日期：2026-11-30）.

[10] xerial. *sqlite-jdbc*. https://github.com/xerial/sqlite-jdbc（访问日期：2026-11-30）.

[11] JUnit Team. *JUnit 5 User Guide*. https://junit.org/junit5/docs/current/user-guide/（访问日期：2026-11-30）.

[12] Fowler, M. *Patterns of Enterprise Application Architecture*. Addison-Wesley, 2002.（分层与 DAO 思想的背景参考）

[13] Forest. *Forest: Stay focused, be present*. https://www.forestapp.cc/（访问日期：2026-11-30）.

[14] Todoist. *Todoist: Organize your life*. https://todoist.com/（访问日期：2026-11-30）.

[15] Microsoft. *Microsoft To Do*. https://todo.microsoft.com/（访问日期：2026-11-30）.

---

## 2. 第三方依赖与许可证

项目只通过 `lib/` 下的**未修改二进制 jar**使用以下依赖，没有把第三方源码复制进 `src/`。

| 组件 | 版本 / 文件 | 用途 | 许可证 | 是否修改 |
| --- | --- | --- | --- | --- |
| xerial sqlite-jdbc | 3.46.1.3 / `lib/sqlite-jdbc-3.46.1.3.jar` | JDBC 访问 SQLite 文件数据库 | Apache License 2.0 | 否 |
| JUnit Platform Console Standalone | 1.11.4 / `lib/junit-platform-console-standalone-1.11.4.jar` | 运行 JUnit 5 测试 | Eclipse Public License 2.0 | 否 |
| SQLite 引擎 | 由 sqlite-jdbc 携带 | 嵌入式关系数据库 | Public Domain | 否 |
| Java SE / OpenJDK | 21.0.3（Eclipse JustJ 构建） | 编译与运行；Swing / Nimbus / Java2D | GPLv2 + Classpath Exception | 否 |

### 2.1 文件校验值

为防止依赖被替换，记录下载文件的 SHA-256：

```text
sqlite-jdbc-3.46.1.3.jar
4A4832720A65EAF7F4D6FD7EDE52087B994DC5633C076F9E994DC0C8B4B0B4FA

junit-platform-console-standalone-1.11.4.jar
B016EF6B1C3454D6D7C2C88CE081DABF289699686AF6622D6E4E2E1B54B4A2FC
```

### 2.2 许可证原文

- Apache License 2.0：https://www.apache.org/licenses/LICENSE-2.0
- Eclipse Public License 2.0：https://www.eclipse.org/legal/epl-2.0/
- SQLite Copyright：https://www.sqlite.org/copyright.html
- OpenJDK GPLv2 + Classpath Exception：https://openjdk.org/legal/gplv2+ce.html

> 这些依赖仅作为构建/运行库使用，未修改其二进制内容。若再分发仓库，请保留本说明和相应许可证链接；`lib/` 中的 jar 不属于本项目 MIT 许可证的授权范围。

---

## 3. 原创性与代码归属

1. `src/`、`test/`、`build.ps1`、`run.ps1`、`test.ps1`、`sql/schema.sql`、`README.md` 和 `docs/` 下的文档由项目作者 **何晨** 编写和整理，使用 MIT License。
2. 项目没有复制他人的项目源码、课程答案、博客代码或 GitHub 仓库代码。
3. `lib/` 中的 jar 是公开分发的第三方二进制依赖，来源和许可证见上表；作者没有修改其内容。
4. Swing、Nimbus、Java2D、JDBC 均为 JDK 自带 API，项目通过公开 API 调用，没有复制 JDK 源码。
5. 如果后续版本引入任何外部代码片段，必须在对应源文件头部、本文档和 `README.md` 中同时标注：来源 URL、作者、许可证、修改内容。仅标注其中一处不够。
6. 项目中的示例任务、统计数字和截图均为演示数据，不对应真实个人学习记录。

### 3.1 哪些部分是作者写的

- 领域模型：`Task`、`Priority`、`TaskStatus`、`FocusSession`、`DailyStat`；
- 数据访问：`Database`、`TaskDao`、`FocusSessionDao`；
- 业务逻辑：`TaskService`、`FocusTimerService`、`StatisticsService`、`CsvExportService`；
- 界面：`MainFrame`、`TaskPanel`、`TaskDialog`、`TimerPanel`、`StatsPanel`、`BarChartPanel`、`UiUtils`；
- 构建脚本、SQL schema、JUnit 测试、文档和截图。

### 3.2 哪些部分不是作者写的

- `lib/sqlite-jdbc-3.46.1.3.jar`：xerial 项目；
- `lib/junit-platform-console-standalone-1.11.4.jar`：JUnit 团队；
- JDK 的 Swing/Nimbus/Java2D/JDBC 实现：OpenJDK 贡献者；
- SQLite 引擎：SQLite 作者。

除上述依赖外，没有其他第三方代码。

---

## 4. 引用格式说明

- 学术文献使用简化 APA 风格；
- 网址在括号中注明访问日期，因为网页内容可能变化；
- 代码中的类名、方法名使用反引号，便于在仓库中搜索；
- 报告中的 `[1]`–`[15]` 与本文档第 1 节编号一致。

---

## 5. 相关说明

- 课程材料（`명품 Java Programming` 的章节 PDF、练习和幻灯片）仅用于复习 Java 知识点，**没有**复制进本仓库，也没有把其中的示例代码作为项目源码。
- 本项目未使用网络爬虫、数据集或用户个人信息。
- 许可证全文见仓库根目录 [`LICENSE`](../LICENSE)。

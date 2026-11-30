# StudyDesk 项目报告

**项目名称**：StudyDesk——个人学习任务与番茄钟管理器  
**作者**：何晨  
**课程**：Java 程序设计（课程材料：`명품 Java Programming`）  
**项目类型**：个人期末项目  
**完成日期**：2026-11-30  
**代码仓库**：提交时填写 GitHub 地址  
**许可证**：MIT

---

## 摘要

StudyDesk 是一个使用 Java 17、Swing 和 SQLite 实现的单机桌面应用，面向需要管理课程作业、考试复习和个人学习时间的在校学生。系统把任务管理、番茄专注计时和学习统计整合在一个窗口中：用户可以创建带分类、优先级和截止日期的任务，使用 25 分钟专注 / 5 分钟休息的番茄钟，并在专注结束后自动记录时长；统计页以最近 7 天的柱状图展示完成任务数和专注分钟数。

项目采用 `model`、`db`、`service`、`ui`、`util` 五层结构，使用 JDBC 访问文件型 SQLite 数据库，使用独立守护线程实现倒计时，并通过 `SwingUtilities.invokeLater` 保证 UI 更新发生在事件分发线程（EDT）。统计图表没有引入第三方图表库，而是使用 Java2D 的 `paintComponent` 手绘。项目包含 26 个 JUnit 5 单元测试，覆盖日期工具、任务模型、任务服务、统计服务、CSV 导出和计时器状态机。

本项目定位为**中低难度的个人项目**：功能边界清晰，不包含登录、网络同步、多人协作或 AI 推荐；工程完整度、代码分层、测试和文档是主要投入方向。运行结果表明，系统能够完成预设的任务管理、专注计时、统计展示和 CSV 导出流程，测试全部通过，达到了课程期末项目对完整性、可运行性和可解释性的要求。

**关键词**：Java；Swing；SQLite；JDBC；番茄工作法；任务管理；桌面应用；单元测试

---

## 1. 项目主题与选题理由

### 1.1 选题背景

大学生的学习任务通常具有以下特点：

- **多课程并行**：不同课程有不同的作业、实验、阅读和考试时间；
- **截止日期分散**：任务信息来源可能是 LMS、聊天群、邮件、课堂口头通知；
- **时间碎片化**：很难连续投入大块时间，容易被手机和消息打断；
- **缺少回顾**：一天结束后，很难说清楚「完成了什么」和「专注了多久」。

如果只用一个普通的待办列表，学生知道「有哪些事」，但不知道「先做什么」和「实际花了多久」。如果只用番茄钟，虽然能帮助进入专注状态，但计时结束后没有任务上下文，也无法回顾某一天完成了哪些学习任务。

因此，本项目希望把两件事放在同一个工具里：

1. **任务上下文**：要做什么、什么时候截止、优先级如何；
2. **专注记录**：实际投入了多少分钟、最近几天的节奏如何。

### 1.2 为什么选择这个题目

选择 StudyDesk 主要有四点理由：

1. **真实需求**：作为学生，我自己就需要一个不依赖网络、打开即用的学习任务工具。相比做一个「为了演示技术而演示」的题目，这个题目有明确的使用场景。
2. **与课程知识点对应**：课程涵盖了 Swing、事件处理、图形绘制、多线程、I/O、集合、JDBC 等内容。StudyDesk 可以自然地用到这些知识，而不是生硬拼接。
3. **范围可控**：单机、单用户、离线，功能边界清晰；可以在有限时间内做出完整、可运行、可测试的版本。
4. **有继续扩展的空间**：如果后续想提高难度，可以增加重复任务、系统通知、数据导入、云同步或更复杂的统计，而不是推倒重来。

### 1.3 与课程知识点的对应

| 课程知识点 | 在项目中的体现 |
| --- | --- |
| Java 基础、类与对象 | `Task`、`FocusSession`、`DailyStat` 等领域模型 |
| 继承与接口 | `JFrame`、`JPanel` 继承；`FocusTimerService.Listener` 回调接口 |
| 集合与泛型 | `List<Task>`、`List<DailyStat>`、`JComboBox<TaskItem>` |
| 异常处理 | `DataAccessException` 包装 SQL 异常；启动失败提示；输入校验 |
| Swing 与事件处理 | 三个标签页、表格、菜单、对话框、按钮事件、表格双击 |
| Java2D | `BarChartPanel.paintComponent` 绘制柱状图 |
| 多线程 | `FocusTimerService` 的守护线程倒计时与 EDT 更新 |
| I/O 与文件 | CSV 导出、SQLite 文件、目录创建 |
| JDBC | `Database`、`TaskDao`、`FocusSessionDao`、`PreparedStatement` |
| 测试 | JUnit 5 单元测试与临时数据库 |

### 1.4 难度定位

按照课程给出的高 / 中 / 低三档，本项目应定位为**中低难度**，原因如下：

- 没有网络通信、分布式、复杂算法或多人协作；
- 业务规则不复杂，主要是 CRUD、计时和按日聚合；
- UI 是传统 Swing 桌面界面，不是复杂的自绘交互系统。

但项目在以下方面刻意提高了完成度：

- 不是「一个类写完」的课程练习，而是有明确分层的可维护工程；
- 计时器不是简单的 `Thread.sleep` + 直接改标签，而是有状态机、暂停/继续、线程代际控制和 EDT 切换；
- 数据库不是内存集合，而是带外键、索引、参数化 SQL 的 SQLite 持久化；
- 有 26 个自动化测试，而不是只靠截图证明「能跑」；
- 有完整的需求、设计、测试、结果和讨论文档。

因此，本项目的策略是：**功能保持简单，工程质量与文档深度做到超过题目难度本身**。这也符合课程说明中「低难度项目如果在难度、完成度和报告写作方面明显优于高难度项目，仍可获得高分」的评价导向。

### 1.5 项目范围

**包含**：

- 单机任务 CRUD；
- 搜索、状态筛选、优先级筛选；
- 截止日期与逾期提示；
- 番茄钟开始、暂停、继续、重置；
- 专注记录持久化；
- 最近 7 天统计与 Java2D 柱状图；
- CSV 导出；
- JUnit 5 测试；
- Eclipse 工程与 PowerShell 脚本；
- 中文 README、项目报告、测试文档、演示脚本和 GitHub 指南。

**不包含**：

- 用户注册、登录、权限；
- 云同步、多设备、多人协作；
- 系统托盘、桌面推送通知；
- 重复任务、子任务、标签、日历视图；
- AI 推荐或智能排程；
- 移动端 / Web 端；
- 安装包制作（如 `jpackage`）。

明确「不做什么」和「做什么」同样重要。对于个人期末项目，控制范围是保证质量和按时完成的前提。

---

## 2. 相关研究与同类产品

### 2.1 番茄工作法

番茄工作法（Pomodoro Technique）由 Francesco Cirillo 在 20 世纪 80 年代提出，其核心是把工作拆成固定长度的专注区间（通常 25 分钟），每个区间后安排短暂休息，并在较长的循环后安排更长休息。它强调：

- 一次只做一件事；
- 用外部计时器把「开始」变成一个明确动作；
- 记录完成的番茄数，形成可回顾的反馈；
- 在被打断时记录中断，而不是假装没有发生。

StudyDesk 的专注页直接采用了「25 分钟专注 + 5 分钟休息」的默认配置，并允许用户调整时长。与完整番茄工作法相比，本项目没有实现「中断记录」「任务预估番茄数」「长休息循环」等进阶规则，但保留了最核心的「专注区间 + 记录 + 回顾」闭环。

**对设计的启示**：

- 计时器必须足够简单，不能让学生为了开始学习而先配置十分钟；
- 计时结束后要自动留下记录，否则用户不会主动记录；
- 统计要能回答「最近几天有没有坚持」，而不只是显示一个总数。

### 2.2 任务管理与自我调节学习

David Allen 的 Getting Things Done（GTD）方法强调把脑中的待办「外化」到可信系统中，并通过收集、理清、组织、回顾、执行五个步骤降低认知负担。对本项目而言，完全实现 GTD 过重，但其中两个思想很有价值：

1. **任务要有明确的下一步行动**：所以任务字段中包含标题和描述，标题应尽量是可执行的动作；
2. **系统需要定期回顾**：所以统计页提供最近 7 天的完成情况和专注时长，而不仅是永久列表。

教育心理学中的自我调节学习（self-regulated learning）研究也强调：学习者在学习前设定目标、在学习中监控过程、在学习后反思结果。Zimmerman 将自我调节学习概括为「自我观察、自我判断、自我反应」的循环。StudyDesk 不是一个教学系统，但它提供了一个轻量的「目标—执行—记录—回顾」工具：

- 目标：任务和截止日期；
- 执行：番茄钟；
- 记录：完成时间与专注分钟；
- 回顾：7 天柱状图和连续天数。

这部分不是为了声称本项目具有教育测量功效，而是说明界面中的字段和统计为什么这样设计。

### 2.3 同类产品观察

| 产品 | 主要定位 | 优点 | 与 StudyDesk 的差异 |
| --- | --- | --- | --- |
| Forest | 用种树游戏化专注 | 专注反馈强、移动端体验好 | 以专注为主，任务管理较弱；需要移动设备 |
| Todoist | 跨平台任务管理 | 任务、项目、标签、提醒成熟 | 功能多、学习成本高；专注计时不是核心 |
| Microsoft To Do | 个人待办与每日清单 | 与微软生态集成、轻量 | 缺少内置番茄钟和专注统计 |
| Focus To-Do | 番茄钟 + 待办 | 功能接近 | 商业产品、跨平台；本项目是其简化教学版 |

这些产品说明「任务 + 专注」是一个被验证的需求组合。StudyDesk 不试图在功能数量上竞争，而是做一个**本地、离线、可解释、代码量可控**的教学实现：数据在自己电脑上，逻辑能在一份报告里讲清楚，代码能被逐行阅读。

### 2.4 技术选型相关

**为什么用 Swing，而不是 JavaFX？**

- 课程重点是 Swing / AWT，使用 Swing 与课程内容一致；
- Swing 随 JDK 提供，不需要额外引入 JavaFX SDK；
- 对于三个标签页、表格、表单和简单 Java2D 图表，Swing 足够；
- 缺点是视觉风格偏传统，但通过 Nimbus、统一字体、卡片边框和留白可以改善。

**为什么用 SQLite，而不是 MySQL？**

- 单机个人项目不需要数据库服务；
- SQLite 零安装，数据库就是一个文件，便于备份和提交演示；
- JDBC 的使用方式与 MySQL 类似，仍然可以练习 `Connection`、`PreparedStatement`、`ResultSet`、外键和索引；
- 缺点是并发写入能力有限，但单用户桌面应用不存在这个问题。

**为什么不用图表库？**

- 统计图只有两个简单的柱状图，引入 JFreeChart 会增加 jar 体积和 API 学习成本；
- 课程包含 Java2D / `paintComponent`，手绘图表正好是对知识点的应用；
- 手绘代码约 150 行，可读、可测试、可解释。

**为什么不用 Maven / Gradle？**

- 课程环境以 Eclipse 和 `javac` 为主，纯 Java 工程更容易在机房或没有网络的环境复现；
- 依赖只有两个 jar，放在 `lib/` 即可；
- 代价是需要手动管理依赖版本，这在报告中作为限制说明。

---

## 3. 需求分析

### 3.1 用户画像与使用场景

**目标用户**：一名同时修 4–6 门课程的大学生，使用 Windows 笔记本电脑，习惯在电脑上写作业和复习。

**典型场景**：

1. **周一早上**：打开 StudyDesk，创建本周任务，给「周五交的 Swing 作业」设置高优先级和周五截止日期。
2. **周三晚上**：打开专注页，选择「完成 Swing 作业」，开始 25 分钟专注；中途暂停去接水，回来后继续。
3. **专注结束**：程序自动记录 25 分钟，今日专注从 0 变为 25。
4. **周日晚上**：打开统计页，看到本周完成任务数和每天专注分钟，判断是否需要调整下周计划。
5. **期末复习**：把任务导出为 CSV，在 Excel 中按课程分类整理。

### 3.2 功能需求

| 编号 | 需求 | 验收标准 |
| --- | --- | --- |
| FR-01 | 新建任务 | 标题必填；可填描述、分类、优先级、截止日期；保存后出现在列表 |
| FR-02 | 编辑任务 | 双击或点击「编辑」可修改字段；保存后列表和统计同步更新 |
| FR-03 | 删除任务 | 删除前确认；删除后任务消失，关联专注记录的 `task_id` 置空 |
| FR-04 | 标记完成 / 重开 | 完成后记录 `completed_at`；重开后清空完成时间 |
| FR-05 | 搜索 | 输入关键词后，按标题、描述、分类不区分大小写过滤 |
| FR-06 | 筛选 | 状态（全部/待完成/已完成）与优先级（全部/低/中/高）可组合 |
| FR-07 | 排序 | 待完成在前；截止日期近的在前；同日期高优先级在前 |
| FR-08 | 逾期提示 | 待完成且截止日期早于今天时，整行文字显示为红色 |
| FR-09 | 番茄钟 | 可设置 1–90 分钟专注、1–30 分钟休息；支持开始/暂停/继续/重置 |
| FR-10 | 关联任务 | 可选择未完成任务；专注结束后记录到该任务 |
| FR-11 | 自动记录 | 专注自然结束时写入 `focus_sessions`，不重复写入 |
| FR-12 | 自动休息 | 勾选后，专注结束自动开始休息倒计时 |
| FR-13 | 今日统计 | 显示今日完成任务数、今日专注分钟数 |
| FR-14 | 7 天统计 | 显示最近 7 天柱状图和每日明细 |
| FR-15 | 连续天数 | 从今天向前计算连续有活动的天数 |
| FR-16 | CSV 导出 | 导出全部任务，UTF-8 BOM，字段按 RFC 4180 转义 |
| FR-17 | 示例数据 | `--demo` 在空库中插入 7 个任务和 7 天专注记录 |

### 3.3 非功能需求

| 编号 | 需求 | 说明 |
| --- | --- | --- |
| NFR-01 | 可运行性 | JDK 17+，双击/脚本/Eclipse 均可启动 |
| NFR-02 | 数据持久化 | 关闭程序后任务和专注记录不丢失 |
| NFR-03 | 响应性 | 计时器每秒更新，UI 不因数据库操作长时间卡死 |
| NFR-04 | 可维护性 | 分层清晰，类职责单一，关键方法有 Javadoc |
| NFR-05 | 可测试性 | 业务逻辑不依赖真实 UI；测试使用临时数据库 |
| NFR-06 | 可移植性 | 不依赖 Windows 专有 API；路径使用 `Path` / `Files` |
| NFR-07 | 安全性 | SQL 参数化；不执行外部输入；不联网 |
| NFR-08 | 可理解性 | 中文界面、中文文档、命名见名知意 |

### 3.4 用例

```mermaid
flowchart LR
    U((学生))
    U --> UC1[创建 / 编辑任务]
    U --> UC2[搜索与筛选]
    U --> UC3[标记完成]
    U --> UC4[开始番茄专注]
    U --> UC5[查看 7 天统计]
    U --> UC6[导出 CSV]
    UC4 --> UC7[自动记录专注时长]
    UC7 --> UC5
```

---

## 4. 程序设计

### 4.1 总体架构

项目采用经典的分层结构：

```mermaid
flowchart TB
    subgraph UI["ui 包：Swing 界面"]
        MF[MainFrame]
        TP[TaskPanel]
        TD[TaskDialog]
        TIP[TimerPanel]
        SP[StatsPanel]
        BC[BarChartPanel]
    end

    subgraph SERVICE["service 包：业务规则"]
        TS[TaskService]
        FTS[FocusTimerService]
        SS[StatisticsService]
        CSV[CsvExportService]
    end

    subgraph DB["db 包：JDBC / DAO"]
        D[Database]
        TDAO[TaskDao]
        SDAO[FocusSessionDao]
    end

    subgraph MODEL["model 包：领域模型"]
        T[Task]
        FS[FocusSession]
        DS[DailyStat]
    end

    UI --> SERVICE
    SERVICE --> DB
    SERVICE --> MODEL
    DB --> MODEL
    DB --> SQLITE[(SQLite 文件)]
```

**依赖方向**：UI → Service → DAO → JDBC/SQLite；Model 被各层使用，但不依赖 UI 或 JDBC。这样做的原因是：

- 业务规则可以脱离窗口测试；
- SQL 变化不影响界面；
- 界面重构不影响统计逻辑；
- 模型对象可以在测试中直接构造。

### 4.2 模块职责

| 包 | 类 | 职责 |
| --- | --- | --- |
| `model` | `Task` | 任务实体；完成/重开、逾期判断、相等性 |
| | `Priority` | 低/中/高优先级及权重 |
| | `TaskStatus` | 待完成/已完成 |
| | `FocusSession` | 一次专注或休息记录 |
| | `DailyStat` | 某天的完成任务数和专注分钟数 |
| `db` | `Database` | JDBC URL、连接、建表、外键开关 |
| | `TaskDao` | 任务表 SQL |
| | `FocusSessionDao` | 专注记录表 SQL |
| | `DataAccessException` | 数据访问异常包装 |
| `service` | `TaskService` | 任务校验、规范化、筛选、统计 |
| | `FocusTimerService` | 计时状态机与线程 |
| | `StatisticsService` | 按日聚合、连续天数、记录专注 |
| | `CsvExportService` | CSV 生成与转义 |
| `ui` | `MainFrame` | 主窗口、菜单、标签页、状态栏 |
| | `TaskPanel` | 任务表格、筛选、工具栏 |
| | `TaskDialog` | 新建/编辑表单 |
| | `TimerPanel` | 番茄钟界面与交互 |
| | `StatsPanel` | 统计卡片、图表、明细表 |
| | `BarChartPanel` | Java2D 柱状图 |
| | `UiUtils` | 字体、颜色、边框、对话框、表格样式 |
| `util` | `DateUtils` | 日期/时间格式化与解析 |

### 4.3 类设计

```mermaid
classDiagram
    class Task {
        -int id
        -String title
        -String description
        -String category
        -Priority priority
        -LocalDate dueDate
        -TaskStatus status
        -LocalDateTime createdAt
        -LocalDateTime completedAt
        +isDone() boolean
        +isOverdue() boolean
        +markDone() void
        +reopen() void
    }

    class TaskDao {
        +findAll() List~Task~
        +findById(int) Task
        +insert(Task) Task
        +update(Task) void
        +delete(int) void
        +markDone(int, LocalDateTime) void
        +countCompletedOn(LocalDate) int
    }

    class FocusSessionDao {
        +insert(FocusSession) FocusSession
        +minutesOn(LocalDate) int
        +findRecent(int) List~FocusSession~
    }

    class TaskService {
        +add(Task) Task
        +update(Task) void
        +delete(int) void
        +toggleDone(int) void
        +filter(List~Task~, String, TaskStatus, Priority) List~Task~
        +categories() List~String~
    }

    class FocusTimerService {
        +start(Mode, int) void
        +pause() void
        +resume() void
        +reset() void
        +getProgress() double
    }

    class StatisticsService {
        +recentDays(int) List~DailyStat~
        +todayCompleted() int
        +todayFocusMinutes() int
        +currentStreak() int
        +recordFocusSession(Integer, int) FocusSession
    }

    class TaskPanel
    class TimerPanel
    class StatsPanel

    TaskPanel --> TaskService
    TaskPanel --> CsvExportService
    TimerPanel --> FocusTimerService
    TimerPanel --> StatisticsService
    StatsPanel --> StatisticsService
    TaskService --> TaskDao
    StatisticsService --> TaskDao
    StatisticsService --> FocusSessionDao
    TaskDao --> Task
    FocusSessionDao --> FocusSession
    FocusTimerService ..> TimerPanel : Listener 回调
```

### 4.4 数据库设计

```mermaid
erDiagram
    TASKS ||--o{ FOCUS_SESSIONS : "task_id"
    TASKS {
        INTEGER id PK
        TEXT title
        TEXT description
        TEXT category
        TEXT priority
        TEXT due_date
        TEXT status
        TEXT created_at
        TEXT completed_at
    }
    FOCUS_SESSIONS {
        INTEGER id PK
        INTEGER task_id FK
        TEXT started_at
        TEXT ended_at
        INTEGER minutes
        TEXT mode
    }
```

设计要点：

1. **日期用 TEXT 存储**：SQLite 没有独立的日期类型；项目统一使用 `yyyy-MM-dd` 和 `yyyy-MM-dd HH:mm:ss`，便于排序和按 `substr(..., 1, 10)` 聚合。
2. **优先级和状态用 CHECK 约束**：数据库层也保证只接受合法枚举名，避免脏数据。
3. **外键 `ON DELETE SET NULL`**：删除任务时保留历史专注记录，这是统计连续性和数据完整性的折中。
4. **索引**：`tasks(status)`、`tasks(due_date)`、`focus_sessions(started_at)` 支持列表排序和按日查询。
5. **每个 DAO 方法短连接**：单用户桌面应用，连接开销可接受；避免跨线程共享 `Connection`。

### 4.5 番茄钟状态机

```mermaid
stateDiagram-v2
    [*] --> IDLE
    IDLE --> RUNNING: start(mode, minutes)
    RUNNING --> PAUSED: pause()
    PAUSED --> RUNNING: resume()
    RUNNING --> IDLE: 倒计时归零
    RUNNING --> IDLE: reset()
    PAUSED --> IDLE: reset()
    IDLE --> RUNNING: 再次 start()
```

`FocusTimerService` 使用一个 `generation` 整数解决「旧线程还在睡，新计时器已经启动」的问题：

- 每次 `start()` 增加 `generation`；
- 工作线程在每次循环检查自己的 `currentGeneration` 是否仍等于成员变量；
- 旧线程醒来后发现代际不一致，直接退出，不会把新计时器的剩余秒数改掉；
- `reset()` / `stop()` 也会增加代际并中断旧线程。

### 4.6 关键流程：一次专注从开始到记录

```mermaid
sequenceDiagram
    autonumber
    actor U as 用户
    participant TP as TimerPanel
    participant FTS as FocusTimerService
    participant SS as StatisticsService
    participant DB as SQLite

    U->>TP: 点击「开始专注」
    TP->>FTS: start(FOCUS, 25)
    FTS-->>TP: onTick(1500)
    loop 每秒
        FTS-->>TP: onTick(remaining)
        TP->>TP: SwingUtilities.invokeLater 更新标签/进度条
    end
    FTS-->>TP: onFinished(FOCUS, 25)
    TP->>SS: recordFocusSession(taskId, 25)
    SS->>DB: INSERT INTO focus_sessions(...)
    TP->>TP: refreshSummary()
    TP->>TP: 若勾选自动休息，则 start(BREAK, 5)
```

### 4.7 界面设计

主窗口采用三个标签页，对应三个核心任务：

```text
┌──────────────────────────────────────────────────────────────┐
│ 文件   帮助                                                   │
├──────────────────────────────────────────────────────────────┤
│ [任务] [专注] [统计]                                          │
├──────────────────────────────────────────────────────────────┤
│ 学习任务                                                      │
│ 管理课程任务、截止日期与完成状态；双击一行可以编辑。          │
│ 搜索 [________] 状态 [全部] 优先级 [全部] [刷新]              │
│ [新建] [编辑] [删除] [标记完成] [导出 CSV]                    │
│ ┌──────────────────────────────────────────────────────────┐ │
│ │ ID  标题        分类    优先级  截止日期      状态       │ │
│ │ ...                                                      │ │
│ └──────────────────────────────────────────────────────────┘ │
│ 共 7 个任务，当前显示 7 个                                     │
├──────────────────────────────────────────────────────────────┤
│ 共 7 个任务，已完成 3 个 · 数据文件 ./data/studydesk.db       │
└──────────────────────────────────────────────────────────────┘
```

设计取向：

- **信息密度适中**：表格列只保留最常用的字段，描述放在悬浮提示和编辑对话框中；
- **状态可见**：逾期红色、完成灰色，减少文字解释；
- **操作就近**：搜索、筛选、工具栏放在表格上方；
- **反馈明确**：底部状态栏显示任务总数、完成数和数据文件路径；
- **低学习成本**：不隐藏关键操作，不使用多层菜单。

### 4.8 异常与边界设计

| 场景 | 处理 |
| --- | --- |
| 标题为空 | `TaskService.add` 抛出 `IllegalArgumentException`，对话框提示 |
| 日期格式错误 | `TaskDialog` 捕获 `DateTimeParseException`，提示 `yyyy-MM-dd` |
| 数据库驱动缺失 | `App` 捕获启动异常，提示检查 `lib/sqlite-jdbc` |
| SQL 失败 | DAO 包装为 `DataAccessException`，UI 显示错误对话框 |
| 删除任务 | 二次确认；关联专注记录置空 |
| 重复点击开始 | `start()` 先停止旧计时器，再启动新代际 |
| 计时结束重复记录 | 只有自然归零的当前代际触发 `onFinished`；`reset()` 不触发 |
| 空数据库统计 | `completionRate()` 返回 0，图表显示「暂无数据」 |
| CSV 字段含逗号/引号/换行 | `CsvExportService.escape` 按 RFC 4180 加引号并双写引号 |

---

## 5. 实现

### 5.1 开发与运行环境

| 项目 | 版本 / 说明 |
| --- | --- |
| 操作系统 | Windows 11 |
| JDK | Eclipse 内置 OpenJDK 21.0.3（编译目标 Java 17） |
| IDE | Eclipse 2024-06 |
| 构建 | `javac` / `java`，PowerShell 脚本 |
| 数据库 | SQLite 3，`sqlite-jdbc-3.46.1.3.jar` |
| 测试 | JUnit Platform Console Standalone 1.11.4 |
| 版本控制 | Git + GitHub |

选择「Java 17 语言级别 + JDK 21 运行」的原因是：课程机房和常见 IDE 对 Java 17 支持稳定，同时本机 Eclipse 自带 JDK 21；代码不使用 Java 21 专属语法，因此 JDK 17 用户也能编译。

### 5.2 工程结构

```text
src/com/studydesk/
├── App.java
├── DemoData.java
├── model/      Task, Priority, TaskStatus, FocusSession, DailyStat
├── db/         Database, TaskDao, FocusSessionDao, DataAccessException
├── service/    TaskService, FocusTimerService, StatisticsService, CsvExportService
├── ui/         MainFrame, TaskPanel, TaskDialog, TimerPanel, StatsPanel, BarChartPanel, UiUtils
└── util/       DateUtils
test/com/studydesk/
├── model/TaskTest.java
├── service/TaskServiceTest.java
├── service/StatisticsServiceTest.java
├── service/CsvExportServiceTest.java
├── service/FocusTimerServiceTest.java
└── util/DateUtilsTest.java
```

### 5.3 数据库初始化

`Database.initialize()` 使用文本块定义表结构，并在启动时执行 `CREATE TABLE IF NOT EXISTS`。这样用户不需要手动运行 SQL 脚本：

```java
String tasksTable = """
        CREATE TABLE IF NOT EXISTS tasks (
            id            INTEGER PRIMARY KEY AUTOINCREMENT,
            title         TEXT    NOT NULL,
            description   TEXT    NOT NULL DEFAULT '',
            category      TEXT    NOT NULL DEFAULT '未分类',
            priority      TEXT    NOT NULL DEFAULT 'MEDIUM'
                                  CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
            due_date      TEXT,
            status        TEXT    NOT NULL DEFAULT 'TODO'
                                  CHECK (status IN ('TODO', 'DONE')),
            created_at    TEXT    NOT NULL,
            completed_at  TEXT
        )
        """;
```

每次获取连接时开启外键：

```java
public Connection getConnection() throws SQLException {
    Connection connection = DriverManager.getConnection(jdbcUrl);
    try (Statement statement = connection.createStatement()) {
        statement.execute("PRAGMA foreign_keys = ON");
    }
    return connection;
}
```

**为什么每个方法都开新连接？** 单用户桌面应用不需要连接池；短连接避免 Swing 事件线程与计时器线程共享同一个 `Connection`，降低线程安全风险。代价是每次操作有少量打开文件的成本，但在本项目的使用频率下可以忽略。

### 5.4 任务查询与排序

任务列表的排序规则放在 SQL 中，而不是在 Java 里反复比较：

```java
String sql = "SELECT " + COLUMNS + " FROM tasks "
        + "ORDER BY CASE status WHEN 'TODO' THEN 0 ELSE 1 END, "
        + "CASE WHEN due_date IS NULL THEN 1 ELSE 0 END, "
        + "due_date ASC, "
        + "CASE priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 ELSE 2 END, "
        + "id DESC";
```

排序优先级为：

1. 待完成在前，已完成在后；
2. 有截止日期的在前，无截止日期的在后；
3. 截止日期近的在前；
4. 同日期高优先级在前；
5. 最后按 ID 倒序，保证新任务更显眼。

所有 SQL 都使用 `PreparedStatement`，例如 `findById`：

```java
String sql = "SELECT " + COLUMNS + " FROM tasks WHERE id = ?";
try (Connection connection = database.getConnection();
     PreparedStatement statement = connection.prepareStatement(sql)) {
    statement.setInt(1, id);
    try (ResultSet resultSet = statement.executeQuery()) {
        return resultSet.next() ? map(resultSet) : null;
    }
}
```

### 5.5 计时器线程与代际控制

计时器的关键不是「每秒减一」，而是「暂停/继续/重置/重新开始时不出现旧线程覆盖新状态」。实现使用守护线程和 `generation`：

```java
public void start(Mode mode, int minutes) {
    if (minutes <= 0) {
        throw new IllegalArgumentException("计时分钟数必须大于 0");
    }
    synchronized (lock) {
        stopInternal();
        this.mode = mode;
        this.plannedMinutes = minutes;
        this.remainingSeconds = minutes * 60;
        final int currentGeneration = ++generation;
        this.state = State.RUNNING;
        this.worker = new Thread(
                () -> runLoop(currentGeneration), "studydesk-pomodoro-timer");
        this.worker.setDaemon(true);
        this.worker.start();
    }
    listener.onStateChanged(State.RUNNING);
    listener.onTick(remainingSeconds);
}
```

工作循环在每次醒来时检查代际：

```java
private void runLoop(int currentGeneration) {
    while (generation == currentGeneration && remainingSeconds > 0) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return;
        }
        if (generation != currentGeneration) {
            return;
        }
        if (state == State.RUNNING) {
            remainingSeconds--;
            listener.onTick(remainingSeconds);
        }
    }

    if (generation == currentGeneration && remainingSeconds <= 0) {
        state = State.IDLE;
        listener.onStateChanged(State.IDLE);
        listener.onFinished(mode, plannedMinutes);
    }
}
```

**为什么 `pause()` 不中断线程？** 暂停只是把 `state` 设为 `PAUSED`，工作线程继续每秒醒来，但不再递减。这样恢复时不需要重新创建线程，逻辑更简单。`reset()` 和 `start()` 才会中断旧线程并增加代际。

### 5.6 EDT 更新

Swing 组件只能在事件分发线程（EDT）上安全更新。计时器回调发生在工作线程，因此 `TimerPanel` 统一使用 `SwingUtilities.invokeLater`：

```java
this.timer = new FocusTimerService(new FocusTimerService.Listener() {
    @Override
    public void onTick(int remainingSeconds) {
        SwingUtilities.invokeLater(() -> {
            clockLabel.setText(DateUtils.formatClock(remainingSeconds));
            progressBar.setValue((int) Math.round(timer.getProgress() * 100));
        });
    }
    // ...
});
```

这里有一个值得记录的细节：`timer` 字段在构造器内部被匿名类引用。Java 允许这样做，因为引用的是 `this.timer`，而不是一个未初始化的局部变量；但代码可读性上，后续可以改为在构造器完成后再注册监听器，以避免读者误解。

### 5.7 统计聚合

`StatisticsService.recentDays(int)` 不依赖 SQL 的日期函数，而是在 Java 中生成日期序列，再分别查询每天的数据：

```java
public List<DailyStat> recentDays(int days) {
    int safeDays = Math.max(1, days);
    LocalDate today = LocalDate.now();
    List<DailyStat> stats = new ArrayList<>();
    for (int offset = safeDays - 1; offset >= 0; offset--) {
        LocalDate date = today.minusDays(offset);
        stats.add(new DailyStat(
                date,
                taskDao.countCompletedOn(date),
                sessionDao.minutesOn(date)
        ));
    }
    return stats;
}
```

`countCompletedOn` 使用 `substr(completed_at, 1, 10)` 取日期部分：

```sql
SELECT COUNT(*) FROM tasks
WHERE status = 'DONE' AND substr(completed_at, 1, 10) = ?
```

这种写法的优点是简单、可读；缺点是如果数据量很大，函数会导致索引失效。对于个人任务量（几百到几千条）可以接受。若未来数据量增长，可以增加 `completed_date` 生成列或单独字段。

连续天数从今天向前扫描，遇到无活动的日期就停止：

```java
public int currentStreak() {
    List<DailyStat> stats = recentDays(60);
    int streak = 0;
    for (int i = stats.size() - 1; i >= 0; i--) {
        DailyStat stat = stats.get(i);
        boolean active = stat.getCompletedTasks() > 0 || stat.getFocusMinutes() > 0;
        if (!active) {
            break;
        }
        streak++;
    }
    return streak;
}
```

限制是「最多回看 60 天」；对于连续超过 60 天的用户，显示会被截断。这是有意的性能/实现复杂度折中，在文档中明确说明。

### 5.8 Java2D 柱状图

`BarChartPanel` 继承 `JPanel`，重写 `paintComponent`：

```java
@Override
protected void paintComponent(Graphics graphics) {
    super.paintComponent(graphics);
    Graphics2D g2 = (Graphics2D) graphics.create();
    try {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        paintChart(g2);
    } finally {
        g2.dispose();
    }
}
```

绘制流程：

1. 计算绘图区（减去标题、坐标轴标签的边距）；
2. 找最大值并向上取整到「好看」的刻度（5、10、20 的倍数）；
3. 画 4 条水平网格线和 Y 轴刻度；
4. 按 7 天均分宽度，画圆角柱；
5. 在柱顶写数值，在底部写 `MM-dd`。

没有使用 `JFreeChart` 等库，因此图表风格与整体 UI 一致，也不会增加额外依赖。

### 5.9 CSV 导出

CSV 的难点不是写文件，而是转义。字段中可能包含逗号、双引号或换行；如果直接拼接，Excel 会把一列拆成多列。实现按 RFC 4180 处理：

```java
String escape(String value) {
    if (value == null || value.isEmpty()) {
        return "";
    }
    boolean needsQuotes = value.indexOf(',') >= 0
            || value.indexOf('"') >= 0
            || value.indexOf('\n') >= 0
            || value.indexOf('\r') >= 0;
    if (!needsQuotes) {
        return value;
    }
    return '"' + value.replace("\"", "\"\"") + '"';
}
```

文件开头写入 UTF-8 BOM（`\uFEFF`），这样 Windows Excel 打开中文 CSV 不会乱码。行尾使用 CRLF，符合 RFC 4180 的常见约定。

### 5.10 构建与运行

`build.ps1` 的逻辑：

1. 优先使用 `JAVA_HOME`，否则查找 PATH 中的 `javac`；
2. 编译 `src` 下所有 `.java` 到 `bin`；
3. 编译 `test` 下所有 `.java` 到 `test-bin`；
4. 类路径包含 `lib/*.jar`；
5. 使用 `--release 17 -encoding UTF-8` 保证兼容性和中文源码正确读取。

`run.ps1` 在构建后运行 `com.studydesk.App`；`-Demo` 追加 `--demo`。`test.ps1` 在构建后启动 JUnit Console Standalone，扫描 `test-bin`。另外提供 `build.cmd`、`run.cmd`、`test.cmd` 包装脚本，在 Windows 默认执行策略阻止 `.ps1` 时仍可直接运行。

### 5.11 代码规范与注释

- 类名用大驼峰，方法/变量用小驼峰，常量全大写；
- 包名按层划分，不使用默认包；
- 关键类和方法有 Javadoc，解释「为什么」而不只是「做什么」；
- 复杂 SQL、线程代际、CSV 转义、EDT 更新处有行内注释；
- 用户可见文本使用中文，异常信息也使用中文，便于课程演示；
- 不使用 `System.out.println` 作为主要错误处理；DAO 异常向上包装，UI 统一提示。

### 5.12 第三方代码与原创性说明

本项目的 Java 源码、测试、脚本和文档为作者编写。使用的第三方内容仅为**未修改的二进制依赖**：

| 依赖 | 用途 | 许可证 | 是否修改 |
| --- | --- | --- | --- |
| `sqlite-jdbc-3.46.1.3.jar` | SQLite JDBC 驱动 | Apache License 2.0 | 否 |
| `junit-platform-console-standalone-1.11.4.jar` | 运行 JUnit 5 测试 | Eclipse Public License 2.0 | 否 |
| SQLite 引擎（由驱动携带） | 文件数据库 | Public Domain | 否 |
| JDK 自带 Swing / Nimbus | UI | 随 JDK 分发 | 否 |

没有复制他人的项目源码、课程答案或网络代码。若后续引入任何外部代码片段，应在本节、`docs/REFERENCES.md` 和对应源文件注释中标注来源、许可证和修改内容。

---

## 6. 程序运行与结果

### 6.1 启动方式

在项目根目录执行：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
.\run.ps1 -Demo
```

首次启动会自动创建：

- `data/studydesk.db`：SQLite 数据库；
- `exports/`：CSV 导出目录（导出时创建）。

`--demo` 只在任务表为空时插入示例数据，因此不会覆盖真实数据。示例数据包含 7 个任务和最近 7 天的 7 条专注记录。

### 6.2 任务管理结果

![任务管理界面](../screenshots/01-tasks.png)

截图中的结果：

- 共 7 个任务，已完成 3 个；
- 待完成 4 个，按截止日期和优先级排序；
- 「跑步 3 公里」截止日期为今天，显示为待完成；
- 「整理 JDBC 与 SQLite 笔记」截止日期为昨天，但状态为「已完成」，因此按已完成样式显示为灰色，而不是逾期红色；
- 其余待完成任务按截止日期和优先级排序；
- 已完成任务以灰色显示；
- 底部状态栏显示数据文件路径。

这些结果说明：

- 任务 CRUD、排序和状态渲染均正常；
- 表格的单元格渲染器能根据行数据改变颜色：已完成优先显示灰色，未完成且逾期才显示红色；
- 截图展示的是「已完成灰色」；红色逾期效果可用一条截止日期为昨天、状态仍为待完成的任务验证；
- 底部状态栏能在数据变化后刷新。

### 6.3 专注计时结果

![番茄专注界面](../screenshots/02-timer.png)

截图中的结果：

- 模式为「专注中」，倒计时从 25:00 开始，截图为 24:58；
- 进度条随时间推进；
- 关联任务下拉框可选择未完成任务；
- 专注/休息时长可调整；
- 底部显示「今日专注：25 分钟」「今日完成：2 个任务」。

测试时点击「开始专注」，等待约 2 秒后截图，再暂停并重置。截图证明：

- 计时线程能按秒更新 UI；
- 暂停按钮在运行态显示为「暂停」；
- 重置后可以回到初始状态；
- 今日统计能在数据变化后刷新。

### 6.4 学习统计结果

![学习统计界面](../screenshots/03-statistics.png)

截图中的结果：

- 今日完成任务：2；
- 今日专注：25 分钟；
- 任务总数：7；
- 完成率：42.9%；
- 最近 7 天专注分钟：45、25、50、30、60、40、25；
- 最近 7 天完成任务：0、0、0、0、1、0、2；
- 连续学习 7 天，最近 7 天专注 4 小时 35 分钟。

核对：

```text
45 + 25 + 50 + 30 + 60 + 40 + 25 = 275 分钟
275 / 60 = 4 小时 35 分钟
```

统计结果与示例数据一致，说明：

- 按日聚合正确；
- 今日值、完成率、连续天数计算正确；
- Java2D 图表能正确映射数值到柱高；
- 表格与图表使用同一份 `DailyStat` 数据，不会出现两套口径。

### 6.5 测试结果

执行：

```powershell
.\test.ps1
```

最近一次结果：

```text
[ 26 tests found           ]
[ 26 tests successful      ]
[  0 tests failed          ]
```

测试运行时间约 0.7 秒（不含编译；最近一次为 699 ms）。详细用例见 `docs/TESTING.md`。

### 6.6 CSV 导出结果

通过任务页的「导出 CSV」按钮或菜单 `文件 > 导出任务 CSV...`，会生成文件名形如：

```text
exports/tasks-<时间戳>.csv
```

例如时间戳为 `20261130-231500` 时，文件名为 `exports/tasks-20261130-231500.csv`。该路径是格式示例，不表示仓库中附带了一次真实导出。

文件特征：

- UTF-8 BOM；
- 表头：`ID,标题,描述,分类,优先级,截止日期,状态,创建时间,完成时间`；
- CRLF 行尾；
- 含逗号、引号、换行的字段按 RFC 4180 加引号。

自动化测试 `CsvExportServiceTest` 验证了转义、BOM、表头和带时间戳的文件名。

---

## 7. 结果分析与讨论

### 7.1 目标达成情况

| 目标 | 结果 | 证据 |
| --- | --- | --- |
| 任务 CRUD | 达成 | 任务页截图、`TaskServiceTest` |
| 搜索与筛选 | 达成 | `TaskService.filter`、测试用例 |
| 截止日期与逾期提示 | 达成 | 渲染器中的逾期红色逻辑、`TaskTest`；截图为已完成灰色样式 |
| 番茄钟 | 达成 | 计时截图、`FocusTimerServiceTest` |
| 自动记录专注 | 达成 | `StatisticsService.recordFocusSession`、统计截图 |
| 7 天统计与图表 | 达成 | 统计截图、`StatisticsServiceTest` |
| CSV 导出 | 达成 | `CsvExportServiceTest` |
| 本地持久化 | 达成 | SQLite 文件、启动初始化 |
| 自动化测试 | 达成 | 26/26 通过 |
| 文档完整 | 达成 | README、本报告、测试/演示/提交文档 |

### 7.2 质量分析

**优点**：

1. **结构清晰**：UI、业务、DAO、模型分离，新增一个统计指标通常只需要改 Service 和 Panel，不需要动 SQL 以外的层。
2. **可测试**：核心逻辑不依赖 Swing；数据库测试使用临时文件；26 个测试覆盖了主要边界。
3. **线程处理认真**：计时器没有直接在后台线程改 Swing 组件，而是切回 EDT；代际控制避免了旧线程覆盖新状态。
4. **数据安全**：所有 SQL 参数化；外键开启；删除任务不破坏历史记录。
5. **文档与截图完整**：不是只交代码，而是能说明「为什么这样做」。

**不足**：

1. **UI 视觉偏传统**：Nimbus 和系统字体无法达到现代 Web/移动应用的精致程度；但作为 Swing 课程项目可以接受。
2. **统计查询效率一般**：按日多次查询，数据量大时不如一次 `GROUP BY`；当前数据规模下无明显影响。
3. **没有事务包裹多步操作**：目前每个 DAO 方法是单条语句，天然原子；如果未来实现「完成任务并同时写专注记录」这类组合操作，需要显式事务。
4. **没有数据库迁移机制**：表结构变化需要手动处理；当前版本用 `CREATE TABLE IF NOT EXISTS`，适合初始版本。
5. **CSV 只有导出**：没有导入和字段映射；作为补充功能足够，但不是完整的数据交换方案。

### 7.3 性能与可用性

- **启动**：创建/打开 SQLite 文件、建表、加载 7 条任务，耗时远低于 1 秒；
- **列表**：任务量在几百条以内，`findAll` + 客户端筛选没有可感知延迟；
- **计时**：每秒一次回调，UI 更新轻量；
- **统计**：7 天 × 2 次查询，数据量小；连续天数最多 60 天，约 120 次查询，仍在可接受范围；
- **内存**：无大对象、无图片缓存，常驻内存主要是 Swing 组件和少量任务对象。

可用性方面，三个标签页对应三个高频任务，主要操作不超过两次点击；错误提示使用对话框，避免静默失败。缺点是窗口最小化后没有系统通知，用户可能错过计时结束；这是后续最值得优先改进的点。

### 7.4 与同类产品对比

StudyDesk 的功能数量明显少于 Todoist、Forest 等商业产品，但它有三个不同目标：

1. **教学可解释性**：每个类、每条 SQL、每个线程策略都能在报告中解释；
2. **离线与隐私**：数据只在本机，不需要账号；
3. **可修改性**：代码量小，学生可以在此基础上继续加功能，而不是被商业产品的封闭生态限制。

因此，它不应以「功能数量」与商业产品比较，而应以「是否完整实现了一个自洽的小型系统」来评价。

### 7.5 局限与改进方向

**近期可做**：

- 系统托盘 + 计时结束通知；
- 任务重复（每天/每周）和子任务；
- CSV 导入与字段映射；
- 删除撤销（软删除）；
- 统计按课程分类筛选；
- 更细的专注记录（关联任务、休息记录分开展示）。

**中期可做**：

- 使用 `GROUP BY` 一次查询 7 天数据，减少查询次数；
- 引入数据库版本号和迁移脚本；
- 使用 `jpackage` 生成 Windows 安装包；
- 增加 UI 自动化测试（如 AssertJ Swing）；
- 支持浅色/深色主题。

**长期可做**：

- 可选的云同步（需要登录、冲突解决、隐私设计）；
- 多设备；
- 更丰富的学习报告（周报、月报、课程维度）；
- 与日历集成。

这些方向之所以没有在本次实现，是因为它们会显著扩大范围，影响课程项目的完成度和可解释性。先做出一个完整的小系统，再逐步扩展，是更稳妥的工程策略。

### 7.6 收获与反思

通过这个项目，我实践了以下内容：

1. **从需求到实现的完整过程**：先定义范围和验收标准，再设计表结构、类和界面，最后测试和写文档。
2. **Swing 的线程模型**：理解了「后台线程不能直接改 UI」不是一句口号，而是需要通过 `invokeLater` 把更新排队到 EDT。
3. **JDBC 的细节**：`PreparedStatement`、生成主键、可空字段、外键、日期以 TEXT 存储的取舍。
4. **测试的价值**：在修改 `FocusTimerService` 和 CSV 转义时，测试能快速告诉我有没有破坏已有行为。
5. **文档也是工程的一部分**：截图、运行命令、测试结果和设计理由，能让别人（以及未来的自己）理解项目，而不是只看到一堆文件。

最大的教训是**范围控制**：最初曾考虑网络、AI、多人协作等更「炫」的方向，但这些功能会让项目变成「演示多、讲不清」。最终选择单机、离线、可测试的方案，反而更容易把每一层做扎实。

---

## 8. 结论

StudyDesk 完成了一个可运行、可持久化、可测试的个人学习任务与番茄钟桌面应用。它使用 Java 17 + Swing 构建界面，使用 SQLite + JDBC 保存数据，使用独立线程实现计时器，使用 Java2D 绘制统计图，并通过 26 个 JUnit 5 测试验证核心逻辑。

项目的主要价值不在于功能数量，而在于：

- 需求边界清晰，功能完整闭环；
- 分层合理，代码可读、可维护；
- 线程、数据库、CSV、图表等关键点有明确的设计理由；
- 测试和文档能够支撑「这不是一个只能运行一次的演示」。

如果继续迭代，优先方向是系统通知、重复任务、CSV 导入和安装包；这些改进可以在不破坏现有分层的前提下逐步加入。

---

## 9. 参考文献

以下文献与资料用于理解番茄工作法、任务管理、自我调节学习以及 Java/Swing/JDBC 的技术背景。项目代码为原创实现，未复制这些资料的示例源码。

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

> 第三方库的许可证与修改说明见 [`docs/REFERENCES.md`](REFERENCES.md)。

---

## 附录 A：常用命令

```powershell
# 编译
.\build.ps1

# 运行
.\run.ps1

# 运行并插入示例数据（仅空库）
.\run.ps1 -Demo

# 测试
.\test.ps1
```

手动编译/运行：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$javac = Join-Path $env:JAVA_HOME 'bin\javac.exe'
$java  = Join-Path $env:JAVA_HOME 'bin\java.exe'
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName }

& $javac --release 17 -encoding UTF-8 -cp 'lib/*' -d bin $sources
& $java -cp 'bin;lib/*' com.studydesk.App --demo
```

## 附录 B：提交前检查清单

- [x] 源码可编译；
- [x] 26 个测试全部通过；
- [x] README 包含运行方法、截图和文档索引；
- [x] 报告包含选题理由、相关研究、设计、实现、运行结果、分析讨论和参考文献；
- [x] 截图使用示例数据，且标题标注「示例数据」；
- [x] `LICENSE` 使用 MIT；
- [x] `docs/REFERENCES.md` 列出第三方库和许可证；
- [x] `.gitignore` 排除 `bin/`、`test-bin/`、`data/*.db`、`exports/`；
- [ ] 将 `LICENSE` 中的占位姓名替换为作者姓名（如果尚未替换）；
- [ ] 在 GitHub 创建仓库并推送；
- [ ] 确认仓库所有者为提交者本人；
- [ ] 如需额外加分，录制并上传演示视频。

## 附录 C：文档与代码的对应关系

| 报告内容 | 主要源码 |
| --- | --- |
| 任务模型 | `src/com/studydesk/model/Task.java` |
| 数据库初始化 | `src/com/studydesk/db/Database.java` |
| 任务 SQL | `src/com/studydesk/db/TaskDao.java` |
| 专注记录 SQL | `src/com/studydesk/db/FocusSessionDao.java` |
| 任务业务规则 | `src/com/studydesk/service/TaskService.java` |
| 计时器状态机 | `src/com/studydesk/service/FocusTimerService.java` |
| 统计聚合 | `src/com/studydesk/service/StatisticsService.java` |
| CSV 导出 | `src/com/studydesk/service/CsvExportService.java` |
| 任务界面 | `src/com/studydesk/ui/TaskPanel.java` |
| 番茄钟界面 | `src/com/studydesk/ui/TimerPanel.java` |
| 统计界面 | `src/com/studydesk/ui/StatsPanel.java` |
| Java2D 图表 | `src/com/studydesk/ui/BarChartPanel.java` |
| 主窗口 | `src/com/studydesk/ui/MainFrame.java` |
| 示例数据 | `src/com/studydesk/DemoData.java` |
| 测试 | `test/com/studydesk/**` |

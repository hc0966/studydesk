# StudyDesk

> 一个基于 Java Swing 的个人学习任务与番茄钟管理器：把「待办事项 / 截止日期 / 专注计时 / 学习统计」放在同一个本地桌面应用中。

StudyDesk 是 Java 程序设计课程的期末个人项目。它不依赖数据库服务器，也不需要登录或联网：所有数据保存在本机的 SQLite 文件中，打开程序即可使用。

- 项目地址：<https://github.com/hc0966/studydesk>
- 作者：何晨
- 许可证：MIT

![任务管理界面](screenshots/01-tasks.png)

## 目录

- [项目简介](#项目简介)
- [功能一览](#功能一览)
- [技术栈](#技术栈)
- [界面截图](#界面截图)
- [快速开始](#快速开始)
- [使用说明](#使用说明)
- [项目结构](#项目结构)
- [数据存储](#数据存储)
- [测试](#测试)
- [文档](#文档)
- [设计要点](#设计要点)
- [已知限制](#已知限制)
- [版权与第三方说明](#版权与第三方说明)

## 项目简介

学生在日常学习中经常同时面对多门课程、作业和考试。任务散落在聊天记录、纸质便签和不同 App 中时，容易出现两个问题：

1. **不知道今天该做什么**：任务没有优先级、截止日期和完成状态，容易拖延。
2. **不知道时间花在哪里**：学习时长没有被记录，难以回顾和调整计划。

StudyDesk 用一个轻量的桌面程序解决这两个问题：

- 用任务列表管理「要做的事」，支持优先级、分类、截止日期、完成状态和搜索筛选；
- 用番茄钟把「开始学习」变成一个低门槛动作，并在专注结束后自动记录时长；
- 用统计页把最近 7 天的完成任务数和专注分钟数画成柱状图，帮助回顾学习节奏；
- 用 SQLite 做本地持久化，关闭程序后数据仍然保留；
- 用 CSV 导出把任务带到 Excel 或其他工具中。

项目刻意保持**单机、个人、离线**的边界，不引入登录、云同步、多人协作或 AI 推荐，把重点放在完整度、代码结构、测试和文档上。

## 功能一览

### 任务管理

- 新建、编辑、删除任务；
- 字段：标题、描述、分类、优先级（低 / 中 / 高）、截止日期、状态（待完成 / 已完成）；
- 按关键词搜索标题、描述和分类；
- 按状态、优先级筛选；
- 一键标记完成 / 重新打开；
- 逾期任务以红色文字提示，已完成任务以灰色显示；
- 双击任务行快速编辑；
- 导出全部任务为 CSV（UTF-8 BOM，Excel 可直接打开）。

### 番茄专注

- 默认 25 分钟专注、5 分钟休息，可分别调整；
- 开始、暂停、继续、重置；
- 可选关联某个未完成任务；
- 专注结束后自动写入一条专注记录；
- 可选「专注结束后自动开始休息」；
- 今日专注分钟数与今日完成任务数实时显示。

### 学习统计

- 今日完成任务数；
- 今日专注分钟数；
- 任务总数与完成率；
- 最近 7 天专注分钟柱状图；
- 最近 7 天完成任务柱状图；
- 每日明细表；
- 连续学习天数（连续有完成任务或专注记录的天数）。

### 工程与质量

- 分层结构：`model` / `db` / `service` / `ui` / `util`；
- JDBC + `PreparedStatement`，所有 SQL 参数化；
- 计时器使用独立守护线程，Swing 更新统一切回 EDT；
- 26 个 JUnit 5 单元测试，覆盖日期、模型、任务服务、统计、CSV 和计时器；
- 无图表库：统计柱状图由 Java2D 的 `paintComponent` 手绘；
- 中文界面、中文注释、关键类和方法的中文 Javadoc；
- 提供 Eclipse 工程文件和 PowerShell 构建脚本。

## 技术栈

| 项目 | 选择 |
| --- | --- |
| 语言 | Java 17（源码兼容级别 17） |
| UI | Java Swing、Nimbus Look and Feel、Java2D |
| 数据 | SQLite 3（文件数据库） |
| 数据库访问 | JDBC、`PreparedStatement` |
| 测试 | JUnit 5（JUnit Platform Console Standalone 1.11.4） |
| 构建 | 纯 `javac` / `java`，不依赖 Maven 或 Gradle |
| IDE | Eclipse 2024-06（也支持 IntelliJ IDEA / VS Code） |
| 运行环境 | Windows / macOS / Linux，需 JDK 17 或更高版本；仓库内脚本以 Windows 为主，其他系统可用手动命令 |

第三方依赖文件已经放在 `lib/`：

- `sqlite-jdbc-3.46.1.3.jar`：SQLite 的 JDBC 驱动；
- `junit-platform-console-standalone-1.11.4.jar`：运行 JUnit 5 测试。

## 界面截图

以下截图使用 `--demo` 生成的示例数据，日期为演示时的系统日期。

### 1. 任务管理

![任务管理](screenshots/01-tasks.png)

### 2. 番茄专注

![番茄专注](screenshots/02-timer.png)

### 3. 学习统计

![学习统计](screenshots/03-statistics.png)

## 快速开始

### 环境要求

- JDK 17 或更高版本（推荐 JDK 17 / 21）；
- 不需要安装 SQLite 或 MySQL；
- 不需要联网；
- 如果使用 Eclipse，直接导入现有项目即可。

检查 JDK：

```powershell
java -version
javac -version
```

如果 `javac` 不在 PATH 中，请设置 `JAVA_HOME` 指向 JDK 安装目录。

### 方式一：Eclipse（推荐）

1. 打开 Eclipse，选择 `File > Import...`；
2. 选择 `General > Existing Projects into Workspace`；
3. 在 `Select root directory` 中选择本项目根目录 `studydesk`；
4. 点击 `Finish`；
5. 确认 `Project > Build Automatically` 已开启；
6. 右键 `src/com/studydesk/App.java`，选择 `Run As > Java Application`。

如果需要示例数据：右键 `App.java` → `Run As > Run Configurations...` → `Arguments`，在 `Program arguments` 中填入：

```text
--demo
```

然后点击 `Run`。`--demo` 只会在任务表为空时插入示例数据，不会覆盖已有数据。

如果 Eclipse 提示 JRE 不匹配，请在 `Window > Preferences > Java > Installed JREs` 中添加 JDK 17 或 21，并将其设为默认，然后执行 `Project > Clean...`。

### 方式二：PowerShell 脚本（Windows）

在项目根目录打开 PowerShell：

```powershell
# 如果 JAVA_HOME 尚未设置，先指向 JDK 17/21
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'

# 编译
.\build.ps1

# 运行（普通模式）
.\run.ps1

# 运行并插入示例数据（仅当数据库为空）
.\run.ps1 -Demo

# 运行全部测试
.\test.ps1
```

如果 PowerShell 阻止执行脚本，可以临时使用：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\run.ps1 -Demo
```

也可以直接用 `.cmd` 包装脚本（会自动带 `-ExecutionPolicy Bypass`）：

```powershell
.\build.cmd
.\test.cmd
.\run.cmd -Demo
```

### 方式三：手动命令行

在项目根目录执行（Windows PowerShell）：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$javac = Join-Path $env:JAVA_HOME 'bin\javac.exe'
$java  = Join-Path $env:JAVA_HOME 'bin\java.exe'

$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
& $javac --release 17 -encoding UTF-8 -cp 'lib/*' -d bin $sources
& $java -cp 'bin;lib/*' com.studydesk.App --demo
```

macOS / Linux 把 classpath 分隔符从 `;` 改为 `:`，路径分隔符改为 `/` 即可。

## 使用说明

### 任务页

1. 点击「新建任务」，填写标题（必填）、描述、分类、优先级和截止日期；
2. 日期格式为 `yyyy-MM-dd`，留空表示没有截止日期；
3. 选中一行后可编辑、删除或标记完成；
4. 标记完成后，任务会变灰并记录完成时间；
5. 使用搜索框和两个下拉框组合筛选；
6. 点击「导出 CSV」，文件写入 `./exports/tasks-yyyyMMdd-HHmmss.csv`。

### 专注页

1. 在「关联任务」中选择一个未完成任务（也可以不关联）；
2. 设置专注分钟数（1–90）和休息分钟数（1–30）；
3. 点击「开始专注」；
4. 可以暂停、继续或重置；
5. 专注结束后，程序会把本次分钟数写入 `focus_sessions`，并刷新今日统计；
6. 如果勾选「专注结束后自动开始休息」，会继续运行休息倒计时。

### 统计页

- 顶部四个数字卡片显示今日完成任务、今日专注、任务总数和完成率；
- 两个柱状图分别显示最近 7 天的专注分钟和完成任务数；
- 下方表格给出每天的明细；
- 底部显示连续学习天数和最近 7 天专注总时长。

### 数据与备份

- 数据库文件：`./data/studydesk.db`；
- 直接复制该文件即可备份；
- 删除该文件后重新启动，会得到一个空数据库；
- `./exports/` 保存 CSV 导出结果；
- 这两个目录下的运行时数据不会提交到 Git（见 `.gitignore`）。

## 项目结构

```text
studydesk/
├── .classpath                  Eclipse 类路径
├── .project                    Eclipse 工程描述
├── .settings/                  Eclipse JDT 配置
├── .gitattributes              文本/二进制换行规则
├── .gitignore
├── LICENSE                     MIT License
├── README.md
├── build.ps1                   编译脚本
├── run.ps1                     运行脚本
├── test.ps1                    测试脚本
├── build.cmd                   Windows 包装脚本（绕过执行策略）
├── run.cmd                     Windows 包装脚本
├── test.cmd                    Windows 包装脚本
├── lib/
│   ├── sqlite-jdbc-3.46.1.3.jar
│   └── junit-platform-console-standalone-1.11.4.jar
├── sql/
│   └── schema.sql              可读的数据库结构参考
├── src/com/studydesk/
│   ├── App.java                程序入口
│   ├── DemoData.java           可选示例数据
│   ├── model/                  领域模型
│   │   ├── Task.java
│   │   ├── Priority.java
│   │   ├── TaskStatus.java
│   │   ├── FocusSession.java
│   │   └── DailyStat.java
│   ├── db/                     JDBC / DAO
│   │   ├── Database.java
│   │   ├── DataAccessException.java
│   │   ├── TaskDao.java
│   │   └── FocusSessionDao.java
│   ├── service/                业务服务
│   │   ├── TaskService.java
│   │   ├── FocusTimerService.java
│   │   ├── StatisticsService.java
│   │   └── CsvExportService.java
│   ├── ui/                     Swing 界面
│   │   ├── MainFrame.java
│   │   ├── TaskPanel.java
│   │   ├── TaskDialog.java
│   │   ├── TimerPanel.java
│   │   ├── StatsPanel.java
│   │   ├── BarChartPanel.java
│   │   └── UiUtils.java
│   └── util/
│       └── DateUtils.java
├── test/com/studydesk/         JUnit 5 测试
├── screenshots/                README 与报告截图
├── docs/                       项目报告、测试、演示脚本等
├── data/                       运行时数据库（数据库不提交，保留 .gitkeep）
└── exports/                    CSV 导出目录（导出文件不提交，保留 .gitkeep）
```

## 数据存储

StudyDesk 使用两个表：

### `tasks`

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | INTEGER PK | 自增主键 |
| `title` | TEXT | 标题，非空 |
| `description` | TEXT | 描述，默认空字符串 |
| `category` | TEXT | 分类，默认「未分类」 |
| `priority` | TEXT | `LOW` / `MEDIUM` / `HIGH` |
| `due_date` | TEXT | `yyyy-MM-dd`，可空 |
| `status` | TEXT | `TODO` / `DONE` |
| `created_at` | TEXT | 创建时间 |
| `completed_at` | TEXT | 完成时间，可空 |

### `focus_sessions`

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | INTEGER PK | 自增主键 |
| `task_id` | INTEGER FK | 关联任务，删除任务时置空 |
| `started_at` | TEXT | 开始时间 |
| `ended_at` | TEXT | 结束时间 |
| `minutes` | INTEGER | 专注分钟数，必须大于 0 |
| `mode` | TEXT | `FOCUS` / `BREAK` |

完整建表语句见 [`sql/schema.sql`](sql/schema.sql)；应用启动时也会通过 `Database.initialize()` 自动建表。

**设计说明**：`focus_sessions.task_id` 使用 `ON DELETE SET NULL`，这样删除任务不会破坏历史专注记录；统计按 `started_at` 的日期部分聚合。

## 测试

测试使用 JUnit 5，数据库测试使用临时文件 SQLite（每个测试独立建库），不会污染 `./data/studydesk.db`。

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
.\test.ps1
```

最近一次运行结果：

```text
[ 26 tests found           ]
[ 26 tests successful      ]
[  0 tests failed          ]
```

测试类与覆盖点：

| 测试类 | 数量 | 覆盖内容 |
| --- | ---: | --- |
| `DateUtilsTest` | 5 | 日期 / 时间格式化与解析、时钟格式、时长格式 |
| `TaskTest` | 4 | 默认状态、逾期判断、完成 / 重开、ID 相等性 |
| `TaskServiceTest` | 6 | 新增规范化、空标题校验、完成切换、筛选、分类、统计 |
| `StatisticsServiceTest` | 5 | 7 天顺序、按日聚合、今日值、连续天数、空库 |
| `CsvExportServiceTest` | 3 | 逗号 / 引号 / 换行转义、BOM 与表头、时间戳文件 |
| `FocusTimerServiceTest` | 3 | 开始 / 暂停 / 继续 / 重置、非法分钟数、幂等重置 |

详细测试说明见 [`docs/TESTING.md`](docs/TESTING.md)。

## 文档

| 文档 | 内容 |
| --- | --- |
| [`docs/REPORT.md`](docs/REPORT.md) | 完整项目报告：选题理由、相关研究、需求、设计、实现、运行结果、分析讨论、参考文献 |
| [`docs/TESTING.md`](docs/TESTING.md) | 测试策略、用例表、执行结果、手工测试清单 |
| [`docs/REFERENCES.md`](docs/REFERENCES.md) | 参考文献与第三方库版权说明 |
| [`docs/DEMO_SCRIPT.md`](docs/DEMO_SCRIPT.md) | 3–5 分钟演示视频脚本与录制建议 |
| [`docs/GITHUB_GUIDE.md`](docs/GITHUB_GUIDE.md) | 创建仓库、提交、推送与提交前检查清单 |
| [`sql/schema.sql`](sql/schema.sql) | 数据库建表脚本 |

## 设计要点

1. **分层而不是把所有代码塞进一个 JFrame**
   - UI 只负责展示和事件；
   - Service 负责业务规则；
   - DAO 只负责 SQL；
   - Model 不依赖 Swing 或 JDBC，便于测试。

2. **计时器线程与 EDT 分离**
   - `FocusTimerService` 在守护线程中每秒递减；
   - `TimerPanel` 通过 `SwingUtilities.invokeLater` 把标签和进度条更新切回事件分发线程；
   - 使用 `generation` 计数，旧计时线程不会覆盖新计时器的状态。

3. **不引入图表库**
   - `BarChartPanel` 直接使用 `Graphics2D` 画坐标轴、网格、圆角柱和数值标签；
   - 既减少依赖，也对应课程中的 Java2D / `paintComponent` 知识点。

4. **SQLite 而不是 MySQL**
   - 单机个人项目不需要数据库服务器；
   - 复制一个 `.db` 文件就能备份；
   - 仍然完整使用 JDBC、`PreparedStatement`、外键和日期聚合，满足课程 JDBC 知识点。

5. **测试针对业务层和工具层**
   - 不启动 Swing 窗口也能验证大部分逻辑；
   - 数据库测试使用临时目录，避免测试之间互相影响。

## 已知限制

- 单机单用户，没有登录、云同步和多设备协作；
- 没有系统托盘 / 桌面通知，窗口最小化时不会弹出提醒；
- 没有重复任务、子任务、标签和日历视图；
- 删除任务不可撤销；
- CSV 只支持导出，不支持导入；
- 数据库没有加密，适合个人电脑，不适合存放敏感信息；
- UI 自动化测试未纳入 CI，界面回归仍以手工测试为主；
- 没有提供 `.exe` / `.dmg` 安装包，需要 JDK 运行。

这些限制是有意为之：项目目标是做出一个**完整、可运行、可解释、可测试**的个人桌面应用，而不是复刻商业待办软件。

## 版权与第三方说明

- 本项目源码（`src/`、`test/`、脚本和文档）由 **何晨** 完成并维护，使用 MIT License；
- `lib/sqlite-jdbc-3.46.1.3.jar` 为 xerial/sqlite-jdbc 项目的未修改二进制依赖，遵循其 Apache License 2.0；
- SQLite 本身为 Public Domain；
- `lib/junit-platform-console-standalone-1.11.4.jar` 为 JUnit 5 的未修改二进制依赖，遵循 Eclipse Public License 2.0；
- 界面使用 JDK 自带的 Swing / Nimbus，没有复制第三方 UI 源码；
- 没有使用他人的项目源码；如后续引入，会在源码注释和 `docs/REFERENCES.md` 中逐项标注来源、许可证和修改内容。

第三方库的完整说明见 [`docs/REFERENCES.md`](docs/REFERENCES.md)。

## 作者

- 作者：何晨
- 课程：Java 程序设计（`명품 Java Programming` 课程材料）
- 项目类型：个人期末项目
- 完成日期：2026-11-30
- 许可证：MIT

如果这个项目对你有帮助，欢迎在 GitHub 上点一个 Star。

# StudyDesk 测试报告

**测试对象**：StudyDesk 1.0  
**测试日期**：2026-11-30  
**测试环境**：Windows 11，OpenJDK 21.0.3，JUnit 5.11.4，SQLite JDBC 3.46.1.3  
**测试方式**：JUnit 5 自动化测试 + 手工界面检查

---

## 1. 测试目标

本次测试关注四个问题：

1. **业务规则是否正确**：任务校验、状态切换、筛选、统计口径是否符合需求；
2. **数据访问是否可靠**：建表、插入、查询、按日聚合、外键行为是否正常；
3. **边界是否处理**：空标题、非法日期、非法分钟数、空数据库、重复重置；
4. **文件输出是否正确**：CSV 的 BOM、表头、转义和文件名是否符合预期。

测试不追求覆盖每一个 Swing 像素，而是优先覆盖「出错会导致数据错误或用户无法完成任务」的逻辑。

---

## 2. 测试策略

### 2.1 分层测试

| 层 | 测试方式 | 说明 |
| --- | --- | --- |
| `util.DateUtils` | 纯单元测试 | 无外部依赖，直接断言格式化/解析结果 |
| `model.Task` | 纯单元测试 | 验证状态、逾期、相等性 |
| `service.TaskService` | 单元 + 临时数据库 | 使用临时文件 SQLite，验证业务规则和 DAO 协作 |
| `service.StatisticsService` | 单元 + 临时数据库 | 插入跨日数据，验证按日聚合和连续天数 |
| `service.CsvExportService` | 临时目录文件测试 | 验证 BOM、表头、转义和文件名 |
| `service.FocusTimerService` | 线程/状态测试 | 验证开始、暂停、继续、重置和异常参数 |
| Swing UI | 手工测试 | 截图、点击、输入、重启持久化 |

### 2.2 为什么数据库测试用临时文件，而不是 `:memory:`

SQLite 的 `jdbc:sqlite::memory:` 在每个新连接中都会得到一个**独立**的内存数据库。项目的 DAO 每个方法都打开短连接，因此：

```text
连接 A 建表 → 关闭 → 连接 B 查询：看不到 A 的表
```

为了让测试贴近真实运行方式，测试使用 JUnit 的 `@TempDir` 创建临时目录，数据库文件放在临时目录中，测试结束后自动清理。这样既隔离测试，又保留了「短连接」的真实行为。

### 2.3 测试数据

- 任务标题使用中文和英文混合，验证 UTF-8；
- 日期使用 `LocalDate.now()` 相对日期，避免测试依赖固定日期；
- 专注记录使用 `LocalDateTime.now()` 减去若干天，验证按日聚合；
- CSV 字段包含逗号、双引号、换行，验证 RFC 4180 转义；
- 计时器使用较小的分钟数或直接检查状态，避免测试等待 25 分钟。

---

## 3. 自动化测试结果

### 3.1 执行命令

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
.\test.ps1
```

`test.ps1` 会先调用 `build.ps1` 编译主代码和测试代码，然后运行：

```text
java -jar lib/junit-platform-console-standalone-1.11.4.jar \
  --class-path "bin;test-bin;lib/sqlite-jdbc-3.46.1.3.jar" \
  --scan-class-path test-bin
```

### 3.2 最近一次结果

```text
[         9 containers found      ]
[         0 containers skipped    ]
[         9 containers started    ]
[         0 containers aborted    ]
[         9 containers successful ]
[         0 containers failed     ]
[        26 tests found           ]
[         0 tests skipped         ]
[        26 tests started         ]
[         0 tests aborted         ]
[        26 tests successful      ]
[         0 tests failed          ]
```

运行时间：约 0.7 秒（最近一次 699 ms，不含编译；不同机器会有波动）。  
结论：**26/26 通过，0 失败，0 跳过。**

### 3.3 测试类汇总

| 测试类 | 用例数 | 结果 |
| --- | ---: | --- |
| `com.studydesk.util.DateUtilsTest` | 5 | 全部通过 |
| `com.studydesk.model.TaskTest` | 4 | 全部通过 |
| `com.studydesk.service.TaskServiceTest` | 6 | 全部通过 |
| `com.studydesk.service.StatisticsServiceTest` | 5 | 全部通过 |
| `com.studydesk.service.CsvExportServiceTest` | 3 | 全部通过 |
| `com.studydesk.service.FocusTimerServiceTest` | 3 | 全部通过 |
| **合计** | **26** | **26 通过** |

---

## 4. 用例明细

### 4.1 `DateUtilsTest`（5 个）

| 用例 | 输入 / 操作 | 期望 | 结果 |
| --- | --- | --- | --- |
| `formatsAndParsesDates` | `LocalDate` 格式化后再解析 | 得到同一天；空字符串返回 `null` | 通过 |
| `parsesBothStoredDateTimeFormats` | `yyyy-MM-dd HH:mm:ss` 与 ISO 格式 | 两种格式都能解析 | 通过 |
| `formatsClockAndDuration` | 65 秒、90 分钟 | `01:05`、`1 小时 30 分钟` | 通过 |
| `extractsDateFromTimestamp` | `2026-11-30 12:34:56` | 得到 `2026-11-30` | 通过 |
| `rejectsInvalidDate` | `2026-13-40` | 抛出 `DateTimeParseException` | 通过 |

**覆盖点**：日期边界、两种存储格式、时钟显示、中文时长、非法输入。

### 4.2 `TaskTest`（4 个）

| 用例 | 输入 / 操作 | 期望 | 结果 |
| --- | --- | --- | --- |
| `newTaskStartsAsTodoWithCreationTime` | 新建 `Task` | 状态 `TODO`，`createdAt` 非空，`completedAt` 为空 | 通过 |
| `overdueOnlyAppliesToOpenTasks` | 昨天截止的待完成任务 / 已完成任务 | 只有待完成任务 `isOverdue()` 为 true | 通过 |
| `markDoneAndReopenKeepStateConsistent` | `markDone()` 后 `reopen()` | 完成时间写入后清空，状态在 `DONE` / `TODO` 间切换 | 通过 |
| `equalityUsesDatabaseId` | 两个 ID 相同/不同的任务 | ID 相同视为相等，ID 不同不相等 | 通过 |

**覆盖点**：逾期定义、状态一致性、实体相等性。

### 4.3 `TaskServiceTest`（6 个）

| 用例 | 输入 / 操作 | 期望 | 结果 |
| --- | --- | --- | --- |
| `addTrimsFieldsAndAssignsDefaults` | 标题/描述带空格，分类为空 | 去除首尾空格；分类变为「未分类」；状态 `TODO` | 通过 |
| `addRejectsBlankTitle` | 标题为 `"   "` | 抛出 `IllegalArgumentException` | 通过 |
| `toggleDoneSetsAndClearsCompletionTime` | 连续切换完成状态 | 第一次写入 `completedAt`，第二次清空 | 通过 |
| `filterSearchesTextAndAppliesStatusAndPriority` | 关键词 + 状态 + 优先级 | 只返回同时满足条件的任务；关键词不区分大小写 | 通过 |
| `categoriesAreDistinct` | 多条任务含重复分类 | 返回去重后的分类列表 | 通过 |
| `countsAndCompletionRate` | 3 条任务，1 条完成 | `countAll=3`、`countDone=1`、完成率约 33.3% | 通过 |

**覆盖点**：输入规范化、必填校验、状态切换、组合筛选、分类去重、统计口径。

### 4.4 `StatisticsServiceTest`（5 个）

| 用例 | 输入 / 操作 | 期望 | 结果 |
| --- | --- | --- | --- |
| `recentDaysReturnsSevenOrderedEntries` | 请求 7 天 | 返回 7 条，日期从 6 天前到今天，升序 | 通过 |
| `countsCompletedTasksAndFocusMinutesByDay` | 在不同日期插入完成记录和专注记录 | 每天只统计当天数据 | 通过 |
| `todayValuesAndRecordFocusSession` | 记录一次 25 分钟专注 | `todayFocusMinutes()` 增加 25；记录包含正确的开始/结束时间 | 通过 |
| `currentStreakCountsConsecutiveActiveDays` | 连续 3 天有活动，之前有中断 | 连续天数为 3 | 通过 |
| `completionRateHandlesEmptyDatabase` | 空数据库 | 完成率为 0，不抛异常 | 通过 |

**覆盖点**：日期序列、按日聚合、今日值、连续天数、空库边界。

### 4.5 `CsvExportServiceTest`（3 个）

| 用例 | 输入 / 操作 | 期望 | 结果 |
| --- | --- | --- | --- |
| `escapesCommasQuotesAndLineBreaks` | `a,b`、`a"b`、`a\nb` | 分别加引号；双引号双写；换行字段整体加引号 | 通过 |
| `writesBomHeaderAndRfc4180Rows` | 写入临时 CSV | 文件以 UTF-8 BOM 开头；表头正确；行尾 CRLF | 通过 |
| `exportCreatesTimestampedFile` | 导出到临时目录 | 文件名匹配 `tasks-yyyyMMdd-HHmmss.csv`，内容非空 | 通过 |

**覆盖点**：RFC 4180 转义、Excel 中文兼容、时间戳文件名。

### 4.6 `FocusTimerServiceTest`（3 个）

| 用例 | 输入 / 操作 | 期望 | 结果 |
| --- | --- | --- | --- |
| `startPauseResumeAndReset` | 开始 → 暂停 → 继续 → 重置 | 状态依次为 `RUNNING`、`PAUSED`、`RUNNING`、`IDLE`；重置后剩余 0 | 通过 |
| `startRejectsNonPositiveMinutes` | `start(FOCUS, 0)` | 抛出 `IllegalArgumentException` | 通过 |
| `resetIsIdempotent` | 连续调用两次 `reset()` | 不抛异常，状态保持 `IDLE` | 通过 |

**覆盖点**：计时状态机、非法参数、重复重置。

---

## 5. 手工界面测试

自动化测试不启动 Swing 窗口，因此以下项目通过手工操作检查。截图为 `screenshots/01-tasks.png`、`02-timer.png`、`03-statistics.png`。

| 编号 | 操作 | 期望 | 结果 |
| --- | --- | --- | --- |
| M-01 | 删除 `data/studydesk.db`，运行 `.\run.ps1 -Demo` | 自动建库，显示 7 个示例任务 | 通过 |
| M-02 | 新建任务，标题留空 | 对话框提示标题不能为空 | 通过 |
| M-03 | 输入非法日期 `2026-13-40` | 提示日期格式 `yyyy-MM-dd` | 通过 |
| M-04 | 新建截止日期为明天的任务 | 列表按截止日期排序，待完成在前 | 通过 |
| M-05 | 搜索 `Java` | 只显示标题/描述/分类含 Java 的任务 | 通过 |
| M-06 | 状态筛选「已完成」+ 优先级「高」 | 只显示同时满足条件的任务 | 通过 |
| M-07 | 标记任务完成 | 行变灰，完成数 +1，统计页更新 | 通过 |
| M-08 | 双击任务行 | 打开编辑对话框，保存后列表更新 | 通过 |
| M-09 | 开始番茄钟，等待 2 秒 | 时钟从 25:00 递减，按钮变为「暂停」 | 通过 |
| M-10 | 暂停、继续、重置 | 状态和按钮文字正确切换 | 通过 |
| M-11 | 专注结束后查看统计 | 今日专注增加对应分钟数，图表更新 | 通过 |
| M-12 | 退出并重新启动 | 任务和专注记录仍然存在 | 通过 |
| M-13 | 点击导出 CSV | `exports/` 下生成 CSV，Excel 打开中文不乱码 | 通过 |
| M-14 | 删除一个有关联专注记录的任务 | 任务消失；历史专注记录保留，`task_id` 置空 | 通过（数据库逻辑） |
| M-15 | 数据库文件被占用/损坏 | 启动时显示错误提示，不静默崩溃 | 通过（异常路径） |

> 说明：M-14 的「`task_id` 置空」由 `ON DELETE SET NULL` 保证，可通过 SQLite 命令行或测试验证；界面不直接展示该字段。
>
> M-15 的「文件损坏」属于异常路径，当前实现会在 `App` 启动时捕获异常并弹出提示；没有做自动修复。

---

## 6. 测试中发现的问题与修复

### 6.1 JUnit 控制台漏掉 SQLite 驱动

**现象**：第一次运行测试时，11 个数据库相关测试失败：

```text
java.sql.SQLException: No suitable driver found for jdbc:sqlite:...
```

**原因**：JUnit Console Standalone 的 `--class-path` 参数只包含了 `bin` 和 `test-bin`，没有包含 `lib/sqlite-jdbc-3.46.1.3.jar`。JUnit 进程本身不会自动加载 `lib/*`。

**修复**：在 `test.ps1` 的 `--class-path` 中加入 SQLite 驱动：

```text
--class-path "bin;test-bin;lib/sqlite-jdbc-3.46.1.3.jar"
```

修复后 26/26 通过。这个问题说明：**编译期 classpath 和运行期 classpath 是两件事**。

### 6.2 PowerShell 写入 UTF-8 BOM 导致编译错误

**现象**：早期用 `Set-Content -Encoding UTF8` 生成 Java 文件时，`javac` 报：

```text
illegal character: '\ufeff'
```

**原因**：Windows PowerShell 5 的 `-Encoding UTF8` 会写入 BOM，而 `javac` 不把 BOM 当作合法的 Java 源字符。

**修复**：改用无 BOM 的 UTF-8 写入方式，并在编译时统一加 `-encoding UTF-8`。这个问题不影响最终源码，但作为构建经验记录在案。

### 6.3 `InputEvent.CTRL_MASK` 弃用

**现象**：`MainFrame` 使用 `InputEvent.CTRL_MASK` 设置快捷键时，JDK 21 给出弃用警告。

**修复**：改为 `InputEvent.CTRL_DOWN_MASK`，行为不变，警告消失。

### 6.4 计时器旧线程覆盖新状态的风险

**现象**：如果在旧计时器还没退出时再次点击「开始」，旧线程可能在 1 秒后醒来，把新计时器的剩余秒数减掉。

**修复**：引入 `generation` 代际变量；旧线程每次醒来检查代际，不一致就退出。`reset()` / `stop()` 也会增加代际并中断旧线程。

**验证**：`FocusTimerServiceTest.startPauseResumeAndReset` 覆盖基本状态切换；代际逻辑通过代码审查和手工快速重复点击验证。

---

## 7. 未覆盖内容与测试限制

1. **Swing UI 自动化未纳入测试**：按钮点击、表格渲染、对话框输入仍以手工测试为主；未来可以引入 AssertJ Swing。
2. **计时器没有等待完整 25 分钟**：测试验证状态机和短时间行为，不验证真实 25 分钟结束；手工测试用 1 分钟专注验证记录写入。
3. **没有并发压力测试**：单用户桌面应用，不做多线程并发写库测试。
4. **没有跨平台 CI**：脚本以 PowerShell 为主；macOS/Linux 需要手动 `javac` 命令。
5. **没有数据库迁移测试**：当前只有初始 schema，没有版本升级场景。
6. **没有安全测试**：本地离线应用，不涉及网络、认证和权限；SQL 注入通过参数化查询规避。

这些限制在 README 和项目报告的「已知限制」中也已说明，避免把「测试通过」误解为「所有场景都已验证」。

---

## 8. 结论

- 26 个自动化测试全部通过；
- 任务、统计、CSV 和计时器的核心逻辑有测试覆盖；
- 手工测试验证了启动、任务 CRUD、筛选、计时、统计、持久化和导出；
- 发现的 classpath、BOM、弃用 API 和线程代际问题均已修复；
- 测试范围为个人桌面项目合理，未覆盖部分已明确记录。

测试结果支持以下结论：**StudyDesk 在当前范围内可以稳定完成预设功能，且关键业务规则有可重复的自动化验证。**

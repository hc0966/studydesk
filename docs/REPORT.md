# StudyDesk 项目报告

## 摘要

StudyDesk 是一个用 Java Swing 编写的个人学习任务与番茄钟程序。程序提供任务的添加、修改、删除、完成状态切换，以及一个固定 25 分钟的番茄倒计时；任务数据通过 JDBC 保存到本机 SQLite 数据库。项目不依赖网络和数据库服务器，结构简单，适合作为 Java 课程的综合练习。

**关键词：** Java；Swing；SQLite；JDBC；番茄工作法；桌面应用

## 1. 选题理由

这学期课程的后半部分介绍了 Swing 界面、事件处理、线程和 JDBC。相比单独做一个小游戏或纯控制台程序，我想把这几部分串起来，做一个自己平时真的会用的小工具：

- 学习任务需要一个地方集中记录，避免散落在聊天记录和便签里；
- 番茄工作法可以把“开始学习”变成一个具体动作；
- 任务和专注记录需要保存下来，所以使用 SQLite 文件数据库，而不是每次打开都重新输入。

选择桌面程序而不是 Web 项目，是因为桌面程序不需要部署服务器，代码量也比较适合个人完成。选择 SQLite 而不是 MySQL，是因为它不需要安装数据库服务，交作业和演示时更简单。

项目的难度定位为**低难度**：功能不追求多，重点是把一个完整的小程序写清楚，包括界面、事件、线程、数据库和注释。

## 2. 相关工作与技术

### 2.1 番茄工作法

番茄工作法由 Francesco Cirillo 在 20 世纪 80 年代提出。基本做法是：设定一个 25 分钟的专注时段，在此期间只做一件事；时间到后休息 5 分钟，再进入下一个番茄时段。它的重点不是计时器本身，而是把注意力放在一个短小、可完成的时间块上。

本项目只实现了最基础的部分：25 分钟倒计时、开始/暂停/继续/重置。没有实现长休息、任务预估番茄数和专注统计。

### 2.2 Java Swing

Swing 是 Java 自带的桌面界面库。本项目用到的组件包括：

- `JFrame`：主窗口；
- `JPanel`：把表单、按钮和番茄钟分区；
- `JTable` + `DefaultTableModel`：显示任务列表；
- `JTextField`、`JComboBox`：输入标题、分类、优先级和日期；
- `JProgressBar`：显示番茄钟进度；
- `JOptionPane`：提示和删除确认。

Swing 的事件监听采用匿名内部类或简单的 Lambda，保持代码直观。

### 2.3 SQLite 与 JDBC

SQLite 是一个嵌入式关系数据库，整个数据库就是一个文件，适合单机小工具。Java 通过 JDBC 访问 SQLite，需要 `sqlite-jdbc` 驱动。本项目把驱动放在 `lib/` 中，运行时加入 classpath，不需要额外安装数据库。

## 3. 需求分析

### 3.1 功能需求

| 编号 | 需求 |
| --- | --- |
| FR-01 | 添加任务，填写标题、分类、优先级、截止日期 |
| FR-02 | 在表格中查看全部任务 |
| FR-03 | 选中任务后修改其内容 |
| FR-04 | 删除任务，删除前确认 |
| FR-05 | 切换任务的完成状态 |
| FR-06 | 提供 25 分钟倒计时，支持开始、暂停、继续、重置 |
| FR-07 | 任务数据保存到本地文件，重新打开程序后仍然存在 |

### 3.2 非功能需求

- **简单**：不需要登录、联网、安装数据库服务器。
- **可运行**：在装有 JDK 17+ 的 Windows 电脑上可以直接运行。
- **可读**：类数量少，关键代码有中文注释，方便答辩时讲解。
- **可靠**：数据库操作使用 `PreparedStatement`，避免拼接 SQL；关闭窗口时停止计时线程。

### 3.3 主要用例

1. 用户输入任务信息，点击“添加”，任务写入数据库并刷新表格。
2. 用户选中表格中的一行，表单显示该任务；修改后点击“修改”。
3. 用户选中任务，点击“完成 / 取消完成”，状态在“待完成”和“已完成”之间切换。
4. 用户点击番茄钟的“开始”，倒计时每秒更新；点击“暂停”后停止递减，点击“继续”恢复。
5. 用户关闭窗口，程序停止计时线程并退出。

## 4. 程序设计

### 4.1 总体结构

程序只有 5 个类，按职责划分如下：

| 类 | 职责 |
| --- | --- |
| `App` | 程序入口；设置外观、创建数据库、加载示例数据、打开主窗口 |
| `Task` | 任务数据类，保存一条任务的信息 |
| `TaskStore` | 封装 SQLite 的连接和增删改查 |
| `MainFrame` | 主窗口；任务表单、表格、按钮和事件处理 |
| `PomodoroPanel` | 番茄钟面板；倒计时线程和界面更新 |

程序运行时的关系可以概括为：

```text
App
 ├─ 创建 TaskStore ──→ SQLite 文件 data/studydesk.db
 └─ 创建 MainFrame
      ├─ 使用 TaskStore 读写任务
      └─ 包含 PomodoroPanel（倒计时线程）
```

### 4.2 数据库设计

程序只使用一张表 `tasks`：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | INTEGER | 主键，自动增长 |
| `title` | TEXT | 任务标题，不能为空 |
| `category` | TEXT | 分类，例如“课程学习” |
| `priority` | TEXT | 优先级：高 / 中 / 低 |
| `due_date` | TEXT | 截止日期，格式 `yyyy-MM-dd`，可以为空 |
| `done` | INTEGER | 0 表示待完成，1 表示已完成 |

建表语句：

```sql
CREATE TABLE IF NOT EXISTS tasks (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    title    TEXT NOT NULL,
    category TEXT,
    priority TEXT,
    due_date TEXT,
    done     INTEGER NOT NULL DEFAULT 0
);
```

### 4.3 界面设计

主窗口从上到下分为三部分：

1. **任务表单**：标题、分类、优先级、截止日期，以及添加/修改/删除/完成/清空按钮。
2. **任务表格**：显示 ID、标题、分类、优先级、截止日期和状态；选中一行会把内容填回表单。
3. **番茄钟**：进度条、倒计时数字和开始/暂停/重置按钮。

界面使用 Nimbus 外观，表格行高和字体做了简单调整，保证在普通笔记本屏幕上能看清。

### 4.4 番茄钟的线程设计

Swing 的事件处理在事件分发线程（EDT）中执行。如果在按钮事件里直接 `Thread.sleep`，界面会卡住。因此倒计时放在单独线程中：

- `running` 和 `paused` 用 `volatile` 修饰，保证线程之间能看到最新状态；
- 每秒检查一次 `paused`，没有暂停才把 `remainingSeconds` 减 1；
- 界面更新通过 `SwingUtilities.invokeLater` 放回 EDT；
- 重置或关闭窗口时，把 `running` 设为 `false` 并中断线程。

## 5. 程序实现

### 5.1 程序入口

`App` 负责初始化。它先设置 Nimbus 外观，再创建 `data` 目录和 `TaskStore`。如果启动参数包含 `--demo` 且数据库为空，就写入 6 条示例任务。

```java
TaskStore store = new TaskStore("data/studydesk.db");
if (args.length > 0 && args[0].equals("--demo") && store.findAll().isEmpty()) {
    addDemoData(store);
}
MainFrame frame = new MainFrame(store);
frame.setVisible(true);
```

### 5.2 任务读写

`TaskStore` 的每个方法都使用 try-with-resources 自动关闭连接、语句和结果集。以添加任务为例：

```java
String sql = "INSERT INTO tasks(title, category, priority, due_date, done) "
        + "VALUES(?, ?, ?, ?, ?)";

try (Connection connection = DriverManager.getConnection(url);
     PreparedStatement statement = connection.prepareStatement(sql)) {
    statement.setString(1, task.getTitle());
    statement.setString(2, task.getCategory());
    statement.setString(3, task.getPriority());
    statement.setString(4, task.getDueDate());
    statement.setInt(5, task.isDone() ? 1 : 0);
    statement.executeUpdate();
}
```

查询时按“未完成在前、截止日期靠前、ID 从大到小”排序：

```sql
SELECT id, title, category, priority, due_date, done
FROM tasks
ORDER BY done ASC, due_date ASC, id DESC
```

### 5.3 任务表格与表单

`MainFrame` 用 `DefaultTableModel` 保存表格数据，并禁止直接编辑单元格。用户选中一行时，`fillForm` 把该行内容写入文本框和下拉框；点击“修改”时再用 `selectedId` 更新对应的数据库记录。

日期只做格式检查：

```java
if (!dueDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
    showMessage("截止日期格式应为 yyyy-MM-dd，例如 2026-12-01。");
    return false;
}
```

这样实现比较简单，但只能保证“看起来像日期”，不能保证月份和天数合法。

### 5.4 番茄钟

番茄钟的总时长固定为 25 分钟。核心循环如下：

```java
while (running && remainingSeconds > 0) {
    Thread.sleep(1000);
    if (!running) {
        break;
    }
    if (!paused) {
        remainingSeconds--;
        SwingUtilities.invokeLater(() -> updateDisplay());
    }
}
```

倒计时结束后，程序把 `running` 设为 `false`，刷新界面，并弹出提示“25 分钟到了，起来活动一下吧！”。

## 6. 运行结果

### 6.1 运行环境

- Windows 10/11；
- Eclipse 2024-06；
- JDK 21（编译时使用 `--release 17`，因此代码兼容 Java 17）；
- `sqlite-jdbc-3.46.1.3.jar`。

### 6.2 启动方式

在 Eclipse 中运行 `src/studydesk/App.java`，或者在项目目录执行：

```bat
build.cmd
run.cmd -Demo
```

`run.cmd -Demo` 会打开主窗口，并在数据库为空时添加 6 条示例任务。

### 6.3 界面结果

![StudyDesk 主界面](../screenshots/01-main.png)

示例数据中共有 6 条任务，其中 3 条已完成。窗口上方是任务表单和操作按钮，中间是任务表格，下方是 25 分钟番茄钟。表格中可以看到任务标题、分类、优先级、截止日期和状态。

### 6.4 已检查的操作

- 程序可以正常启动，示例数据可以写入并显示；
- 任务表格可以显示 6 条记录，状态列正确显示“待完成/已完成”；
- 数据库文件 `data/studydesk.db` 在第一次运行后自动创建；
- 用临时数据库执行了增、查、改、切换完成状态、删除的冒烟测试，结果正常；
- 关闭窗口后进程退出，没有残留的计时线程。

添加、修改、删除和番茄钟暂停/继续等操作由界面按钮触发，代码路径与上述流程一致；本项目没有编写自动化测试，提交前建议按第 7 节的手动清单再操作一遍。

## 7. 结果分析与讨论

### 7.1 完成情况

本项目完成了任务管理的基本闭环：输入任务 → 保存到数据库 → 在表格中查看 → 修改/删除/切换完成状态。番茄钟也能独立运行，并通过单独线程避免阻塞界面。

对于 Java 课程来说，这个项目覆盖了：

- 类与对象、构造方法、封装；
- Swing 容器、布局、表格和事件监听；
- 线程的创建、暂停控制和 `invokeLater`；
- JDBC 连接、`PreparedStatement`、结果集和异常处理。

### 7.2 优点

- 结构简单，5 个类各自职责清楚，适合阅读和讲解；
- 不依赖数据库服务器，拷贝项目后就能运行；
- 数据库操作使用参数化 SQL，避免字符串拼接；
- 番茄钟把耗时操作放在后台线程，界面不会卡死。

### 7.3 不足

- 没有单元测试，回归主要靠手动操作；
- 日期只检查格式，不检查真实日期；
- 番茄钟固定 25 分钟，不能自定义，也没有长休息；
- 没有搜索、筛选、统计和导出；
- 每次数据库操作都新建连接，数据量大时效率不高；
- 界面比较朴素，表格完成状态没有颜色区分。

### 7.4 可以继续改进的方向

1. 增加日期合法性校验和任务搜索；
2. 允许自定义专注/休息时长，并记录每次专注；
3. 增加按天统计的柱状图；
4. 把数据库连接改为复用，或使用连接池；
5. 增加 JUnit 测试，覆盖 `TaskStore` 和日期校验。

## 8. 参考文献

1. Cirillo, F. *The Pomodoro Technique*. 2006.
2. Oracle. *Java SE 17 API Specification*. <https://docs.oracle.com/en/java/javase/17/docs/api/>
3. Oracle. *Trail: Creating a GUI With Swing*. <https://docs.oracle.com/javase/tutorial/uiswing/>
4. SQLite. *SQLite Documentation*. <https://www.sqlite.org/docs.html>
5. xerial. *sqlite-jdbc*. <https://github.com/xerial/sqlite-jdbc>
6. Horstmann, C. S. *Core Java, Volume I—Fundamentals* (11th ed.). Pearson, 2018.
7. 황기태, 김효수. *명품 Java Programming*. 생능출판사.

## 9. 附录

### 9.1 源代码文件

| 文件 | 说明 |
| --- | --- |
| `src/studydesk/App.java` | 入口、外观、数据库初始化、示例数据 |
| `src/studydesk/Task.java` | 任务数据类 |
| `src/studydesk/TaskStore.java` | SQLite 增删改查 |
| `src/studydesk/MainFrame.java` | 主窗口和事件处理 |
| `src/studydesk/PomodoroPanel.java` | 番茄钟 |

### 9.2 手动检查清单

- [ ] 启动程序，窗口正常显示；
- [ ] 添加一条任务，表格出现新行；
- [ ] 选中任务并修改标题，表格同步更新；
- [ ] 切换完成状态，状态列变化；
- [ ] 删除任务，确认后从表格消失；
- [ ] 点击番茄钟“开始”，数字每秒减少；
- [ ] 点击“暂停”，数字停止；点击“继续”，继续减少；
- [ ] 关闭程序，重新打开后任务仍然存在。

### 9.3 第三方说明

`lib/sqlite-jdbc-3.46.1.3.jar` 来自 xerial/sqlite-jdbc，使用 Apache License 2.0；项目未修改其源代码。SQLite 本身为 Public Domain。其余 Java 代码和本文档为本项目内容。

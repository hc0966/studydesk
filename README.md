# StudyDesk

一个用 Java Swing 写成的个人学习任务与番茄钟小工具。它把「待办任务」和「25 分钟专注计时」放在同一个窗口里，数据保存在本机的 SQLite 文件中，不需要数据库服务器，也不需要联网。

这是 Java 程序设计课程的期末个人项目，代码规模较小，适合作为 Java 入门后的综合练习。

![StudyDesk 主界面](screenshots/01-main.png)

## 功能

- 添加任务：填写标题、分类、优先级和截止日期。
- 修改任务：在表格中选中一行，修改后点击「修改」。
- 删除任务：选中一行后删除，删除前会弹出确认框。
- 完成 / 取消完成：切换任务的完成状态。
- 任务列表：显示 ID、标题、分类、优先级、截止日期和状态。
- 番茄钟：固定 25 分钟倒计时，支持开始、暂停、继续和重置。
- 本地保存：任务写入 `data/studydesk.db`，关闭程序后不会丢失。

## 技术栈

| 部分 | 使用的内容 |
| --- | --- |
| 语言 | Java 17 |
| 界面 | Java Swing（JFrame、JTable、JPanel、JProgressBar 等） |
| 数据 | SQLite + JDBC（`sqlite-jdbc`） |
| 构建 | Eclipse 项目 + Windows 批处理/PowerShell 脚本 |
| 测试 | 手动测试（本项目没有引入单元测试框架） |

## 运行环境

- JDK 17 或更高版本。
- 不需要安装 SQLite，驱动 jar 已经放在 `lib/` 中。
- 推荐使用 Eclipse 2024-06 或更高版本。

## 快速开始

### 方式一：Eclipse

1. 打开 Eclipse。
2. 选择 `File > Import > General > Existing Projects into Workspace`。
3. 选择本项目文件夹 `studydesk`。
4. 确认项目使用 JDK 17+。
5. 右键 `src/studydesk/App.java`，选择 `Run As > Java Application`。

### 方式二：命令行

先设置 `JAVA_HOME`，然后执行：

```bat
build.cmd
run.cmd
```

带示例数据启动：

```bat
run.cmd -Demo
```

`run.cmd -Demo` 只在数据库为空时添加 6 条示例任务，不会重复添加。

如果使用 PowerShell，也可以直接运行：

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\build.ps1
.\run.ps1 -Demo
```

> 本项目自带 `build.cmd` / `run.cmd`，它们会调用同目录下的 `.ps1` 脚本。若系统禁止执行 PowerShell 脚本，请使用 `.cmd` 版本。

## 使用说明

1. 在顶部输入任务标题，选择优先级，填写截止日期（格式 `yyyy-MM-dd`，可以留空）。
2. 点击「添加」，任务会出现在下面的表格中。
3. 选中表格中的任务，可以修改、删除或切换完成状态。
4. 在窗口下方的番茄钟中点击「开始」，倒计时 25 分钟；需要暂停时点击「暂停」，继续时点击「继续」。
5. 关闭窗口时程序会停止计时线程。

## 项目结构

```text
studydesk/
├─ src/studydesk/
│  ├─ App.java            程序入口，创建窗口和数据库
│  ├─ MainFrame.java      主窗口：任务表格、表单和按钮
│  ├─ PomodoroPanel.java  25 分钟番茄钟
│  ├─ Task.java           任务数据类
│  └─ TaskStore.java      SQLite 读写
├─ lib/
│  └─ sqlite-jdbc-3.46.1.3.jar
├─ sql/schema.sql         建表语句
├─ data/                  运行时数据库目录
├─ screenshots/           界面截图
├─ docs/REPORT.md         项目报告
├─ build.ps1 / build.cmd  编译
├─ run.ps1 / run.cmd      运行
├─ .classpath / .project  Eclipse 项目配置
└─ README.md
```

## 数据库

数据库文件默认是 `data/studydesk.db`，第一次运行自动创建。表结构如下：

```sql
CREATE TABLE tasks (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    title    TEXT NOT NULL,
    category TEXT,
    priority TEXT,
    due_date TEXT,
    done     INTEGER NOT NULL DEFAULT 0
);
```

`done` 用 0/1 表示「待完成 / 已完成」。完整的建表语句在 `sql/schema.sql` 中。

## 已知限制

- 只支持一个本地用户，没有登录和多设备同步。
- 番茄钟固定 25 分钟，暂时不能自定义时长。
- 没有统计图表、搜索和筛选功能。
- 截止日期只检查格式，不检查日期是否真实存在（例如 `2026-13-01` 也能保存）。
- 没有自动化测试，主要依靠手动操作验证。

这些限制也是后续可以继续改进的方向。

## 文档

- [项目报告](docs/REPORT.md)：选题理由、需求、设计、实现和结果分析。

## 第三方组件

- [xerial/sqlite-jdbc](https://github.com/xerial/sqlite-jdbc) 3.46.1.3，Apache License 2.0。
- SQLite 本身为 Public Domain。

`lib/sqlite-jdbc-3.46.1.3.jar` 是第三方依赖，未修改其源代码。其余 Java 源代码为本项目代码。

## 许可证

MIT License，详见 [LICENSE](LICENSE)。

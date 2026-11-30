package com.studydesk;

import com.studydesk.db.FocusSessionDao;
import com.studydesk.db.TaskDao;
import com.studydesk.model.FocusSession;
import com.studydesk.model.Priority;
import com.studydesk.model.Task;
import com.studydesk.service.TaskService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Optional demo data, enabled with {@code --demo}. It only runs when the task
 * table is empty, so it never overwrites real user data.
 */
public final class DemoData {
    private DemoData() {
    }

    /**
     * Seeds seven tasks and seven days of focus sessions for screenshots and
     * first-run demonstrations.
     *
     * @return true when data was inserted, false when the database was not empty
     */
    public static boolean seed(TaskService taskService, TaskDao taskDao,
                               FocusSessionDao sessionDao) {
        if (taskService.countAll() > 0) {
            return false;
        }

        Task collections = taskService.add(new Task(
                "复习 Java 集合框架",
                "整理 List、Set、Map 的常用实现与时间复杂度，完成课后选择题。",
                "课程学习", Priority.HIGH, LocalDate.now().plusDays(1)));
        Task swing = taskService.add(new Task(
                "完成 Week11 Swing 练习",
                "实现一个带菜单、表格和事件处理的窗口程序，并截图提交。",
                "课程作业", Priority.HIGH, LocalDate.now().plusDays(2)));
        Task reading = taskService.add(new Task(
                "阅读《Effective Java》第 3 章",
                "重点阅读 equals、hashCode 与不可变对象的条目。",
                "阅读", Priority.MEDIUM, LocalDate.now().plusDays(5)));
        Task jdbcNotes = taskService.add(new Task(
                "整理 JDBC 与 SQLite 笔记",
                "记录 DriverManager、PreparedStatement 和事务的基本用法。",
                "课程学习", Priority.MEDIUM, LocalDate.now().minusDays(1)));
        Task running = taskService.add(new Task(
                "跑步 3 公里",
                "晚饭后休息半小时再出门，保持每周三次。",
                "生活", Priority.LOW, LocalDate.now()));
        Task exam = taskService.add(new Task(
                "准备 Java 期末考试",
                "按章节梳理 GUI、多线程、I/O 与 JDBC 的重点。",
                "考试", Priority.HIGH, LocalDate.now().plusDays(14)));
        Task weeklyNotes = taskService.add(new Task(
                "整理本周课堂笔记",
                "把 Week09 到 Week12 的示例代码归档到课程文件夹。",
                "课程学习", Priority.LOW, LocalDate.now().plusDays(3)));

        taskService.toggleDone(swing.getId());
        taskService.toggleDone(weeklyNotes.getId());
        taskDao.markDone(jdbcNotes.getId(), LocalDateTime.now()
                .minusDays(2).withHour(18).withMinute(20).withSecond(0).withNano(0));

        List<Task> tasks = taskService.getAll();
        Integer firstTaskId = tasks.isEmpty() ? null : tasks.get(0).getId();
        int[] minutes = {45, 25, 50, 30, 60, 40, 25};
        for (int day = 6; day >= 0; day--) {
            int duration = minutes[6 - day];
            LocalDateTime endedAt = LocalDateTime.now()
                    .minusDays(day)
                    .withHour(20)
                    .withMinute(10)
                    .withSecond(0)
                    .withNano(0);
            sessionDao.insert(new FocusSession(
                    firstTaskId,
                    endedAt.minusMinutes(duration),
                    endedAt,
                    duration));
        }
        return true;
    }
}

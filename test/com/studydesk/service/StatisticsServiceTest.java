package com.studydesk.service;

import com.studydesk.db.Database;
import com.studydesk.db.FocusSessionDao;
import com.studydesk.db.TaskDao;
import com.studydesk.model.DailyStat;
import com.studydesk.model.FocusSession;
import com.studydesk.model.Priority;
import com.studydesk.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatisticsServiceTest {
    @TempDir
    Path tempDir;

    private TaskDao taskDao;
    private FocusSessionDao sessionDao;
    private TaskService taskService;
    private StatisticsService statistics;

    @BeforeEach
    void setUp() {
        Database database = Database.forFile(tempDir.resolve("stats.db"));
        database.initialize();
        taskDao = new TaskDao(database);
        sessionDao = new FocusSessionDao(database);
        taskService = new TaskService(taskDao);
        statistics = new StatisticsService(taskDao, sessionDao);
    }

    @Test
    void recentDaysReturnsSevenOrderedEntries() {
        List<DailyStat> stats = statistics.recentDays(7);
        assertEquals(7, stats.size());
        assertEquals(LocalDate.now(), stats.get(6).getDate());
        assertEquals(LocalDate.now().minusDays(6), stats.get(0).getDate());
    }

    @Test
    void countsCompletedTasksAndFocusMinutesByDay() {
        Task task = taskService.add(new Task("任务", "", "课程",
                Priority.MEDIUM, null));
        LocalDate twoDaysAgo = LocalDate.now().minusDays(2);
        taskDao.markDone(task.getId(), twoDaysAgo.atTime(18, 0));

        LocalDateTime end = twoDaysAgo.atTime(20, 0);
        sessionDao.insert(new FocusSession(task.getId(),
                end.minusMinutes(50), end, 50));

        DailyStat stat = statistics.recentDays(7).get(4);
        assertEquals(twoDaysAgo, stat.getDate());
        assertEquals(1, stat.getCompletedTasks());
        assertEquals(50, stat.getFocusMinutes());
    }

    @Test
    void todayValuesAndRecordFocusSession() {
        Task task = taskService.add(new Task("今日任务", "", "课程",
                Priority.HIGH, null));
        taskService.toggleDone(task.getId());

        assertEquals(1, statistics.todayCompleted());
        assertEquals(0, statistics.todayFocusMinutes());

        statistics.recordFocusSession(task.getId(), 30);
        assertEquals(30, statistics.todayFocusMinutes());
        assertEquals(30, statistics.totalFocusMinutes(7));
    }

    @Test
    void currentStreakCountsConsecutiveActiveDays() {
        for (int daysAgo = 0; daysAgo < 3; daysAgo++) {
            LocalDateTime end = LocalDateTime.now().minusDays(daysAgo)
                    .withHour(20).withMinute(0).withSecond(0).withNano(0);
            sessionDao.insert(new FocusSession(null,
                    end.minusMinutes(25), end, 25));
        }
        assertEquals(3, statistics.currentStreak());
    }

    @Test
    void completionRateHandlesEmptyDatabase() {
        assertEquals(0.0, statistics.completionRate(), 0.001);
        assertEquals(0, statistics.totalTasks());
        assertTrue(statistics.recentDays(0).size() == 1);
    }
}

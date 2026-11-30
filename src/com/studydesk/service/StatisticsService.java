package com.studydesk.service;

import com.studydesk.db.FocusSessionDao;
import com.studydesk.db.TaskDao;
import com.studydesk.model.DailyStat;
import com.studydesk.model.FocusSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Combines task completion data and focus-session data into the numbers shown
 * on the statistics tab.
 */
public class StatisticsService {
    private final TaskDao taskDao;
    private final FocusSessionDao sessionDao;

    public StatisticsService(TaskDao taskDao, FocusSessionDao sessionDao) {
        this.taskDao = taskDao;
        this.sessionDao = sessionDao;
    }

    /**
     * Returns one entry per day, oldest first, ending today.
     */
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

    public int todayCompleted() {
        return taskDao.countCompletedOn(LocalDate.now());
    }

    public int todayFocusMinutes() {
        return sessionDao.minutesOn(LocalDate.now());
    }

    public int totalTasks() {
        return taskDao.countAll();
    }

    public int completedTasks() {
        return taskDao.countDone();
    }

    public double completionRate() {
        int total = totalTasks();
        return total == 0 ? 0.0 : completedTasks() * 100.0 / total;
    }

    /**
     * Consecutive days (ending today) with at least one completed task or one
     * focus session. A day with no activity breaks the streak.
     */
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

    /**
     * Persists a completed focus interval. The start time is derived from the
     * planned duration so that a 25-minute Pomodoro is stored consistently.
     */
    public FocusSession recordFocusSession(Integer taskId, int minutes) {
        LocalDateTime endedAt = LocalDateTime.now();
        FocusSession session = new FocusSession(
                taskId,
                endedAt.minusMinutes(minutes),
                endedAt,
                minutes
        );
        return sessionDao.insert(session);
    }

    public int totalFocusMinutes(int days) {
        int total = 0;
        for (DailyStat stat : recentDays(days)) {
            total += stat.getFocusMinutes();
        }
        return total;
    }
}

package com.studydesk.model;

import java.time.LocalDate;

/**
 * Aggregated numbers for one calendar day, used by the statistics tab.
 */
public class DailyStat {
    private final LocalDate date;
    private final int completedTasks;
    private final int focusMinutes;

    public DailyStat(LocalDate date, int completedTasks, int focusMinutes) {
        this.date = date;
        this.completedTasks = completedTasks;
        this.focusMinutes = focusMinutes;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    public int getFocusMinutes() {
        return focusMinutes;
    }
}

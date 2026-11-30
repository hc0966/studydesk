package com.studydesk.model;

import java.time.LocalDateTime;

/**
 * One completed focus (or break) interval. Only focus sessions are recorded
 * by the UI, but the mode column keeps the schema future-proof.
 */
public class FocusSession {
    public static final String MODE_FOCUS = "FOCUS";
    public static final String MODE_BREAK = "BREAK";

    private int id;
    private Integer taskId;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private int minutes;
    private String mode;

    public FocusSession(Integer taskId, LocalDateTime startedAt,
                        LocalDateTime endedAt, int minutes) {
        this(0, taskId, startedAt, endedAt, minutes, MODE_FOCUS);
    }

    public FocusSession(int id, Integer taskId, LocalDateTime startedAt,
                        LocalDateTime endedAt, int minutes, String mode) {
        this.id = id;
        this.taskId = taskId;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.minutes = minutes;
        this.mode = mode;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(LocalDateTime endedAt) {
        this.endedAt = endedAt;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public boolean isFocus() {
        return MODE_FOCUS.equals(mode);
    }
}

package com.studydesk.model;

/**
 * Lifecycle state of a study task.
 */
public enum TaskStatus {
    TODO("待完成"),
    DONE("已完成");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static TaskStatus fromDatabase(String value) {
        if (value == null) {
            return TODO;
        }
        try {
            return TaskStatus.valueOf(value);
        } catch (IllegalArgumentException ex) {
            return TODO;
        }
    }

    @Override
    public String toString() {
        return label;
    }
}

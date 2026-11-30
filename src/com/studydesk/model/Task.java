package com.studydesk.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * A single study task (a row in the {@code tasks} table).
 */
public class Task {
    private int id;
    private String title;
    private String description;
    private String category;
    private Priority priority;
    private LocalDate dueDate;
    private TaskStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    /**
     * Creates a new, not-yet-persisted task.
     */
    public Task(String title, String description, String category,
                Priority priority, LocalDate dueDate) {
        this(0, title, description, category, priority, dueDate,
                TaskStatus.TODO, LocalDateTime.now(), null);
    }

    /**
     * Full constructor used by the DAO when reading rows.
     */
    public Task(int id, String title, String description, String category,
                Priority priority, LocalDate dueDate, TaskStatus status,
                LocalDateTime createdAt, LocalDateTime completedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.dueDate = dueDate;
        this.status = status;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    public boolean isOverdue() {
        return status == TaskStatus.TODO
                && dueDate != null
                && dueDate.isBefore(LocalDate.now());
    }

    /**
     * Marks the task as completed and records the completion timestamp.
     */
    public void markDone() {
        this.status = TaskStatus.DONE;
        this.completedAt = LocalDateTime.now();
    }

    /**
     * Reopens a completed task.
     */
    public void reopen() {
        this.status = TaskStatus.TODO;
        this.completedAt = null;
    }

    @Override
    public String toString() {
        return title;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Task)) {
            return false;
        }
        Task task = (Task) other;
        return id == task.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

package com.studydesk.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskTest {
    @Test
    void newTaskStartsAsTodoWithCreationTime() {
        Task task = new Task("复习 Java", "集合框架", "课程",
                Priority.HIGH, LocalDate.now().plusDays(1));
        assertEquals(0, task.getId());
        assertEquals(TaskStatus.TODO, task.getStatus());
        assertNotNull(task.getCreatedAt());
        assertFalse(task.isDone());
        assertFalse(task.isOverdue());
    }

    @Test
    void overdueOnlyAppliesToOpenTasks() {
        Task task = new Task("过期任务", "", "课程",
                Priority.MEDIUM, LocalDate.now().minusDays(1));
        assertTrue(task.isOverdue());
        task.markDone();
        assertFalse(task.isOverdue());
        assertNotNull(task.getCompletedAt());
    }

    @Test
    void markDoneAndReopenKeepStateConsistent() {
        Task task = new Task("任务", "", "课程", Priority.LOW, null);
        task.markDone();
        assertTrue(task.isDone());
        assertEquals(TaskStatus.DONE, task.getStatus());
        assertNotNull(task.getCompletedAt());
        task.reopen();
        assertFalse(task.isDone());
        assertEquals(TaskStatus.TODO, task.getStatus());
        assertNull(task.getCompletedAt());
    }

    @Test
    void equalityUsesDatabaseId() {
        Task first = new Task(1, "A", "", "课程", Priority.LOW, null,
                TaskStatus.TODO, null, null);
        Task second = new Task(1, "B", "", "生活", Priority.HIGH, null,
                TaskStatus.DONE, null, null);
        Task third = new Task(2, "A", "", "课程", Priority.LOW, null,
                TaskStatus.TODO, null, null);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertFalse(first.equals(third));
    }
}

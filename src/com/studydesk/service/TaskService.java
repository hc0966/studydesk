package com.studydesk.service;

import com.studydesk.db.TaskDao;
import com.studydesk.model.Priority;
import com.studydesk.model.Task;
import com.studydesk.model.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Application-level task rules: validation, normalisation, filtering and
 * completion bookkeeping. The UI never talks to the DAO directly.
 */
public class TaskService {
    private final TaskDao taskDao;

    public TaskService(TaskDao taskDao) {
        this.taskDao = taskDao;
    }

    public List<Task> getAll() {
        return taskDao.findAll();
    }

    public Task findById(int id) {
        return taskDao.findById(id);
    }

    public Task add(Task task) {
        normalise(task);
        task.setStatus(TaskStatus.TODO);
        task.setCompletedAt(null);
        if (task.getCreatedAt() == null) {
            task.setCreatedAt(LocalDateTime.now());
        }
        return taskDao.insert(task);
    }

    public void update(Task task) {
        normalise(task);
        taskDao.update(task);
    }

    public void delete(int id) {
        taskDao.delete(id);
    }

    /**
     * Toggles TODO/DONE and keeps completed_at consistent.
     */
    public void toggleDone(int id) {
        Task task = taskDao.findById(id);
        if (task == null) {
            return;
        }
        if (task.isDone()) {
            taskDao.markTodo(id);
        } else {
            taskDao.markDone(id, LocalDateTime.now());
        }
    }

    /**
     * In-memory filtering is sufficient for a personal task list and keeps the
     * DAO simple. All text matching is case-insensitive.
     */
    public List<Task> filter(List<Task> source, String keyword,
                             TaskStatus status, Priority priority) {
        String needle = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        List<Task> result = new ArrayList<>();
        for (Task task : source) {
            if (status != null && task.getStatus() != status) {
                continue;
            }
            if (priority != null && task.getPriority() != priority) {
                continue;
            }
            if (!needle.isEmpty()) {
                String haystack = (nullToEmpty(task.getTitle()) + " "
                        + nullToEmpty(task.getDescription()) + " "
                        + nullToEmpty(task.getCategory())).toLowerCase(Locale.ROOT);
                if (!haystack.contains(needle)) {
                    continue;
                }
            }
            result.add(task);
        }
        return result;
    }

    public List<String> categories() {
        Set<String> categories = new LinkedHashSet<>();
        for (Task task : taskDao.findAll()) {
            String category = task.getCategory();
            if (category != null && !category.isBlank()) {
                categories.add(category);
            }
        }
        return new ArrayList<>(categories);
    }

    public int countAll() {
        return taskDao.countAll();
    }

    public int countDone() {
        return taskDao.countDone();
    }

    public double completionRate() {
        int total = countAll();
        return total == 0 ? 0.0 : (countDone() * 100.0 / total);
    }

    public boolean isOverdue(Task task) {
        return task != null && task.getStatus() == TaskStatus.TODO
                && task.getDueDate() != null
                && task.getDueDate().isBefore(LocalDate.now());
    }

    private void normalise(Task task) {
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("任务标题不能为空");
        }
        task.setTitle(task.getTitle().trim());
        task.setDescription(task.getDescription() == null ? "" : task.getDescription().trim());
        task.setCategory(task.getCategory() == null || task.getCategory().trim().isEmpty()
                ? "未分类" : task.getCategory().trim());
        if (task.getPriority() == null) {
            task.setPriority(Priority.MEDIUM);
        }
        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.TODO);
        }
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}

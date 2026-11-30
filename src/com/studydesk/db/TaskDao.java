package com.studydesk.db;

import com.studydesk.model.Priority;
import com.studydesk.model.Task;
import com.studydesk.model.TaskStatus;
import com.studydesk.util.DateUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * SQL access for the {@code tasks} table. All SQL is parameterised.
 */
public class TaskDao {
    private static final String COLUMNS =
            "id, title, description, category, priority, due_date, status, created_at, completed_at";

    private final Database database;

    public TaskDao(Database database) {
        this.database = database;
    }

    public List<Task> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM tasks "
                + "ORDER BY CASE status WHEN 'TODO' THEN 0 ELSE 1 END, "
                + "CASE WHEN due_date IS NULL THEN 1 ELSE 0 END, "
                + "due_date ASC, "
                + "CASE priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 ELSE 2 END, "
                + "id DESC";
        List<Task> tasks = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                tasks.add(map(resultSet));
            }
        } catch (SQLException ex) {
            throw new DataAccessException("读取任务列表失败", ex);
        }
        return tasks;
    }

    public Task findById(int id) {
        String sql = "SELECT " + COLUMNS + " FROM tasks WHERE id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? map(resultSet) : null;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("读取任务失败", ex);
        }
    }

    public Task insert(Task task) {
        String sql = "INSERT INTO tasks(title, description, category, priority, due_date, "
                + "status, created_at, completed_at) VALUES(?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setString(3, task.getCategory());
            statement.setString(4, task.getPriority().name());
            setNullableString(statement, 5, DateUtils.formatDate(task.getDueDate()));
            statement.setString(6, task.getStatus().name());
            statement.setString(7, DateUtils.formatDateTime(task.getCreatedAt()));
            setNullableString(statement, 8, DateUtils.formatDateTime(task.getCompletedAt()));
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    task.setId(keys.getInt(1));
                }
            }
            return task;
        } catch (SQLException ex) {
            throw new DataAccessException("新增任务失败", ex);
        }
    }

    public void update(Task task) {
        String sql = "UPDATE tasks SET title = ?, description = ?, category = ?, priority = ?, "
                + "due_date = ?, status = ?, created_at = ?, completed_at = ? WHERE id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setString(3, task.getCategory());
            statement.setString(4, task.getPriority().name());
            setNullableString(statement, 5, DateUtils.formatDate(task.getDueDate()));
            statement.setString(6, task.getStatus().name());
            statement.setString(7, DateUtils.formatDateTime(task.getCreatedAt()));
            setNullableString(statement, 8, DateUtils.formatDateTime(task.getCompletedAt()));
            statement.setInt(9, task.getId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("更新任务失败", ex);
        }
    }

    public void delete(int id) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM tasks WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("删除任务失败", ex);
        }
    }

    public void markDone(int id, LocalDateTime completedAt) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE tasks SET status = 'DONE', completed_at = ? WHERE id = ?")) {
            statement.setString(1, DateUtils.formatDateTime(completedAt));
            statement.setInt(2, id);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("标记任务完成失败", ex);
        }
    }

    public void markTodo(int id) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE tasks SET status = 'TODO', completed_at = NULL WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("恢复任务失败", ex);
        }
    }

    public int countAll() {
        return count("SELECT COUNT(*) FROM tasks");
    }

    public int countDone() {
        return count("SELECT COUNT(*) FROM tasks WHERE status = 'DONE'");
    }

    /**
     * Counts tasks completed on a given local date. completed_at is stored as
     * ISO text, so substr(..., 1, 10) is a reliable date key in SQLite.
     */
    public int countCompletedOn(LocalDate date) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE status = 'DONE' "
                + "AND completed_at IS NOT NULL AND substr(completed_at, 1, 10) = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, DateUtils.formatDate(date));
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("统计完成任务失败", ex);
        }
    }

    private int count(String sql) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? resultSet.getInt(1) : 0;
        } catch (SQLException ex) {
            throw new DataAccessException("统计任务失败", ex);
        }
    }

    private Task map(ResultSet resultSet) throws SQLException {
        LocalDate dueDate = null;
        String dueText = resultSet.getString("due_date");
        if (dueText != null && !dueText.isBlank()) {
            dueDate = DateUtils.parseDate(dueText);
        }
        String completedText = resultSet.getString("completed_at");
        LocalDateTime completedAt = completedText == null || completedText.isBlank()
                ? null : DateUtils.parseDateTime(completedText);

        return new Task(
                resultSet.getInt("id"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                resultSet.getString("category"),
                Priority.fromDatabase(resultSet.getString("priority")),
                dueDate,
                TaskStatus.fromDatabase(resultSet.getString("status")),
                DateUtils.parseDateTime(resultSet.getString("created_at")),
                completedAt
        );
    }

    private void setNullableString(PreparedStatement statement, int index, String value)
            throws SQLException {
        if (value == null || value.isBlank()) {
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index, value);
        }
    }
}

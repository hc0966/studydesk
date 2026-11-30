package com.studydesk.db;

import com.studydesk.model.FocusSession;
import com.studydesk.util.DateUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * SQL access for completed Pomodoro sessions.
 */
public class FocusSessionDao {
    private final Database database;

    public FocusSessionDao(Database database) {
        this.database = database;
    }

    public FocusSession insert(FocusSession session) {
        String sql = "INSERT INTO focus_sessions(task_id, started_at, ended_at, minutes, mode) "
                + "VALUES(?, ?, ?, ?, ?)";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            if (session.getTaskId() == null) {
                statement.setNull(1, Types.INTEGER);
            } else {
                statement.setInt(1, session.getTaskId());
            }
            statement.setString(2, DateUtils.formatDateTime(session.getStartedAt()));
            statement.setString(3, DateUtils.formatDateTime(session.getEndedAt()));
            statement.setInt(4, session.getMinutes());
            statement.setString(5, session.getMode());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    session.setId(keys.getInt(1));
                }
            }
            return session;
        } catch (SQLException ex) {
            throw new DataAccessException("保存专注记录失败", ex);
        }
    }

    /**
     * Total focus minutes on one local date (breaks are excluded).
     */
    public int minutesOn(LocalDate date) {
        String sql = "SELECT COALESCE(SUM(minutes), 0) FROM focus_sessions "
                + "WHERE mode = 'FOCUS' AND substr(started_at, 1, 10) = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, DateUtils.formatDate(date));
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("统计专注时长失败", ex);
        }
    }

    public List<FocusSession> findRecent(int limit) {
        String sql = "SELECT id, task_id, started_at, ended_at, minutes, mode "
                + "FROM focus_sessions ORDER BY started_at DESC LIMIT ?";
        List<FocusSession> sessions = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, Math.max(1, limit));
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    sessions.add(map(resultSet));
                }
            }
        } catch (SQLException ex) {
            throw new DataAccessException("读取专注记录失败", ex);
        }
        return sessions;
    }

    public List<FocusSession> findAll() {
        String sql = "SELECT id, task_id, started_at, ended_at, minutes, mode "
                + "FROM focus_sessions ORDER BY started_at ASC";
        List<FocusSession> sessions = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                sessions.add(map(resultSet));
            }
        } catch (SQLException ex) {
            throw new DataAccessException("读取专注记录失败", ex);
        }
        return sessions;
    }

    private FocusSession map(ResultSet resultSet) throws SQLException {
        int rawTaskId = resultSet.getInt("task_id");
        Integer taskId = resultSet.wasNull() ? null : rawTaskId;
        return new FocusSession(
                resultSet.getInt("id"),
                taskId,
                DateUtils.parseDateTime(resultSet.getString("started_at")),
                DateUtils.parseDateTime(resultSet.getString("ended_at")),
                resultSet.getInt("minutes"),
                resultSet.getString("mode")
        );
    }
}

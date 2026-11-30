package com.studydesk.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates and owns the SQLite connection settings.
 *
 * <p>StudyDesk uses a file-based SQLite database, so no database server has to
 * be installed. Each DAO method opens a short-lived connection; this keeps the
 * application simple and avoids sharing a JDBC connection between Swing
 * threads.</p>
 */
public class Database {
    private final String jdbcUrl;

    public Database(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    /**
     * Creates a database backed by the given file. Parent directories are
     * created automatically.
     */
    public static Database forFile(Path dbFile) {
        Path absolute = dbFile.toAbsolutePath().normalize();
        Path parent = absolute.getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException ex) {
                throw new DataAccessException("无法创建数据目录: " + parent, ex);
            }
        }
        return new Database("jdbc:sqlite:" + absolute);
    }

    /**
     * Default location used by the application: ./data/studydesk.db
     */
    public static Database forDefaultFile() {
        return forFile(Paths.get(System.getProperty("user.dir"), "data", "studydesk.db"));
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(jdbcUrl);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    /**
     * Creates all tables and indexes if they do not exist yet.
     */
    public void initialize() {
        String tasksTable = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    title         TEXT    NOT NULL,
                    description   TEXT    NOT NULL DEFAULT '',
                    category      TEXT    NOT NULL DEFAULT '未分类',
                    priority      TEXT    NOT NULL DEFAULT 'MEDIUM'
                                          CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
                    due_date      TEXT,
                    status        TEXT    NOT NULL DEFAULT 'TODO'
                                          CHECK (status IN ('TODO', 'DONE')),
                    created_at    TEXT    NOT NULL,
                    completed_at  TEXT
                )
                """;
        String sessionsTable = """
                CREATE TABLE IF NOT EXISTS focus_sessions (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    task_id     INTEGER,
                    started_at  TEXT    NOT NULL,
                    ended_at    TEXT    NOT NULL,
                    minutes     INTEGER NOT NULL CHECK (minutes > 0),
                    mode        TEXT    NOT NULL DEFAULT 'FOCUS'
                                        CHECK (mode IN ('FOCUS', 'BREAK')),
                    FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE SET NULL
                )
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(tasksTable);
            statement.executeUpdate(sessionsTable);
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_tasks_status ON tasks(status)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_tasks_due_date ON tasks(due_date)");
            statement.executeUpdate(
                    "CREATE INDEX IF NOT EXISTS idx_sessions_started_at ON focus_sessions(started_at)");
        } catch (SQLException ex) {
            throw new DataAccessException("初始化数据库失败", ex);
        }
    }
}

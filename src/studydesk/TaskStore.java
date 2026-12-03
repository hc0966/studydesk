package studydesk;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * 用 JDBC 读写 SQLite 数据库。
 * 数据库文件默认是 data/studydesk.db。
 */
public class TaskStore {

    private final String url;

    public TaskStore(String databaseFile) {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("找不到 SQLite 驱动，请检查 lib 目录。", e);
        }
        this.url = "jdbc:sqlite:" + databaseFile;
        createTable();
    }

    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS tasks ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT NOT NULL, "
                + "category TEXT, "
                + "priority TEXT, "
                + "due_date TEXT, "
                + "done INTEGER NOT NULL DEFAULT 0"
                + ")";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("创建数据表失败。", e);
        }
    }

    public ArrayList<Task> findAll() {
        ArrayList<Task> tasks = new ArrayList<Task>();
        String sql = "SELECT id, title, category, priority, due_date, done "
                + "FROM tasks ORDER BY done ASC, due_date ASC, id DESC";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                Task task = new Task(
                        result.getInt("id"),
                        result.getString("title"),
                        result.getString("category"),
                        result.getString("priority"),
                        result.getString("due_date"),
                        result.getInt("done") == 1
                );
                tasks.add(task);
            }
        } catch (SQLException e) {
            throw new RuntimeException("读取任务失败。", e);
        }
        return tasks;
    }

    public void add(Task task) {
        String sql = "INSERT INTO tasks(title, category, priority, due_date, done) "
                + "VALUES(?, ?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, task.getTitle());
            statement.setString(2, task.getCategory());
            statement.setString(3, task.getPriority());
            statement.setString(4, task.getDueDate());
            statement.setInt(5, task.isDone() ? 1 : 0);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("添加任务失败。", e);
        }
    }

    public void update(Task task) {
        String sql = "UPDATE tasks SET title = ?, category = ?, priority = ?, "
                + "due_date = ?, done = ? WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, task.getTitle());
            statement.setString(2, task.getCategory());
            statement.setString(3, task.getPriority());
            statement.setString(4, task.getDueDate());
            statement.setInt(5, task.isDone() ? 1 : 0);
            statement.setInt(6, task.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("修改任务失败。", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除任务失败。", e);
        }
    }

    public void setDone(int id, boolean done) {
        String sql = "UPDATE tasks SET done = ? WHERE id = ?";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, done ? 1 : 0);
            statement.setInt(2, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新任务状态失败。", e);
        }
    }
}

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Database {
    private static final String JDBC_URL = "jdbc:sqlite:tasks.db";
    
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC driver not found", e);
        }
    }

    public static void initialize() {
        try (Connection connection = DriverManager.getConnection(JDBC_URL)) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS tasks (" +
                                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                "title TEXT NOT NULL," +
                                "description TEXT," +
                                "completed INTEGER NOT NULL DEFAULT 0" +
                                ")");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error initializing database", e);
        }
    }

    public static Task insertTask(Task task) {
        String sql = "INSERT INTO tasks(title, description, completed) VALUES(?,?,?)";
        try (Connection connection = DriverManager.getConnection(JDBC_URL);
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setInt(3, task.isCompleted() ? 1 : 0);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    task.setId(keys.getInt(1));
                }
            }
            return task;
        } catch (SQLException e) {
            throw new RuntimeException("Error inserting task", e);
        }
    }

    public static List<Task> getAllTasks() {
        String sql = "SELECT id, title, description, completed FROM tasks ORDER BY id DESC";
        List<Task> tasks = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(JDBC_URL);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Task task = new Task(
                        resultSet.getInt("id"),
                        resultSet.getString("title"),
                        resultSet.getString("description"),
                        resultSet.getInt("completed") == 1
                );
                tasks.add(task);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching tasks", e);
        }
        return tasks;
    }

    public static void updateTask(Task task) {
        if (task.getId() == null) return;
        String sql = "UPDATE tasks SET title = ?, description = ?, completed = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(JDBC_URL);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setInt(3, task.isCompleted() ? 1 : 0);
            statement.setInt(4, task.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating task", e);
        }
    }

    public static void deleteTask(int id) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(JDBC_URL);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting task", e);
        }
    }
}


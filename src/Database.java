import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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
                // Crear tabla con estructura completa si no existe
                statement.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS tasks (" +
                                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                "title TEXT NOT NULL," +
                                "description TEXT," +
                                "completed INTEGER NOT NULL DEFAULT 0," +
                                "category TEXT DEFAULT 'General'," +
                                "created_date TEXT DEFAULT (datetime('now', 'localtime'))" +
                                ")");
                
                // Verificar y agregar columnas si no existen (para compatibilidad con DB existente)
                try {
                    // Verificar si la columna category existe
                    ResultSet rs = statement.executeQuery("PRAGMA table_info(tasks)");
                    boolean hasCategoryColumn = false;
                    boolean hasCreatedDateColumn = false;
                    
                    while (rs.next()) {
                        String columnName = rs.getString("name");
                        if ("category".equals(columnName)) {
                            hasCategoryColumn = true;
                        }
                        if ("created_date".equals(columnName)) {
                            hasCreatedDateColumn = true;
                        }
                    }
                    rs.close();
                    
                    // Agregar columna category si no existe
                    if (!hasCategoryColumn) {
                        statement.executeUpdate("ALTER TABLE tasks ADD COLUMN category TEXT DEFAULT 'General'");
                        // Actualizar todas las tareas existentes con categoría General
                        statement.executeUpdate("UPDATE tasks SET category = 'General' WHERE category IS NULL");
                    }
                    
                    // Agregar columna created_date si no existe
                    if (!hasCreatedDateColumn) {
                        statement.executeUpdate("ALTER TABLE tasks ADD COLUMN created_date TEXT DEFAULT (datetime('now', 'localtime'))");
                        // Actualizar todas las tareas existentes con fecha actual
                        statement.executeUpdate("UPDATE tasks SET created_date = datetime('now', 'localtime') WHERE created_date IS NULL");
                    }
                    
                } catch (SQLException e) {
                    // Si hay algún error con las columnas, continuar
                    System.err.println("Warning: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error initializing database", e);
        }
    }

    public static Task insertTask(Task task) {
        String sql = "INSERT INTO tasks(title, description, completed, category, created_date) VALUES(?,?,?,?,datetime('now', 'localtime'))";
        try (Connection connection = DriverManager.getConnection(JDBC_URL);
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setInt(3, task.isCompleted() ? 1 : 0);
            statement.setString(4, task.getCategory());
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
        String sql = "SELECT id, title, description, completed, " +
                    "COALESCE(category, 'General') as category, " +
                    "COALESCE(created_date, datetime('now', 'localtime')) as created_date " +
                    "FROM tasks ORDER BY id DESC";
        List<Task> tasks = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(JDBC_URL);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Task task = new Task(
                        resultSet.getInt("id"),
                        resultSet.getString("title"),
                        resultSet.getString("description"),
                        resultSet.getInt("completed") == 1,
                        resultSet.getString("category"),
                        resultSet.getString("created_date")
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
        String sql = "UPDATE tasks SET title = ?, description = ?, completed = ?, category = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(JDBC_URL);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setInt(3, task.isCompleted() ? 1 : 0);
            statement.setString(4, task.getCategory());
            statement.setInt(5, task.getId());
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

    public static List<String> getCategories() {
        String sql = "SELECT DISTINCT COALESCE(category, 'General') as category FROM tasks ORDER BY category";
        List<String> categories = new ArrayList<>();
        categories.add("General"); // Asegurar que General esté disponible
        try (Connection connection = DriverManager.getConnection(JDBC_URL);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String category = resultSet.getString("category");
                if (!categories.contains(category)) {
                    categories.add(category);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching categories", e);
        }
        return categories;
    }

    public static java.util.Map<String, Integer> getCategoryStats() {
        String sql = "SELECT COALESCE(category, 'General') as category, COUNT(*) as count FROM tasks GROUP BY category";
        java.util.Map<String, Integer> stats = new java.util.HashMap<>();
        try (Connection connection = DriverManager.getConnection(JDBC_URL);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                stats.put(resultSet.getString("category"), resultSet.getInt("count"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching category stats", e);
        }
        return stats;
    }

    public static java.util.Map<String, Integer> getCompletionStats() {
        String sql = "SELECT COALESCE(category, 'General') as category, " +
                    "SUM(CASE WHEN completed = 1 THEN 1 ELSE 0 END) as completed, " +
                    "SUM(CASE WHEN completed = 0 THEN 1 ELSE 0 END) as pending " +
                    "FROM tasks GROUP BY category";
        java.util.Map<String, Integer> stats = new java.util.HashMap<>();
        try (Connection connection = DriverManager.getConnection(JDBC_URL);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String category = resultSet.getString("category");
                stats.put(category + "_completed", resultSet.getInt("completed"));
                stats.put(category + "_pending", resultSet.getInt("pending"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching completion stats", e);
        }
        return stats;
    }
}


package todolist;
// ==================== DatabaseManager.java (IMPROVED) ====================
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class DatabaseManager {
    // Database configuration
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/todolist_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "ahmad28";
    
    // Connection pool settings
    private Connection connection;
    private boolean isConnected = false;
    
    public DatabaseManager() {
        initializeDatabase();
    }
    
    /**
     * Initialize database connection and create table if needed
     */
    private void initializeDatabase() {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establish connection
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            isConnected = true;
            
            System.out.println("✓ Database connected successfully!");
            
            // Create table if not exists
            createTableIfNotExists();
            
        } catch (ClassNotFoundException e) {
            System.err.println("✗ MySQL JDBC Driver not found!");
            e.printStackTrace();
            showErrorDialog("Database Driver Error", 
                "MySQL JDBC Driver not found. Please add mysql-connector-java to your project.");
        } catch (SQLException e) {
            System.err.println("✗ Database connection failed!");
            e.printStackTrace();
            showErrorDialog("Database Connection Error", 
                "Could not connect to database. Please check:\n" +
                "1. MySQL server is running\n" +
                "2. Database 'todolist_db' exists\n" +
                "3. Username and password are correct");
        }
    }
    
    /**
     * Create todos table with proper schema
     */
    private void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS todos (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "title VARCHAR(255) NOT NULL," +
                    "description TEXT," +
                    "scheduled_time DATETIME NOT NULL," +
                    "completed BOOLEAN DEFAULT FALSE," +
                    "priority ENUM('LOW', 'MEDIUM', 'HIGH') DEFAULT 'MEDIUM'," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                    "INDEX idx_scheduled_time (scheduled_time)," +
                    "INDEX idx_completed (completed)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            System.out.println("✓ Table 'todos' verified/created successfully!");
        } catch (SQLException e) {
            System.err.println("✗ Error creating table!");
            e.printStackTrace();
        }
    }
    
    /**
     * Check if database connection is active
     */
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed() && isConnected;
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Reconnect to database if connection lost
     */
    private void ensureConnection() throws SQLException {
        if (!isConnected()) {
            initializeDatabase();
        }
    }
    
    /**
     * Get all todos ordered by scheduled time
     */
    public ResultSet getAllTodos() throws SQLException {
        ensureConnection();
        String sql = "SELECT * FROM todos ORDER BY " +
                    "CASE WHEN completed = TRUE THEN 1 ELSE 0 END, " +
                    "scheduled_time ASC";
        Statement stmt = connection.createStatement(
            ResultSet.TYPE_SCROLL_INSENSITIVE,
            ResultSet.CONCUR_READ_ONLY
        );
        return stmt.executeQuery(sql);
    }
    
    /**
     * Get todos as a list (safer than ResultSet)
     */
    public List<TodoItem> getAllTodosAsList() throws SQLException {
        ensureConnection();
        List<TodoItem> todos = new ArrayList<>();
        
        String sql = "SELECT * FROM todos ORDER BY " +
                    "CASE WHEN completed = TRUE THEN 1 ELSE 0 END, " +
                    "scheduled_time ASC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                TodoItem item = new TodoItem(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getTimestamp("scheduled_time"),
                    rs.getBoolean("completed")
                );
                todos.add(item);
            }
        }
        
        return todos;
    }
    
    /**
     * Get uncompleted todos for notification checking
     */
    public ResultSet getUncompletedTodos() throws SQLException {
        ensureConnection();
        String sql = "SELECT * FROM todos WHERE completed = FALSE AND scheduled_time >= NOW() ORDER BY scheduled_time ASC";
        Statement stmt = connection.createStatement(
            ResultSet.TYPE_SCROLL_INSENSITIVE,
            ResultSet.CONCUR_READ_ONLY
        );
        return stmt.executeQuery(sql);
    }
    
    /**
     * Add a new todo
     */
    public int addTodo(String title, String description, Timestamp scheduledTime) throws SQLException {
        ensureConnection();
        
        // Validate input
        if (title == null || title.trim().isEmpty()) {
            throw new SQLException("Title cannot be empty");
        }
        
        String sql = "INSERT INTO todos (title, description, scheduled_time) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, title.trim());
            pstmt.setString(2, description != null ? description.trim() : "");
            pstmt.setTimestamp(3, scheduledTime);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1); // Return generated ID
                    }
                }
            }
        }
        return -1;
    }
    
    /**
     * Update an existing todo
     */
    public boolean updateTodo(int id, String title, String description, Timestamp scheduledTime) throws SQLException {
        ensureConnection();
        
        // Validate input
        if (title == null || title.trim().isEmpty()) {
            throw new SQLException("Title cannot be empty");
        }
        
        String sql = "UPDATE todos SET title = ?, description = ?, scheduled_time = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, title.trim());
            pstmt.setString(2, description != null ? description.trim() : "");
            pstmt.setTimestamp(3, scheduledTime);
            pstmt.setInt(4, id);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    /**
     * Delete a todo by ID
     */
    public boolean deleteTodo(int id) throws SQLException {
        ensureConnection();
        String sql = "DELETE FROM todos WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    /**
     * Toggle todo completion status
     */
    public boolean toggleComplete(int id, boolean completed) throws SQLException {
        ensureConnection();
        String sql = "UPDATE todos SET completed = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setBoolean(1, completed);
            pstmt.setInt(2, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    /**
     * Get a single todo by ID
     */
    public TodoItem getTodoById(int id) throws SQLException {
        ensureConnection();
        String sql = "SELECT * FROM todos WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new TodoItem(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getTimestamp("scheduled_time"),
                        rs.getBoolean("completed")
                    );
                }
            }
        }
        return null;
    }
    
    /**
     * Search todos by title or description
     */
    public List<TodoItem> searchTodos(String searchTerm) throws SQLException {
        ensureConnection();
        List<TodoItem> todos = new ArrayList<>();
        
        String sql = "SELECT * FROM todos WHERE " +
                    "title LIKE ? OR description LIKE ? " +
                    "ORDER BY scheduled_time ASC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String pattern = "%" + searchTerm + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    TodoItem item = new TodoItem(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getTimestamp("scheduled_time"),
                        rs.getBoolean("completed")
                    );
                    todos.add(item);
                }
            }
        }
        
        return todos;
    }
    
    /**
     * Get count of completed todos
     */
    public int getCompletedCount() throws SQLException {
        ensureConnection();
        String sql = "SELECT COUNT(*) as count FROM todos WHERE completed = TRUE";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        }
        return 0;
    }
    
    /**
     * Get count of pending todos
     */
    public int getPendingCount() throws SQLException {
        ensureConnection();
        String sql = "SELECT COUNT(*) as count FROM todos WHERE completed = FALSE";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("count");
            }
        }
        return 0;
    }
    
    /**
     * Delete all completed todos
     */
    public int deleteCompletedTodos() throws SQLException {
        ensureConnection();
        String sql = "DELETE FROM todos WHERE completed = TRUE";
        try (Statement stmt = connection.createStatement()) {
            return stmt.executeUpdate(sql);
        }
    }
    
    /**
     * Get todos for today
     */
    public List<TodoItem> getTodaysTodos() throws SQLException {
        ensureConnection();
        List<TodoItem> todos = new ArrayList<>();
        
        String sql = "SELECT * FROM todos WHERE " +
                    "DATE(scheduled_time) = CURDATE() " +
                    "ORDER BY scheduled_time ASC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                TodoItem item = new TodoItem(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getTimestamp("scheduled_time"),
                    rs.getBoolean("completed")
                );
                todos.add(item);
            }
        }
        
        return todos;
    }
    
    /**
     * Get overdue todos
     */
    public List<TodoItem> getOverdueTodos() throws SQLException {
        ensureConnection();
        List<TodoItem> todos = new ArrayList<>();
        
        String sql = "SELECT * FROM todos WHERE " +
                    "completed = FALSE AND scheduled_time < NOW() " +
                    "ORDER BY scheduled_time ASC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                TodoItem item = new TodoItem(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getTimestamp("scheduled_time"),
                    rs.getBoolean("completed")
                );
                todos.add(item);
            }
        }
        
        return todos;
    }
    
    /**
     * Backup database to SQL file
     */
    public boolean backupDatabase(String filePath) {
        try {
            String command = String.format(
                "mysqldump -u%s -p%s todolist_db > %s",
                USER, PASSWORD, filePath
            );
            
            Process process = Runtime.getRuntime().exec(command);
            int exitCode = process.waitFor();
            
            return exitCode == 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Show error dialog to user
     */
    private void showErrorDialog(String title, String message) {
        try {
            JOptionPane.showMessageDialog(null, message, title, JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            // If GUI is not available, just log to console
            System.err.println(title + ": " + message);
        }
    }
    
    /**
     * Close database connection safely
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                isConnected = false;
                System.out.println("✓ Database connection closed successfully!");
            }
        } catch (SQLException e) {
            System.err.println("✗ Error closing database connection!");
            e.printStackTrace();
        }
    }
    
    /**
     * Test database connection
     */
    public static boolean testConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection testConn = DriverManager.getConnection(URL, USER, PASSWORD);
            testConn.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
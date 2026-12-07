import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TaskDatabase {

    //sqlite file
    private static final String DB_URL = "jdbc:sqlite:donezo.db";

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    //make the table if its missing, run every startup
    public void createTableIfNeeded() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS tasks ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "   //counts up on its own
                + "title TEXT NOT NULL, "                    //no empty
                + "status TEXT NOT NULL, "
                + "created_at TEXT DEFAULT (datetime('now','localtime'))"  //auto date
                + ")";

        //closes the connection by itself
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    //create
    public void addTask(String title, String status) throws SQLException {

        String sql = "INSERT INTO tasks (title, status) VALUES (?, ?)"; //? placeholder

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);  
            ps.setString(2, status);  
            ps.executeUpdate();
        }
    }

    //read
    public List<Task> getAllTasks() throws SQLException {
        String sql = "SELECT id, title, status, created_at FROM tasks ORDER BY id";
        List<Task> tasks = new ArrayList<>();

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            //one loop per row
            while (rs.next()) {
                Task task = new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("status"),
                        rs.getString("created_at"));
                tasks.add(task);
            }
        }
        return tasks;
    }

    //update
    public void updateTask(int id, String title, String status) throws SQLException {
        String sql = "UPDATE tasks SET title = ?, status = ? WHERE id = ?";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, status);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    //quick mark as done
    public void markDone(int id) throws SQLException {
        String sql = "UPDATE tasks SET status = 'Done' WHERE id = ?";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    //delete
    public void deleteTask(int id) throws SQLException {
        //dont delete everything!!!!!!!!!!!
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}

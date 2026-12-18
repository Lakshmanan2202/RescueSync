import java.sql.*;
import java.util.Properties;

public class DBConnection {
    private static final String URL = "jdbc:sqlite:rescuesync.db";

    public static Connection getConnection() throws SQLException {
        Properties p = new Properties();
        p.setProperty("busy_timeout", "5000"); // wait instead of "database is locked"
        return DriverManager.getConnection(URL, p);
    }

    public static void createTables() {
        String sql = "CREATE TABLE IF NOT EXISTS incidents ("
                + "incident_id INTEGER PRIMARY KEY, "
                + "type TEXT NOT NULL, "
                + "location TEXT NOT NULL, "
                + "severity INTEGER NOT NULL, "
                + "status TEXT NOT NULL, "
                + "reported_time TEXT NOT NULL)";
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.execute(sql);
        } catch (SQLException e) {
            System.out.println("Table creation failed: " + e.getMessage());
        }
    }
}

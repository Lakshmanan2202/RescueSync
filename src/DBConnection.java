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
        String incidentsSql = "CREATE TABLE IF NOT EXISTS incidents ("
                + "incident_id INTEGER PRIMARY KEY, "
                + "type TEXT NOT NULL, "
                + "location TEXT NOT NULL, "
                + "severity INTEGER NOT NULL, "
                + "status TEXT NOT NULL, "
                + "reported_time TEXT NOT NULL)";
        String teamsSql = "CREATE TABLE IF NOT EXISTS response_teams ("
                + "name TEXT PRIMARY KEY, "
                + "type TEXT NOT NULL)";
        String assignmentsSql = "CREATE TABLE IF NOT EXISTS assignments ("
                + "assignment_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "incident_id INTEGER NOT NULL, "
                + "team_name TEXT NOT NULL, "
                + "assigned_time TEXT NOT NULL, "
                + "resolved_time TEXT, "
                + "FOREIGN KEY (incident_id) REFERENCES incidents(incident_id), "
                + "FOREIGN KEY (team_name) REFERENCES response_teams(name))";
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.execute(incidentsSql);
            s.execute(teamsSql);
            s.execute(assignmentsSql);
        } catch (SQLException e) {
            System.out.println("Table creation failed: " + e.getMessage());
        }
    }
}

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Member 2: incident storage and retrieval using JDBC. */
public class IncidentRepository {
    private final String url;

    public IncidentRepository(String url) throws SQLException {
        this.url = url;
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS incidents ("
                    + "id INT PRIMARY KEY, type VARCHAR(10) NOT NULL, "
                    + "location VARCHAR(100) NOT NULL, severity INT NOT NULL, "
                    + "status VARCHAR(10) NOT NULL, team VARCHAR(30) NOT NULL)");
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    public synchronized void insert(Incident i) throws SQLException {
        String sql = "INSERT INTO incidents (id, type, location, severity, status, team) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, i.getId());
            p.setString(2, i.getType());
            p.setString(3, i.getLocation());
            p.setInt(4, i.getSeverity());
            p.setString(5, i.getStatus().name());
            p.setString(6, i.getTeam());
            p.executeUpdate();
        }
    }

    public synchronized void updateStatus(Incident i) throws SQLException {
        String sql = "UPDATE incidents SET status = ?, team = ? WHERE id = ?";
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, i.getStatus().name());
            p.setString(2, i.getTeam());
            p.setInt(3, i.getId());
            p.executeUpdate();
        }
    }

    public synchronized List<Incident> findAll() throws SQLException {
        List<Incident> list = new ArrayList<>();
        try (Connection c = connect();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM incidents ORDER BY id")) {
            while (r.next()) {
                Incident i = new Incident(r.getInt("id"), r.getString("type"),
                        r.getString("location"), r.getInt("severity"));
                i.update(Incident.Status.valueOf(r.getString("status")), r.getString("team"));
                list.add(i);
            }
        }
        return list;
    }
}

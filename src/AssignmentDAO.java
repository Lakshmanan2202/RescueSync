import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDAO {

    public void record(int incidentId, String teamName) {
        String sql = "INSERT INTO assignments (incident_id, team_name, assigned_time) "
                + "VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, incidentId);
            ps.setString(2, teamName);
            ps.setString(3, LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Assignment save failed: " + e.getMessage());
        }
    }

    public void markResolved(int incidentId) {
        String sql = "UPDATE assignments SET resolved_time = ? "
                + "WHERE incident_id = ? AND resolved_time IS NULL";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, LocalDateTime.now().toString());
            ps.setInt(2, incidentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Assignment update failed: " + e.getMessage());
        }
    }

    // Joins two tables: incident details + which team handled it
    public List<String[]> getHistory() {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT i.incident_id, i.type, i.location, a.team_name, "
                + "a.assigned_time, a.resolved_time "
                + "FROM assignments a JOIN incidents i ON a.incident_id = i.incident_id "
                + "ORDER BY a.assignment_id";
        try (Connection c = DBConnection.getConnection();
                Statement s = c.createStatement();
                ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new String[] {
                        String.valueOf(rs.getInt("incident_id")),
                        rs.getString("type"),
                        rs.getString("location"),
                        rs.getString("team_name"),
                        rs.getString("assigned_time"),
                        rs.getString("resolved_time") == null ? "In progress" : rs.getString("resolved_time")
                });
            }
        } catch (SQLException e) {
            System.out.println("History read failed: " + e.getMessage());
        }
        return rows;
    }
}
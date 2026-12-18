import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class IncidentDAO {

    public void save(Incident i) {
        if (i == null) {
            return;
        }
        String sql = "INSERT OR REPLACE INTO incidents "
                + "(incident_id, type, location, severity, status, reported_time) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, i.getIncidentId());
            ps.setString(2, i.getType());
            ps.setString(3, i.getLocation());
            ps.setInt(4, i.getSeverity());
            ps.setString(5, i.getStatus());
            ps.setString(6, i.getReportedTime() != null
                    ? i.getReportedTime().toString()
                    : LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    public List<Incident> getAll() {
        List<Incident> list = new ArrayList<>();
        String sql = "SELECT * FROM incidents ORDER BY incident_id";
        try (Connection c = DBConnection.getConnection();
                Statement s = c.createStatement();
                ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Incident(
                        rs.getInt("incident_id"),
                        rs.getString("type"),
                        rs.getString("location"),
                        rs.getInt("severity"),
                        rs.getString("status"),
                        LocalDateTime.parse(rs.getString("reported_time"))));
            }
        } catch (SQLException e) {
            System.out.println("Read failed: " + e.getMessage());
        }
        return list;
    }

    public void updateStatus(int id, String status) {
        String sql = "UPDATE incidents SET status = ? WHERE incident_id = ?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Update failed: " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM incidents WHERE incident_id = ?";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Delete failed: " + e.getMessage());
        }
    }
}
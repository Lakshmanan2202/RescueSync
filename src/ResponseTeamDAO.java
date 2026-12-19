import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResponseTeamDAO {

    // INSERT OR IGNORE: does nothing if the team is already saved
    public void save(ResponseTeam t) {
        String sql = "INSERT OR IGNORE INTO response_teams (name, type) VALUES (?, ?)";
        try (Connection c = DBConnection.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getTeamType());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Team save failed: " + e.getMessage());
        }
    }

    public List<String> getAllNames() {
        List<String> names = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
                Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("SELECT name FROM response_teams")) {
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            System.out.println("Team read failed: " + e.getMessage());
        }
        return names;
    }
}
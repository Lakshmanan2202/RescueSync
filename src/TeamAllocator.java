import java.util.List;

public class TeamAllocator {
    private final List<ResponseTeam> teams;

    public TeamAllocator(List<ResponseTeam> teams) {
        this.teams = teams;
    }

    private String requiredType(Incident i) {
        switch (i.getType()) {
            case "Medical":
                return "Ambulance";
            case "Fire":
            case "Flood":
                return "FireRescue";
            default:
                return "Police";
        }
    }

    // synchronized: only one thread can allocate at a time (no double-booking)
    public synchronized ResponseTeam allocate(Incident incident) {
        String need = requiredType(incident);
        for (ResponseTeam t : teams) {
            if (t.isAvailable() && t.getTeamType().equals(need)) {
                t.setAvailable(false);
                return t;
            }
        }
        return null; // no free team right now
    }
}
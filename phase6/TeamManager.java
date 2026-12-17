import java.util.ArrayList;
import java.util.List;

public class TeamManager {
    private final List<ResponseTeam> teams = new ArrayList<>();

    public TeamManager() {
        teams.add(new ResponseTeam("FireRescue-1", "FIRE"));
        teams.add(new ResponseTeam("FireRescue-2", "FIRE"));
        teams.add(new ResponseTeam("Police-1", "CRIME"));
        teams.add(new ResponseTeam("Police-2", "CRIME"));
    }

    /** Marks a free team of this type as busy and returns it, or null if none is free. */
    public synchronized ResponseTeam take(String type) {
        for (ResponseTeam t : teams) {
            if (t.getType().equals(type) && t.isAvailable()) {
                t.setAvailable(false);
                return t;
            }
        }
        return null;
    }

    public synchronized void release(String name) {
        for (ResponseTeam t : teams) {
            if (t.getName().equals(name)) t.setAvailable(true);
        }
    }

    public synchronized void displayTeams() {
        teams.forEach(System.out::println);
    }
}

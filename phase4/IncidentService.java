public class IncidentService {
    private final IncidentStore store = new IncidentStore();
    private final TeamManager teams = new TeamManager();
    private int nextId = 1;

    public Incident register(String type, String location, int severity)
            throws InvalidIncidentException {
        String t = type == null ? "" : type.trim().toUpperCase();
        if (!t.equals("FIRE") && !t.equals("CRIME")) {
            throw new InvalidIncidentException("Type must be FIRE or CRIME.");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new InvalidIncidentException("Location cannot be empty.");
        }
        if (severity < 1 || severity > 5) {
            throw new InvalidIncidentException("Severity must be between 1 and 5.");
        }
        Incident incident = new Incident(nextId++, t, location.trim(), severity);
        store.add(incident);
        return incident;
    }

    private Incident require(int id) throws InvalidIncidentException {
        Incident i = store.findById(id);
        if (i == null) throw new InvalidIncidentException("No incident with ID " + id);
        return i;
    }

    public String track(int id) throws InvalidIncidentException {
        return require(id).toString();
    }

    public void assign(int id) throws InvalidIncidentException {
        Incident i = require(id);
        if (i.getStatus() != Incident.Status.REPORTED) {
            throw new InvalidIncidentException("Incident is already " + i.getStatus());
        }
        ResponseTeam team = teams.take(i.getType());
        if (team == null) throw new InvalidIncidentException("No team available right now.");
        i.update(Incident.Status.ASSIGNED, team.getName());
    }

    public void resolve(int id) throws InvalidIncidentException {
        Incident i = require(id);
        if (i.getStatus() != Incident.Status.ASSIGNED) {
            throw new InvalidIncidentException("Only an ASSIGNED incident can be resolved.");
        }
        teams.release(i.getTeam());
        i.update(Incident.Status.RESOLVED, i.getTeam());
    }

    public void displayAll() { store.displayAll(); }
    public void displayTeams() { teams.displayTeams(); }
}

import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicInteger;

public class IncidentService {
    private final IncidentStore store = new IncidentStore();
    private final TeamManager teams = new TeamManager();
    private final AllocationService allocator;
    private final IncidentRepository repo;
    private final AtomicInteger nextId = new AtomicInteger(1);

    public IncidentService(IncidentRepository repo) throws SQLException {
        this.repo = repo;
        this.allocator = new AllocationService(teams, repo);
        allocator.start();
        for (Incident i : repo.findAll()) {      // reload saved incidents
            store.add(i);
            nextId.set(i.getId() + 1);
            if (i.getStatus() != Incident.Status.RESOLVED) {
                i.update(Incident.Status.REPORTED, "-");
                allocator.submit(i);             // finish interrupted work
            }
        }
    }

    public Incident register(String type, String location, int severity)
            throws InvalidIncidentException, SQLException {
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
        Incident incident = new Incident(nextId.getAndIncrement(), t, location.trim(), severity);
        repo.insert(incident);
        store.add(incident);
        allocator.submit(incident);
        return incident;
    }

    public void awaitAll() throws InterruptedException { allocator.awaitAll(); }
    public void displayAll() { store.displayAll(); }
    public void displayTeams() { teams.displayTeams(); }
}

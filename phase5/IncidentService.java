import java.util.concurrent.atomic.AtomicInteger;

public class IncidentService {
    private final IncidentStore store = new IncidentStore();
    private final TeamManager teams = new TeamManager();
    private final AllocationService allocator = new AllocationService(teams);
    private final AtomicInteger nextId = new AtomicInteger(1);

    public IncidentService() {
        allocator.start();
    }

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
        Incident incident = new Incident(nextId.getAndIncrement(), t, location.trim(), severity);
        store.add(incident);
        allocator.submit(incident);
        return incident;
    }

    public void awaitAll() throws InterruptedException { allocator.awaitAll(); }
    public void displayAll() { store.displayAll(); }
    public void displayTeams() { teams.displayTeams(); }
}

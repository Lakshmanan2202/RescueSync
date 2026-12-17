public class IncidentService {
    private final IncidentStore store = new IncidentStore();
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

    public void displayAll() { store.displayAll(); }
}

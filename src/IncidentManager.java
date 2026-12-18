import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class IncidentManager {
    private ArrayList<Incident> incidents = new ArrayList<>();
    private HashMap<Integer, Incident> incidentMap = new HashMap<>();

    public synchronized Incident addIncident(String type, String location, int severity)
            throws InvalidSeverityException {
        if (severity < 1 || severity > 5) {
            throw new InvalidSeverityException("Severity must be 1-5, got " + severity);
        }
        if (type == null || type.isBlank() || location == null || location.isBlank()) {
            throw new IllegalArgumentException("Type and location cannot be empty");
        }
        Incident i = new Incident(type.trim(), location.trim(), severity);
        incidents.add(i);
        incidentMap.put(i.getIncidentId(), i);
        return i;
    }

    public synchronized Incident findById(int id) {
        return incidentMap.get(id);
    }

    public synchronized List<Incident> getAll() {
        return new ArrayList<>(incidents);
    }

    public synchronized boolean updateStatus(int id, String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }
        Incident i = incidentMap.get(id);
        if (i == null) {
            return false;
        }
        i.setStatus(status.trim());
        return true;
    }
}
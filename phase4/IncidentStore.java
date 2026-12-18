import java.util.ArrayList;
import java.util.List;

public class IncidentStore {
    private final List<Incident> incidents = new ArrayList<>();

    public synchronized void add(Incident incident) {
        incidents.add(incident);
    }

    public synchronized Incident findById(int id) {
        for (Incident i : incidents) {
            if (i.getId() == id) return i;
        }
        return null;
    }

    public synchronized void displayAll() {
        if (incidents.isEmpty()) {
            System.out.println("No incidents recorded.");
            return;
        }
        incidents.forEach(System.out::println);
    }
}

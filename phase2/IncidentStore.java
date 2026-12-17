import java.util.ArrayList;
import java.util.List;

public class IncidentStore {
    private final List<Incident> incidents = new ArrayList<>();

    public void add(Incident incident) {
        incidents.add(incident);
    }

    public void displayAll() {
        if (incidents.isEmpty()) {
            System.out.println("No incidents recorded.");
            return;
        }
        incidents.forEach(System.out::println);
    }
}

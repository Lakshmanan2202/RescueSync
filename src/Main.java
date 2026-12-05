import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        ArrayList<Incident> incidents = new ArrayList<>();

        incidents.add(new Incident("Fire", "Anekal Market", 4));
        incidents.add(new Incident("Medical", "Bus Stand", 5));
        incidents.add(new Incident("Flood", "Lake Road", 3));

        for (Incident i : incidents) {
            System.out.println(i);
        }

        incidents.get(0).setStatus("Assigned");
        System.out.println("\nAfter Update:");
        System.out.println(incidents.get(0));

        // ---- Phase 2: add this part ----
        ArrayList<ResponseTeam> teams = new ArrayList<>();
        teams.add(new Ambulance("Amb-1"));
        teams.add(new FireRescue("Fire-1"));
        teams.add(new Police("Pol-1"));

        System.out.println("\nTeams responding:");
        for (ResponseTeam t : teams) {
            t.respond(incidents.get(0));
        }
        // ---- Phase 3 ----
        IncidentPriorityQueue pq = new IncidentPriorityQueue();
        for (Incident i : incidents) {
            pq.addIncident(i);
        }

        System.out.println("\nProcessing by priority:");
        while (!pq.isEmpty()) {
            System.out.println(pq.getNextIncident());
        }
    }
}
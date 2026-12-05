import java.util.ArrayList;

public class Main {
    public static void main(String[] args) throws InterruptedException {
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
        // ---- Phase 4 ----
        System.out.println("\nStarting threads:");
        Thread t1 = new Thread(new ResponseTask(teams.get(0), incidents.get(1)), "Ambulance-Thread");
        Thread t2 = new Thread(new ResponseTask(teams.get(1), incidents.get(0)), "Fire-Thread");
        Thread t3 = new Thread(new ResponseTask(teams.get(2), incidents.get(2)), "Police-Thread");

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();
        System.out.println("All teams finished.");
        // ---- Phase 5 ----
        System.out.println("\nPhase 5: Processor");
        TeamAllocator allocator = new TeamAllocator(teams);
        IncidentProcessor processor = new IncidentProcessor(allocator, 3);
        processor.start();

        processor.submit(new Incident("Fire", "Market Road", 4));
        processor.submit(new Incident("Medical", "Hospital Circle", 5));
        processor.submit(new Incident("Fire", "Lake View", 3));
        processor.submit(new Incident("Crime", "Bus Stand", 2));

        processor.stop();
        System.out.println("All incidents processed.");
    }
}
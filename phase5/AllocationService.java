import java.util.Comparator;
import java.util.concurrent.PriorityBlockingQueue;

/**
 * Member 2: response-team allocation.
 * Highest severity goes first; equal severity is first come, first served.
 * If every team is busy, incidents wait in the queue until one is free.
 */
public class AllocationService {
    private static final Comparator<Incident> URGENCY =
            Comparator.comparingInt(Incident::getSeverity).reversed()
                      .thenComparingInt(Incident::getId);

    private final TeamManager teams;
    private final PriorityBlockingQueue<Incident> fireQueue = new PriorityBlockingQueue<>(11, URGENCY);
    private final PriorityBlockingQueue<Incident> crimeQueue = new PriorityBlockingQueue<>(11, URGENCY);
    private int pending = 0;

    public AllocationService(TeamManager teams) {
        this.teams = teams;
    }

    public void start() {
        startDispatcher("FireRescue", "FIRE", fireQueue);
        startDispatcher("Police", "CRIME", crimeQueue);
    }

    public void submit(Incident i) {
        synchronized (this) { pending++; }
        (i.getType().equals("FIRE") ? fireQueue : crimeQueue).put(i);
    }

    private void startDispatcher(String name, String type, PriorityBlockingQueue<Incident> queue) {
        Thread dispatcher = new Thread(() -> {
            try {
                while (true) {
                    Incident first = queue.take();   // wait for work
                    queue.put(first);
                    ResponseTeam team = waitForTeam(type);
                    Incident next = queue.take();    // most urgent at this moment
                    new Thread(() -> respond(next, team)).start();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, name + "-dispatcher");
        dispatcher.setDaemon(true);
        dispatcher.start();
    }

    private synchronized ResponseTeam waitForTeam(String type) throws InterruptedException {
        ResponseTeam team;
        while ((team = teams.take(type)) == null) {
            wait();
        }
        return team;
    }

    private void respond(Incident i, ResponseTeam team) {
        try {
            i.update(Incident.Status.ASSIGNED, team.getName());
            System.out.println(team.getName() + " -> " + i);
            Thread.sleep(500);
            i.update(Incident.Status.RESOLVED, team.getName());
            System.out.println(team.getName() + " resolved #" + i.getId());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            synchronized (this) {
                teams.release(team.getName());
                pending--;
                notifyAll();
            }
        }
    }

    public synchronized void awaitAll() throws InterruptedException {
        while (pending > 0) wait();
    }
}

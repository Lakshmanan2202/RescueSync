import java.util.Comparator;
import java.util.concurrent.*;

public class IncidentProcessor {
    private final BlockingQueue<Incident> queue;
    private final ExecutorService pool;
    private final TeamAllocator allocator;
    private volatile boolean running = true;
    private Thread dispatcher;

    public IncidentProcessor(TeamAllocator allocator, int poolSize) {
        this.allocator = allocator;
        this.pool = Executors.newFixedThreadPool(poolSize);
        // thread-safe queue, most severe incident first
        this.queue = new PriorityBlockingQueue<>(11,
                Comparator.comparingInt(Incident::getSeverity).reversed()
                        .thenComparing(Incident::getReportedTime));
    }

    public void submit(Incident incident) {
        queue.add(incident);
    }

    public void start() {
        dispatcher = new Thread(this::dispatchLoop, "Dispatcher");
        dispatcher.start();
    }

    private void dispatchLoop() {
        while (running || !queue.isEmpty()) {
            try {
                Incident inc = queue.poll(500, TimeUnit.MILLISECONDS);
                if (inc == null)
                    continue;

                ResponseTeam team = allocator.allocate(inc);
                if (team == null) {
                    System.out.println("No free team for incident #" + inc.getIncidentId()
                            + " (" + inc.getType() + "), waiting...");
                    Thread.sleep(500);
                    queue.add(inc); // try again later
                } else {
                    inc.setStatus("Assigned");
                    new IncidentDAO().updateStatus(inc.getIncidentId(), "Assigned");
                    new AssignmentDAO().record(inc.getIncidentId(), team.getName());
                    pool.submit(new ResponseTask(team, inc));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void stop() throws InterruptedException {
        running = false;
        dispatcher.join(); // wait till queue is empty
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);
    }
}
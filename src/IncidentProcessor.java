import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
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
                        .thenComparing(Incident::getReportedTime)
                        .thenComparingInt(Incident::getIncidentId));
    }

    public void submit(Incident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null");
        }
        queue.add(incident);
    }

    public void start() {
        dispatcher = new Thread(this::dispatchLoop, "Dispatcher");
        dispatcher.start();
    }

    private void dispatchLoop() {
        while (running || !queue.isEmpty()) {
            try {
                Incident first = queue.poll(500, TimeUnit.MILLISECONDS);
                if (first == null)
                    continue;

                List<Incident> deferred = new ArrayList<>();
                Incident candidate = first;
                boolean dispatched = false;

                while (candidate != null) {
                    ResponseTeam team = allocator.allocate(candidate);
                    if (team != null) {
                        candidate.setStatus("Assigned");
                        new IncidentDAO().updateStatus(candidate.getIncidentId(), "Assigned");
                        pool.submit(new ResponseTask(team, candidate));
                        dispatched = true;
                        break;
                    }
                    deferred.add(candidate);
                    candidate = queue.poll();
                }

                if (!deferred.isEmpty()) {
                    queue.addAll(deferred);
                }

                if (!dispatched) {
                    Incident waiting = deferred.get(0);
                    System.out.println("No free team for incident #" + waiting.getIncidentId()
                            + " (" + waiting.getType() + "), waiting...");
                    Thread.sleep(500);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void stop() throws InterruptedException {
        running = false;
        if (dispatcher != null) {
            dispatcher.join(); // wait till queue is empty
        }
        pool.shutdown();
        if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
            pool.shutdownNow();
        }
    }
}
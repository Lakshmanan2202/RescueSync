import java.util.PriorityQueue;
import java.util.Comparator;

public class IncidentPriorityQueue {
    private PriorityQueue<Incident> queue;

    public IncidentPriorityQueue() {
        // Highest severity first; if equal, earlier reported first
        Comparator<Incident> byPriority = Comparator
                .comparingInt(Incident::getSeverity).reversed()
                .thenComparing(Incident::getReportedTime)
                .thenComparingInt(Incident::getIncidentId);

        queue = new PriorityQueue<>(byPriority);
    }

    public void addIncident(Incident incident) {
        queue.add(incident);
    }

    public Incident getNextIncident() {
        return queue.poll(); // removes and returns the most critical
    }

    public Incident peekNextIncident() {
        return queue.peek(); // just looks, doesn't remove
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public int size() {
        return queue.size();
    }
}
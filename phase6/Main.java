import java.sql.SQLException;
import java.util.concurrent.CountDownLatch;

/** Both members: database integration test. */
public class Main {
    public static void main(String[] args) throws Exception {
        IncidentRepository repo = new IncidentRepository("jdbc:sqlite:incidents.db");
        IncidentService service = new IncidentService(repo);
        int before = repo.findAll().size();
        int count = 10;
        CountDownLatch startSignal = new CountDownLatch(1);
        Thread[] callers = new Thread[count];

        for (int n = 0; n < count; n++) {
            final int x = n;
            callers[n] = new Thread(() -> {
                try {
                    startSignal.await();
                    service.register(x % 2 == 0 ? "FIRE" : "CRIME", "Area-" + x, 1 + x % 5);
                } catch (InvalidIncidentException | SQLException e) {
                    System.out.println("Error: " + e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            callers[n].start();
        }
        startSignal.countDown();              // all submit at the same moment
        for (Thread t : callers) t.join();
        service.awaitAll();

        System.out.println("\nRead back from database:");
        repo.findAll().forEach(System.out::println);
        int added = repo.findAll().size() - before;
        boolean allResolved = repo.findAll().stream()
                .allMatch(i -> i.getStatus() == Incident.Status.RESOLVED);
        System.out.println(added == count && allResolved ? "DATABASE TEST PASSED" : "DATABASE TEST FAILED");
    }
}

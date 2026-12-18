import java.util.concurrent.CountDownLatch;

/** Both members: simultaneous submission test. */
public class Main {
    public static void main(String[] args) throws Exception {
        IncidentService service = new IncidentService();
        int count = 10;
        CountDownLatch startSignal = new CountDownLatch(1);
        Thread[] callers = new Thread[count];

        for (int n = 0; n < count; n++) {
            final int x = n;
            callers[n] = new Thread(() -> {
                try {
                    startSignal.await();
                    service.register(x % 2 == 0 ? "FIRE" : "CRIME", "Area-" + x, 1 + x % 5);
                } catch (InvalidIncidentException e) {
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

        System.out.println("\nFinal status:");
        service.displayAll();
        service.displayTeams();
    }
}

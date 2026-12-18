import java.util.concurrent.BlockingQueue;

public class ResponderThread extends Thread {
    /** Special marker that tells a thread to stop. */
    public static final Incident STOP = new Incident(-1, "STOP", "-", 1);

    private final BlockingQueue<Incident> queue;

    public ResponderThread(String name, BlockingQueue<Incident> queue) {
        super(name);
        this.queue = queue;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Incident i = queue.take();
                if (i == STOP) break;
                i.update(Incident.Status.ASSIGNED, getName());
                System.out.println(getName() + " responding to " + i);
                Thread.sleep(1000);   // simulated response time
                i.update(Incident.Status.RESOLVED, getName());
                System.out.println(getName() + " resolved #" + i.getId());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

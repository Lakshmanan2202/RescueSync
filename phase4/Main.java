import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Main {
    public static void main(String[] args) throws Exception {
        IncidentService service = new IncidentService();
        BlockingQueue<Incident> fireQueue = new LinkedBlockingQueue<>();
        BlockingQueue<Incident> policeQueue = new LinkedBlockingQueue<>();

        ResponderThread fire = new ResponderThread("FireRescue", fireQueue);
        ResponderThread police = new ResponderThread("Police", policeQueue);
        fire.start();
        police.start();

        fireQueue.add(service.register("FIRE", "MG Road", 4));
        policeQueue.add(service.register("CRIME", "Indiranagar", 2));
        fireQueue.add(service.register("FIRE", "Whitefield", 5));
        policeQueue.add(service.register("CRIME", "Jayanagar", 3));

        fireQueue.add(ResponderThread.STOP);
        policeQueue.add(ResponderThread.STOP);
        fire.join();
        police.join();

        System.out.println("\nFinal status:");
        service.displayAll();
    }
}

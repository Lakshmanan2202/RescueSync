public class Main {
    public static void main(String[] args) {
        IncidentStore store = new IncidentStore();
        store.displayAll();
        store.add(new Incident(1, "FIRE", "MG Road", 4));
        store.add(new Incident(2, "CRIME", "Indiranagar", 2));
        store.displayAll();
    }
}

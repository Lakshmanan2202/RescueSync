import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        ArrayList<Incident> incidents = new ArrayList<>();
        incidents.add(new Incident("Fire", "Anekal Market", 4));
        incidents.add(new Incident("Medical", "Bus Stand", 5));
        incidents.add(new Incident("Flood", "Lake Road", 3));
        for (Incident i : incidents) {
            System.out.println(i);
        }
        incidents.get(0).setStatus("Assigned");
        System.out.println("\n After Update:");
        System.out.println(incidents.get(0));
    }
}
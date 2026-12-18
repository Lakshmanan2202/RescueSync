import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        IncidentService service = new IncidentService();
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.print("\n1.Register  2.Display  0.Exit : ");
            if (!in.hasNextLine()) break;
            String choice = in.nextLine().trim();
            if (choice.equals("0")) break;
            try {
                if (choice.equals("1")) {
                    System.out.print("Type (FIRE/CRIME): ");
                    String type = in.nextLine();
                    System.out.print("Location: ");
                    String location = in.nextLine();
                    System.out.print("Severity (1-5): ");
                    int severity = Integer.parseInt(in.nextLine().trim());
                    System.out.println("Registered " + service.register(type, location, severity));
                } else if (choice.equals("2")) {
                    service.displayAll();
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a number.");
            } catch (InvalidIncidentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}

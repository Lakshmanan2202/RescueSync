import java.util.Scanner;

public class Main {
    private static final Scanner in = new Scanner(System.in);

    private static String ask(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    public static void main(String[] args) {
        IncidentService service = new IncidentService();
        while (true) {
            System.out.print("\n1.Register 2.Display 3.Track 4.Teams 5.Assign 6.Resolve 0.Exit : ");
            if (!in.hasNextLine()) break;
            String choice = in.nextLine().trim();
            if (choice.equals("0")) break;
            try {
                switch (choice) {
                    case "1":
                        String type = ask("Type (FIRE/CRIME): ");
                        String location = ask("Location: ");
                        int severity = Integer.parseInt(ask("Severity (1-5): "));
                        System.out.println("Registered " + service.register(type, location, severity));
                        break;
                    case "2": service.displayAll(); break;
                    case "3": System.out.println(service.track(Integer.parseInt(ask("ID: ")))); break;
                    case "4": service.displayTeams(); break;
                    case "5": service.assign(Integer.parseInt(ask("ID: "))); System.out.println("Assigned."); break;
                    case "6": service.resolve(Integer.parseInt(ask("ID: "))); System.out.println("Resolved."); break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a number.");
            } catch (InvalidIncidentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}

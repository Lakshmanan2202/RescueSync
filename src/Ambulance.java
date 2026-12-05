public class Ambulance extends ResponseTeam {
    public Ambulance(String name) {
        super(name);
    }

    @Override
    public String getTeamType() {
        return "Ambulance";
    }

    @Override
    public void respond(Incident incident) {
        System.out.println(name + " is rushing to " + incident.getLocation()
                + " to give medical aid.");
    }
}
public class Police extends ResponseTeam {
    public Police(String name) {
        super(name);
    }

    @Override
    public String getTeamType() {
        return "Police";
    }

    @Override
    public void respond(Incident incident) {
        System.out.println(name + " is arriving at " + incident.getLocation()
                + " to secure the area.");
    }
}
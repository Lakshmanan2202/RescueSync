public class FireRescue extends ResponseTeam {
    public FireRescue(String name) {
        super(name);
    }

    @Override
    public String getTeamType() {
        return "FireRescue";
    }

    @Override
    public void respond(Incident incident) {
        System.out.println(name + " is heading to " + incident.getLocation()
                + " to control the fire/rescue.");
    }
}
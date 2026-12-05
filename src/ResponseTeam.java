public abstract class ResponseTeam {
    private static int counter = 1;
    protected int teamId;
    protected String name;
    protected volatile boolean available;

    public ResponseTeam(String name) {
        this.teamId = counter++;
        this.name = name;
        this.available = true;
    }

    public abstract String getTeamType();

    public abstract void respond(Incident incident);

    public int getTeamId() {
        return teamId;
    }

    public String getName() {
        return name;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return getTeamType() + " " + name + " (Available: " + available + ")";
    }
}
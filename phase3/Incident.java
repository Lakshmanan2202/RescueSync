public class Incident {
    public enum Status { REPORTED, ASSIGNED, RESOLVED }

    private final int id;
    private final String type;
    private final String location;
    private final int severity;
    private Status status = Status.REPORTED;
    private String team = "-";

    public Incident(int id, String type, String location, int severity) {
        this.id = id;
        this.type = type;
        this.location = location;
        this.severity = severity;
    }

    public int getId() { return id; }
    public String getType() { return type; }
    public String getLocation() { return location; }
    public int getSeverity() { return severity; }
    public synchronized Status getStatus() { return status; }
    public synchronized String getTeam() { return team; }

    public synchronized void update(Status status, String team) {
        this.status = status;
        this.team = team;
    }

    @Override
    public synchronized String toString() {
        return "#" + id + " | " + type + " | " + location + " | severity " + severity
                + " | " + status + " | team " + team;
    }
}

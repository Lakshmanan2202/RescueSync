public class Incident {
    private final int id;
    private final String type;      // FIRE or CRIME
    private final String location;
    private final int severity;     // 1 (low) to 5 (critical)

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

    @Override
    public String toString() {
        return "#" + id + " | " + type + " | " + location + " | severity " + severity;
    }
}

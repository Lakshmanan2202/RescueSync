public class ResponseTeam {
    private final String name;
    private final String type;      // FIRE or CRIME
    private boolean available = true;

    public ResponseTeam(String name, String type) {
        this.name = name;
        this.type = type;
    }

    public String getName() { return name; }
    public String getType() { return type; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return name + " (" + type + ") - " + (available ? "AVAILABLE" : "BUSY");
    }
}

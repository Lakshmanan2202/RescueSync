import java.time.LocalDateTime;

public class Incident {
    private static int counter = 1;
    private int incidentID;
    private String status;
    private String type;
    private String location;
    private int severity;
    private LocalDateTime timeReported;

    public Incident(String type, String location, int severity) {
        this.incidentID = counter++;
        this.type = type;
        this.location = location;
        this.severity = severity;
        this.status = "Pending";
        this.timeReported = LocalDateTime.now();

    }

    public int getIncidentID() {
        return incidentID;
    }

    public String getTupe() {
        return type;
    }

    public String getLocation() {
        return location;
    }

    public int getSeverity() {
        return severity;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getReportedTime() {
        return timeReported;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getIncidentId() {
        return incidentID;
    }

    public String getType() {
        return type;
    }

    public String toString() {
        return "Incident #" + incidentID + " | " + type + " | " + location
                + " | Severity: " + severity + " | " + status;

    }

}

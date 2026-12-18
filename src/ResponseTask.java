public class ResponseTask implements Runnable {
    private ResponseTeam team;
    private Incident incident;

    public ResponseTask(ResponseTeam team, Incident incident) {
        this.team = team;
        this.incident = incident;
    }

    @Override
    public void run() {
        team.setAvailable(false);
        System.out.println("[" + Thread.currentThread().getName() + "] "
                + team.getName() + " dispatched to " + incident.getLocation());
        try {
            team.respond(incident);
            Thread.sleep(2000);
            incident.setStatus("Resolved");
            new IncidentDAO().updateStatus(incident.getIncidentId(), "Resolved");
            System.out.println("[" + Thread.currentThread().getName() + "] "
                    + team.getName() + " finished at " + incident.getLocation());
        } catch (InterruptedException e) {
            System.out.println(team.getName() + " was interrupted!");
            Thread.currentThread().interrupt();
        } finally {
            team.setAvailable(true);
        }
    }
}
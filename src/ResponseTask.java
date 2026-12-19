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
        team.respond(incident);

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            System.out.println(team.getName() + " was interrupted!");
            team.setAvailable(true);
            Thread.currentThread().interrupt();
            return;
        }

        incident.setStatus("Resolved");
        new IncidentDAO().updateStatus(incident.getIncidentId(), "Resolved");
        new AssignmentDAO().markResolved(incident.getIncidentId());
        team.setAvailable(true); // free the team last, after everything is saved
        System.out.println("[" + Thread.currentThread().getName() + "] "
                + team.getName() + " finished at " + incident.getLocation());
    }
}
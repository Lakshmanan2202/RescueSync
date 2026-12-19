import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Dashboard extends JFrame {
    private final IncidentManager manager = new IncidentManager();
    private final IncidentDAO dao = new IncidentDAO();
    private final List<ResponseTeam> teams = new CopyOnWriteArrayList<>();
    private final IncidentProcessor processor;
    private final javax.swing.Timer refreshTimer;
    private volatile boolean shuttingDown = false;

    private final JComboBox<String> typeBox = new JComboBox<>(new String[] { "Fire", "Medical", "Flood", "Crime" });
    private final JTextField locationField = new JTextField(14);
    private final JSpinner severitySpinner = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));

    private final DefaultTableModel incidentModel = new DefaultTableModel(
            new String[] { "ID", "Type", "Location", "Severity", "Status" }, 0);
    private final DefaultTableModel teamModel = new DefaultTableModel(
            new String[] { "Team", "Type", "Available" }, 0);

    public Dashboard() {
        super("RescueSync - Emergency Response Dashboard");

        // database setup; continue ids after the last saved incident
        DBConnection.createTables();
        int maxId = 0;
        for (Incident i : dao.getAll()) {
            maxId = Math.max(maxId, i.getIncidentId());
        }
        Incident.setCounter(maxId + 1);

        // response teams
        teams.add(new Ambulance("Amb-1"));
        teams.add(new Ambulance("Amb-2"));
        teams.add(new FireRescue("Fire-1"));
        teams.add(new FireRescue("Fire-2"));
        teams.add(new Police("Pol-1"));
        ResponseTeamDAO teamDao = new ResponseTeamDAO();
        for (ResponseTeam t : teams) {
            teamDao.save(t);
        }

        processor = new IncidentProcessor(new TeamAllocator(teams), teams.size());
        processor.start();

        buildUI();

        // refresh the tables every second
        refreshTimer = new javax.swing.Timer(1000, e -> refresh());
        refreshTimer.start();
        refresh();
    }

    private void buildUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("Location:"));
        form.add(locationField);
        form.add(new JLabel("Severity (1-5):"));
        form.add(severitySpinner);
        JButton submit = new JButton("Report Incident");
        submit.addActionListener(e -> onSubmit());
        form.add(submit);
        add(form, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(2, 1, 5, 5));
        center.add(new JScrollPane(new JTable(incidentModel)));
        center.add(new JScrollPane(new JTable(teamModel)));
        add(center, BorderLayout.CENTER);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                shutdown();
            }
        });
        setSize(750, 520);
        setLocationRelativeTo(null);
    }

    private void onSubmit() {
        try {
            Incident inc = manager.addIncident(
                    (String) typeBox.getSelectedItem(),
                    locationField.getText().trim(),
                    (int) severitySpinner.getValue());
            dao.save(inc); // save to database
            processor.submit(inc); // send to priority queue + thread pool
            locationField.setText("");
            refresh();
        } catch (InvalidSeverityException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refresh() {
        incidentModel.setRowCount(0);
        for (Incident i : manager.getAll()) {
            incidentModel.addRow(new Object[] {
                    i.getIncidentId(), i.getType(), i.getLocation(),
                    i.getSeverity(), i.getStatus() });
        }
        teamModel.setRowCount(0);
        for (ResponseTeam t : teams) {
            teamModel.addRow(new Object[] {
                    t.getName(), t.getTeamType(), t.isAvailable() ? "Yes" : "Busy" });
        }
    }

    private void shutdown() {
        if (shuttingDown) {
            return;
        }
        shuttingDown = true;
        refreshTimer.stop();
        new Thread(() -> {
            try {
                processor.stop();
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            System.exit(0);
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Dashboard().setVisible(true));
    }
}

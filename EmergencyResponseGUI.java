import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class EmergencyResponseGUI extends JFrame {

    private final DispatchManager manager;
    private JTextArea outputArea;
    private StatusSummaryPanel summaryPanel;
    private JTextField incidentIdField;
    private JLabel responseStatusLabel;
    private final Map<String, Thread> activeResponses = new HashMap<>();
    private final ResponseListener responseListener = new SwingResponseListener();

    public EmergencyResponseGUI() {
        manager = new DispatchManager();

        setTitle("Emergency Response Control Centre");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createMenuBar();

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Input Operations"));
        JButton addUnitButton = new JButton("Add Response Unit");
        JButton addIncidentButton = new JButton("Report Incident");
        inputPanel.add(addUnitButton);
        inputPanel.add(addIncidentButton);

        JPanel operationPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        operationPanel.setBorder(BorderFactory.createTitledBorder("System Operations"));

        JButton viewUnitsButton = new JButton("View All Units");
        JButton viewIncidentsButton = new JButton("View All Incidents");
        JButton availableUnitsButton = new JButton("Available Units");
        JButton statusButton = new JButton("Filter Incidents");
        JButton previewButton = new JButton("Preview Dispatch");
        JButton dispatchButton = new JButton("Dispatch Incident");
        JButton resolveButton = new JButton("Resolve Incident");
        JButton startResponseButton = new JButton("Start Response");
        JButton reportButton = new JButton("System Report");

        operationPanel.add(viewUnitsButton);
        operationPanel.add(viewIncidentsButton);
        operationPanel.add(availableUnitsButton);
        operationPanel.add(statusButton);
        operationPanel.add(previewButton);
        operationPanel.add(dispatchButton);
        operationPanel.add(resolveButton);
        operationPanel.add(startResponseButton);
        operationPanel.add(reportButton);

        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.setBorder(BorderFactory.createTitledBorder("System Output"));
        outputArea = new JTextArea(12, 60);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);

        summaryPanel = new StatusSummaryPanel();
        summaryPanel.setPreferredSize(new Dimension(240, 170));

        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.add(inputPanel, BorderLayout.NORTH);
        leftPanel.add(summaryPanel, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.add(operationPanel, BorderLayout.NORTH);

        JPanel incidentActionPanel = new JPanel(new BorderLayout(5, 5));
        incidentActionPanel.setBorder(BorderFactory.createTitledBorder("Incident Selection"));
        incidentIdField = new JTextField();
        incidentActionPanel.add(new JLabel("Incident ID: "), BorderLayout.WEST);
        incidentActionPanel.add(incidentIdField, BorderLayout.CENTER);
        responseStatusLabel = new JLabel("Active responses: 0");
        JPanel responsePanel = new JPanel(new GridLayout(0, 1, 5, 5));
        responsePanel.add(responseStatusLabel);
        incidentActionPanel.add(responsePanel, BorderLayout.SOUTH);
        centerPanel.add(incidentActionPanel, BorderLayout.CENTER);

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(outputPanel, BorderLayout.SOUTH);
        add(mainPanel);

        outputArea.setText("Welcome to Emergency Response Control Centre!\n"
                + "Add units and incidents, then choose an operation.");

        addUnitButton.addActionListener(e -> showAddUnitForm());
        addIncidentButton.addActionListener(e -> showAddIncidentForm());

        viewUnitsButton.addActionListener(e -> showAllUnits());
        viewIncidentsButton.addActionListener(e -> showAllIncidents());
        availableUnitsButton.addActionListener(e -> showAvailableUnits());
        statusButton.addActionListener(e -> filterIncidents());

        previewButton.addActionListener(e -> previewDispatch());
        dispatchButton.addActionListener(e -> dispatchIncident());
        resolveButton.addActionListener(e -> resolveIncident());
        startResponseButton.addActionListener(e -> startResponse());
        reportButton.addActionListener(e -> showSystemReport());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                interruptAllResponses();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                interruptAllResponses();
            }
        });
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem loadItem = new JMenuItem("Load");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem exitItem = new JMenuItem("Exit");

        loadItem.addActionListener(e -> loadState());
        saveItem.addActionListener(e -> saveState());
        exitItem.addActionListener(e -> dispose());

        fileMenu.add(loadItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    private void showAddUnitForm() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField speedField = new JTextField();
        JTextField trafficField = new JTextField("1.0");
        String[] types = {"Ambulance", "Fire Engine", "Repair Van", "Search Drone", "Evacuation Bus"};
        JComboBox<String> typeBox = new JComboBox<>(types);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Unit ID:")); form.add(idField);
        form.add(new JLabel("Name:")); form.add(nameField);
        form.add(new JLabel("Maximum Speed:")); form.add(speedField);
        form.add(new JLabel("Unit Type:")); form.add(typeBox);
        form.add(new JLabel("Traffic Factor (ground units):")); form.add(trafficField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Response Unit",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            if (id.isEmpty() || name.isEmpty()) {
                throw new IllegalArgumentException("Unit ID and name cannot be empty.");
            }
            double speed = Double.parseDouble(speedField.getText().trim());
            if (speed <= 0) throw new IllegalArgumentException("Maximum speed must be greater than zero.");

            String type = (String) typeBox.getSelectedItem();
            ResponseUnit unit;
            if ("Ambulance".equals(type)) {
                unit = new Ambulance(id, name, speed, parseTraffic(trafficField));
            } else if ("Fire Engine".equals(type)) {
                unit = new FireEngine(id, name, speed, parseTraffic(trafficField));
            } else if ("Repair Van".equals(type)) {
                unit = new RepairVan(id, name, speed);
            } else if ("Search Drone".equals(type)) {
                unit = new SearchDrone(id, name, speed);
            } else {
                unit = new EvacuationBus(id, name, speed, parseTraffic(trafficField));
            }

            manager.addUnit(unit);
            outputArea.setText("Response unit added successfully.\n\n"
                    + "ID: " + unit.getId() + "\nName: " + unit.getName()
                    + "\nType: " + type + "\nCapability: " + unit.getCapability());
            refreshSummary();
        } catch (NumberFormatException ex) {
            showError("Enter valid numeric values for speed and traffic factor.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private double parseTraffic(JTextField trafficField) {
        double traffic = Double.parseDouble(trafficField.getText().trim());
        if (traffic < 1.0) throw new IllegalArgumentException("Traffic factor must be at least 1.0.");
        return traffic;
    }

    private void showAddIncidentForm() {
        JTextField idField = new JTextField();
        JTextField descriptionField = new JTextField();
        JTextField distanceField = new JTextField();
        JTextField detail1Field = new JTextField();
        JTextField detail2Field = new JTextField();

        String[] incidentTypes = {"Medical", "Fire", "Infrastructure", "Search", "Evacuation"};
        JComboBox<String> typeBox = new JComboBox<>(incidentTypes);

        JSlider severitySlider = new JSlider(1, 5, 3);
        severitySlider.setMajorTickSpacing(1);
        severitySlider.setPaintTicks(true);
        severitySlider.setPaintLabels(true);

        JCheckBox specialCheckBox = new JCheckBox("Special condition");
        JLabel detail1Label = new JLabel("Patient Count:");
        JLabel detail2Label = new JLabel("Critical Patients:");
        JLabel specialLabel = new JLabel("Special Condition:");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Incident ID:")); form.add(idField);
        form.add(new JLabel("Description:")); form.add(descriptionField);
        form.add(new JLabel("Distance from Base:")); form.add(distanceField);
        form.add(new JLabel("Incident Type:")); form.add(typeBox);
        form.add(new JLabel("Severity:")); form.add(severitySlider);
        form.add(detail1Label); form.add(detail1Field);
        form.add(detail2Label); form.add(detail2Field);
        form.add(specialLabel); form.add(specialCheckBox);

        Runnable updateFields = () -> {
            String type = (String) typeBox.getSelectedItem();
            detail1Field.setText("");
            detail2Field.setText("");
            specialCheckBox.setSelected(false);

            if ("Medical".equals(type)) {
                detail1Label.setText("Patient Count:");
                detail2Label.setText("Critical Patients:");
                detail2Field.setEnabled(true);
                specialLabel.setText("Special Condition:");
                specialCheckBox.setEnabled(false);
                specialCheckBox.setText("Not applicable");
            } else if ("Fire".equals(type)) {
                detail1Label.setText("Affected Area:");
                detail2Label.setText("Not Required:");
                detail2Field.setEnabled(false);
                specialLabel.setText("Hazardous Material:");
                specialCheckBox.setEnabled(true);
                specialCheckBox.setText("Present");
            } else if ("Infrastructure".equals(type)) {
                detail1Label.setText("Affected Users:");
                detail2Label.setText("Not Required:");
                detail2Field.setEnabled(false);
                specialLabel.setText("Critical Service:");
                specialCheckBox.setEnabled(true);
                specialCheckBox.setText("Affected");
            } else if ("Search".equals(type)) {
                detail1Label.setText("Missing Persons:");
                detail2Label.setText("Search Area:");
                detail2Field.setEnabled(true);
                specialLabel.setText("Special Condition:");
                specialCheckBox.setEnabled(false);
                specialCheckBox.setText("Not applicable");
            } else {
                detail1Label.setText("Evacuee Count:");
                detail2Label.setText("Not Required:");
                detail2Field.setEnabled(false);
                specialLabel.setText("High Risk Zone:");
                specialCheckBox.setEnabled(true);
                specialCheckBox.setText("Yes");
            }
        };
        typeBox.addActionListener(e -> updateFields.run());
        updateFields.run();

        int result = JOptionPane.showConfirmDialog(this, form, "Report New Incident",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String id = idField.getText().trim();
            String description = descriptionField.getText().trim();
            if (id.isEmpty() || description.isEmpty()) {
                throw new IllegalArgumentException("ID and Description cannot be empty.");
            }
            double distance = Double.parseDouble(distanceField.getText().trim());
            if (distance < 0) throw new IllegalArgumentException("Distance cannot be negative.");
            int severity = severitySlider.getValue();
            String type = (String) typeBox.getSelectedItem();
            Incident incident;

            switch (type) {
                case "Medical": {
                    int patients = Integer.parseInt(detail1Field.getText().trim());
                    int critical = Integer.parseInt(detail2Field.getText().trim());
                    if (patients < 0 || critical < 0 || critical > patients)
                        throw new IllegalArgumentException("Enter valid patient counts; critical patients cannot exceed total patients.");
                    incident = new MedicalIncident(id, description, distance, severity, patients, critical);
                    break;
                }
                case "Fire": {
                    double area = Double.parseDouble(detail1Field.getText().trim());
                    if (area < 0) throw new IllegalArgumentException("Affected area cannot be negative.");
                    incident = new FireIncident(id, description, distance, severity, area, specialCheckBox.isSelected());
                    break;
                }
                case "Infrastructure": {
                    int users = Integer.parseInt(detail1Field.getText().trim());
                    if (users < 0) throw new IllegalArgumentException("Affected users cannot be negative.");
                    incident = new InfrastructureIncident(id, description, distance, severity, users, specialCheckBox.isSelected());
                    break;
                }
                case "Search": {
                    int missing = Integer.parseInt(detail1Field.getText().trim());
                    double area = Double.parseDouble(detail2Field.getText().trim());
                    if (missing < 0 || area < 0) throw new IllegalArgumentException("Search values cannot be negative.");
                    incident = new SearchIncident(id, description, distance, severity, missing, area);
                    break;
                }
                case "Evacuation": {
                    int evacuees = Integer.parseInt(detail1Field.getText().trim());
                    if (evacuees < 0) throw new IllegalArgumentException("Evacuee count cannot be negative.");
                    incident = new EvacuationIncident(id, description, distance, severity, evacuees, specialCheckBox.isSelected());
                    break;
                }
                default:
                    throw new IllegalArgumentException("Invalid incident type.");
            }

            manager.addIncident(incident);
            outputArea.setText("Incident reported successfully!\n\nID: " + id
                    + "\nDescription: " + description + "\nType: " + type
                    + "\nDistance: " + distance + " km\nSeverity: " + severity);
            refreshSummary();
        } catch (NumberFormatException ex) {
            showError("Please enter valid numeric values in the required fields.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void showAllUnits() {
        StringBuilder text = new StringBuilder("========== ALL RESPONSE UNITS ==========\n\n");
        ArrayList<ResponseUnit> units = manager.getUnitsSortedByDistance();
        if (units.isEmpty()) text.append("No response units registered.\n");
        for (ResponseUnit unit : units) {
            text.append("ID: ").append(unit.getId())
                    .append("\nName: ").append(unit.getName())
                    .append("\nCapability: ").append(unit.getCapability())
                    .append("\nMaximum Speed: ").append(unit.getMaxSpeed())
                    .append("\nDistance Travelled: ").append(unit.getTotalDistanceTravelled())
                    .append("\nAvailable: ").append(unit.isAvailable())
                    .append("\nCompleted Incidents: ").append(unit.getCompletedIncidents())
                    .append("\n----------------------------------------\n");
        }
        outputArea.setText(text.toString());
    }

    private void showAllIncidents() {
        StringBuilder text = new StringBuilder("========== ALL INCIDENTS ==========\n\n");
        ArrayList<Incident> incidents = manager.getIncidentsSortedByPriority();
        if (incidents.isEmpty()) text.append("No incidents reported.\n");
        for (Incident incident : incidents) appendIncident(text, incident);
        outputArea.setText(text.toString());
    }

    private void showAvailableUnits() {
        StringBuilder text = new StringBuilder("========== AVAILABLE UNITS ==========\n\n");
        ArrayList<ResponseUnit> units = manager.getAvailableUnits();
        if (units.isEmpty()) text.append("No units are currently available.\n");
        for (ResponseUnit unit : units) {
            text.append("ID: ").append(unit.getId())
                    .append("\nName: ").append(unit.getName())
                    .append("\nCapability: ").append(unit.getCapability())
                    .append("\nMaximum Speed: ").append(unit.getMaxSpeed())
                    .append("\n----------------------------------------\n");
        }
        outputArea.setText(text.toString());
    }

    private void filterIncidents() {
        JRadioButton openButton = new JRadioButton("OPEN", true);
        JRadioButton assignedButton = new JRadioButton("ASSIGNED");
        JRadioButton resolvedButton = new JRadioButton("RESOLVED");
        ButtonGroup group = new ButtonGroup();
        group.add(openButton); group.add(assignedButton); group.add(resolvedButton);

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Select incident status:"));
        panel.add(openButton); panel.add(assignedButton); panel.add(resolvedButton);
        int result = JOptionPane.showConfirmDialog(this, panel, "Filter Incidents",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String status = openButton.isSelected() ? "OPEN"
                : assignedButton.isSelected() ? "ASSIGNED" : "RESOLVED";
        ArrayList<Incident> filtered = manager.getIncidentsByStatus(status);
        StringBuilder text = new StringBuilder("========== ").append(status)
                .append(" INCIDENTS ==========\n\n");
        if (filtered.isEmpty()) text.append("No incidents found with this status.\n");
        for (Incident incident : filtered) appendIncident(text, incident);
        outputArea.setText(text.toString());
    }

    private void appendIncident(StringBuilder text, Incident incident) {
        text.append("ID: ").append(incident.getId())
                .append("\nDescription: ").append(incident.getDescription())
                .append("\nSeverity: ").append(incident.getSeverity())
                .append("\nDistance: ").append(incident.getDistanceFromBase())
                .append("\nPriority: ").append(incident.getPriorityWeight())
                .append("\nStatus: ").append(incident.getStatus())
                .append("\nAssigned Unit: ").append(incident.getAssignedUnitId())
                .append("\n----------------------------------------\n");
    }

    private void previewDispatch() {
        String id = getIncidentId();
        if (id == null) return;
        String result = captureConsoleOutput(() -> manager.displayDispatchCandidates(id));
        outputArea.setText(result);
    }

    private void dispatchIncident() {
        String id = getIncidentId();
        if (id == null) return;
        try {
            ResponseUnit unit = manager.dispatchBestUnit(id);
            outputArea.setText("Dispatch successful!\nIncident ID: " + id
                    + "\nAssigned Unit: " + unit.getId() + " - " + unit.getName()
                    + "\n\n" + manager.generateReport());
            refreshSummary();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void resolveIncident() {
        String id = getIncidentId();
        if (id == null) return;
        if (activeResponses.containsKey(id)) {
            showError("A response simulation is running for incident " + id
                    + ". It will be resolved automatically when it finishes.");
            return;
        }
        try {
            String consoleText = captureConsoleOutput(() -> manager.resolveIncident(id));
            outputArea.setText("Resolution operation completed.\n" + consoleText
                    + "\nUpdated incident:\n");
            Incident incident = manager.findIncident(id);
            if (incident != null) {
                StringBuilder details = new StringBuilder();
                appendIncident(details, incident);
                outputArea.append(details.toString());
            }
            refreshSummary();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void startResponse() {
        String id = getIncidentId();
        if (id == null) return;
        String status = manager.getIncidentStatus(id);
        if (status == null) {
            showError("Incident " + id + " does not exist.");
            return;
        }
        if (activeResponses.containsKey(id)) {
            showError("A response simulation is already running for incident " + id + ".");
            return;
        }
        if (!"ASSIGNED".equals(status)) {
            showError("Incident " + id + " is " + status
                    + ". It must be dispatched (ASSIGNED) before a response can be started.");
            return;
        }
        Incident incident = manager.findIncident(id);
        long delayMillis = 2000L + 500L * incident.getSeverity();
        IncidentResponseTask task = new IncidentResponseTask(manager, id, delayMillis, responseListener);
        Thread thread = new Thread(task, "response-" + id);
        activeResponses.put(id, thread);
        updateResponseStatus();
        outputArea.append("\nIncident " + id + " assigned to " + incident.getAssignedUnitId()
                + ". Starting response simulation (" + delayMillis + " ms).\n");
        thread.start();
    }

    private void updateResponseStatus() {
        responseStatusLabel.setText("Active responses: " + activeResponses.size()
                + (activeResponses.isEmpty() ? "" : " " + activeResponses.keySet()));
    }

    private void interruptAllResponses() {
        for (Thread thread : new ArrayList<>(activeResponses.values())) {
            thread.interrupt();
        }
    }

    private boolean blockedByActiveResponses(String operation) {
        if (activeResponses.isEmpty()) return false;
        showError(operation + " is not allowed while " + activeResponses.size()
                + " response simulation(s) are running. Wait for them to finish.");
        return true;
    }

    private void finishResponse(String id, String message) {
        activeResponses.remove(id);
        outputArea.append(message);
        updateResponseStatus();
        refreshSummary();
    }

    private class SwingResponseListener implements ResponseListener {
        @Override
        public void onStarted(String incidentId) {
            SwingUtilities.invokeLater(() -> outputArea.append(
                    "Response simulation for " + incidentId + " started.\n"
                            + "Incident " + incidentId + " is being handled...\n"));
        }

        @Override
        public void onResolved(String incidentId) {
            SwingUtilities.invokeLater(() -> finishResponse(incidentId,
                    "Incident " + incidentId + " resolved.\n"));
        }

        @Override
        public void onInterrupted(String incidentId) {
            SwingUtilities.invokeLater(() -> finishResponse(incidentId,
                    "Response simulation for " + incidentId
                            + " was interrupted. The incident remains ASSIGNED.\n"));
        }

        @Override
        public void onFailed(String incidentId, String reason) {
            SwingUtilities.invokeLater(() -> finishResponse(incidentId,
                    "Response simulation for " + incidentId + " failed: " + reason + "\n"));
        }
    }

    private String getIncidentId() {
        String id = incidentIdField.getText().trim();
        if (id.isEmpty()) {
            id = JOptionPane.showInputDialog(this, "Enter Incident ID:", "Incident Operation",
                    JOptionPane.QUESTION_MESSAGE);
            if (id == null || id.trim().isEmpty()) return null;
            id = id.trim();
            incidentIdField.setText(id);
        }
        return id;
    }

    private void showSystemReport() {
        outputArea.setText(manager.generateReport());
    }

    private String captureConsoleOutput(Runnable action) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream oldOut = System.out;
        PrintStream newOut = new PrintStream(buffer);
        try {
            System.setOut(newOut);
            action.run();
        } catch (Exception ex) {
            byte[] errorBytes = ("Error: " + ex.getMessage() + System.lineSeparator()).getBytes();
            buffer.write(errorBytes, 0, errorBytes.length);
        } finally {
            System.setOut(oldOut);
            newOut.close();
        }
        return buffer.toString();
    }

    private void saveState() {
        String prefix = JOptionPane.showInputDialog(this,
                "Enter file prefix (example: emergency):", "Save State", JOptionPane.QUESTION_MESSAGE);
        if (prefix == null || prefix.trim().isEmpty()) return;
        if (blockedByActiveResponses("Save")) return;
        manager.saveState(prefix.trim());
        outputArea.setText("Save operation requested. Files:\n"
                + prefix.trim() + "_units.csv\n" + prefix.trim() + "_incidents.csv");
    }

    private void loadState() {
        String prefix = JOptionPane.showInputDialog(this,
                "Enter file prefix to load (example: emergency):", "Load State", JOptionPane.QUESTION_MESSAGE);
        if (prefix == null || prefix.trim().isEmpty()) return;
        if (blockedByActiveResponses("Load")) return;
        manager.loadState(prefix.trim());
        outputArea.setText("Load operation requested for prefix: " + prefix.trim()
                + "\n\n" + manager.generateReport());
        refreshSummary();
    }

    private void refreshSummary() {
        if (summaryPanel != null) summaryPanel.repaint();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input / Operation Error", JOptionPane.ERROR_MESSAGE);
    }

    private class StatusSummaryPanel extends JPanel {
        StatusSummaryPanel() {
            setBorder(BorderFactory.createTitledBorder("System Overview"));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                int total = manager.getUnitsSortedByDistance().size();
                int available = manager.getAvailableUnits().size();
                int busy = total - available;
                int open = manager.getIncidentsByStatus("OPEN").size();

                int x = 15;
                int y = 35;
                int barWidth = Math.max(40, getWidth() - 35);
                int barHeight = 18;
                int maxValue = Math.max(1, Math.max(total, open));

                drawBar(g2, "Available Units: " + available, available, maxValue,
                        x, y, barWidth, barHeight, new Color(55, 150, 85));
                drawBar(g2, "Busy Units: " + busy, busy, maxValue,
                        x, y + 42, barWidth, barHeight, new Color(220, 145, 45));
                drawBar(g2, "Open Incidents: " + open, open, maxValue,
                        x, y + 84, barWidth, barHeight, new Color(65, 120, 190));
            } finally {
                g2.dispose();
            }
        }

        private void drawBar(Graphics2D g2, String label, int value, int max,
                             int x, int y, int width, int height, Color color) {
            g2.setColor(Color.LIGHT_GRAY);
            g2.fillRoundRect(x, y, width, height, 8, 8);
            int filled = (int) (width * (value / (double) max));
            if (value > 0) {
                g2.setColor(color);
                g2.fillRoundRect(x, y, Math.max(4, filled), height, 8, 8);
            }
            g2.setColor(Color.BLACK);
            g2.drawString(label, x, y - 6);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            EmergencyResponseGUI gui = new EmergencyResponseGUI();
            gui.setVisible(true);
        });
    }
}

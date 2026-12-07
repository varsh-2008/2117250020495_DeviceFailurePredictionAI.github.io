
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Main extends JFrame {

    private final DeviceSimulator simulator = new DeviceSimulator();
    private final PredictionEngine prediction = new PredictionEngine();
    private final FailureAnalysis analysis = new FailureAnalysis();
    private final DeviceAnalytics analytics = new DeviceAnalytics();
    private final SmartAlert smartAlert = new SmartAlert();
    private final LiveGraph liveGraph = new LiveGraph();
    private final DataLogger dataLogger = new DataLogger();
    private final MaintenanceEngine maintenanceEngine = new MaintenanceEngine();
    private final ReportGenerator reportGenerator = new ReportGenerator();
    private final DeviceHealthScore healthEngine = new DeviceHealthScore();

    // ESP32 HARDWARE INTEGRATION
private final SerialReader serialReader = new SerialReader();
private boolean hardwareMode = false;

// ACS712 calibration
private double currentZeroVoltage = Double.NaN;
private double calibrationSum = 0;
private int calibrationSamples = 0;

    private final Timer timer;

    private int step = 0;
    private String selectedMode = "Normal";

    private double temperature = 0;
    private double vibration = 0;
    private double current = 0;
    private int risk = 0;
    private int health = 100;

    private final ArrayList<String[]> history = new ArrayList<>();

    private JLabel temperatureLabel, vibrationLabel, currentLabel;
    private JLabel statusLabel, riskLabel, predictionLabel, healthLabel;
    private JLabel totalLabel, normalLabel, warningLabel;
    private JLabel criticalLabel, faultCountLabel;
    private JLabel averageRiskLabel, reliabilityLabel;

    private JTextArea logArea, analysisArea;
    private JComboBox<String> modeBox;

    private final Color backgroundColor = new Color(17, 24, 39);
    private final Color cardColor = new Color(30, 41, 59);
    private final Color blueColor = new Color(59, 130, 246);
    private final Color greenColor = new Color(34, 197, 94);
    private final Color orangeColor = new Color(249, 115, 22);
    private final Color redColor = new Color(239, 68, 68);
    private final Color textColor = new Color(226, 232, 240);

    public Main() {

        setTitle("Device Failure Prediction AI");
        setSize(1300, 850);
        setMinimumSize(new Dimension(1150, 760));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(backgroundColor);
        setLayout(new BorderLayout(12, 12));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        timer = new Timer(1200, e -> updateSimulation());

        log("System initialized.");
        log("All monitoring modules loaded.");
        log("Select a simulation mode and press START.");
    }

    // HEADER
    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(backgroundColor);
        panel.setBorder(new EmptyBorder(18, 22, 8, 22));

        JLabel title = new JLabel("DEVICE FAILURE PREDICTION AI");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel subtitle = new JLabel(
            "Sensor monitoring • Failure prediction • Predictive maintenance"
        );
        subtitle.setForeground(new Color(148, 163, 184));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(backgroundColor);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(5));
        titleBox.add(subtitle);

        panel.add(titleBox, BorderLayout.WEST);

        JLabel indicator = new JLabel("● SYSTEM READY");
        indicator.setForeground(greenColor);
        indicator.setFont(new Font("Segoe UI", Font.BOLD, 13));

        panel.add(indicator, BorderLayout.EAST);

        return panel;
    }

    // MAIN CONTENT
    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBackground(backgroundColor);
        main.setBorder(new EmptyBorder(0, 18, 0, 18));

        main.add(createSensorCards(), BorderLayout.NORTH);
        main.add(createCenterPanel(), BorderLayout.CENTER);

        return main;
    }

    // SENSOR CARDS
    private JPanel createSensorCards() {

        JPanel panel = new JPanel(new GridLayout(1, 7, 10, 10));
        panel.setBackground(backgroundColor);

        temperatureLabel = createValueLabel("-- °C");
        vibrationLabel = createValueLabel("-- g");
        currentLabel = createValueLabel("-- A");
        statusLabel = createValueLabel("READY");
        riskLabel = createValueLabel("0%");
        predictionLabel = createValueLabel("WAITING");
        healthLabel = createValueLabel("100%");

        panel.add(createCard("TEMPERATURE", temperatureLabel, "Motor temperature"));
        panel.add(createCard("VIBRATION", vibrationLabel, "Mechanical vibration"));
        panel.add(createCard("CURRENT", currentLabel, "Electrical current"));
        panel.add(createCard("DEVICE STATUS", statusLabel, "Condition monitoring"));
        panel.add(createCard("FAILURE RISK", riskLabel, "Estimated risk score"));
        panel.add(createCard("PREDICTION", predictionLabel, "Failure prediction"));
        panel.add(createCard("DEVICE HEALTH", healthLabel, "Health score"));

        return panel;
    }

    private JLabel createValueLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 17));
        return label;
    }

    private JPanel createCard(String title, JLabel value, String description) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(cardColor);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(51, 65, 85), 1, true),
            new EmptyBorder(12, 9, 12, 9)
        ));

        JLabel heading = new JLabel(title);
        heading.setForeground(new Color(148, 163, 184));
        heading.setFont(new Font("Segoe UI", Font.BOLD, 10));

        JLabel desc = new JLabel(description);
        desc.setForeground(new Color(100, 116, 139));
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 9));

        card.add(heading);
        card.add(Box.createVerticalStrut(10));
        card.add(value);
        card.add(Box.createVerticalStrut(6));
        card.add(desc);

        return card;
    }

    // CENTER PANEL
    private JPanel createCenterPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 12));
        panel.setBackground(backgroundColor);

        panel.add(createGraphPanel());
        panel.add(createAnalysisPanel());

        return panel;
    }

    // LIVE GRAPH
    private JPanel createGraphPanel() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(cardColor);
        panel.setBorder(new CompoundBorder(
            new LineBorder(new Color(51, 65, 85), 1, true),
            new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel title = new JLabel("LIVE SENSOR TREND");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));

        liveGraph.setBackground(cardColor);

        panel.add(title, BorderLayout.NORTH);
        panel.add(liveGraph, BorderLayout.CENTER);

        return panel;
    }

    // FAILURE ANALYSIS
    private JPanel createAnalysisPanel() {

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(cardColor);
        panel.setBorder(new CompoundBorder(
            new LineBorder(new Color(51, 65, 85), 1, true),
            new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel title = new JLabel("FAILURE & MAINTENANCE ANALYSIS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));

        analysisArea = new JTextArea();
        analysisArea.setEditable(false);
        analysisArea.setLineWrap(true);
        analysisArea.setWrapStyleWord(true);
        analysisArea.setBackground(cardColor);
        analysisArea.setForeground(textColor);
        analysisArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        analysisArea.setText(
            "Waiting for sensor readings...\n\n" +
            "Start simulation to analyze device conditions."
        );

        JScrollPane scroll = new JScrollPane(analysisArea);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(cardColor);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // BOTTOM PANEL
    private JPanel createBottomPanel() {

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(backgroundColor);
        panel.setBorder(new EmptyBorder(0, 18, 18, 18));

        panel.add(createAnalyticsPanel(), BorderLayout.NORTH);
        panel.add(createControlsAndLog(), BorderLayout.CENTER);

        return panel;
    }

    // ANALYTICS
    private JPanel createAnalyticsPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 7, 10, 10));
        panel.setBackground(backgroundColor);

        totalLabel = createAnalyticsLabel("0");
        normalLabel = createAnalyticsLabel("0");
        warningLabel = createAnalyticsLabel("0");
        criticalLabel = createAnalyticsLabel("0");
        faultCountLabel = createAnalyticsLabel("0");
        averageRiskLabel = createAnalyticsLabel("0%");
        reliabilityLabel = createAnalyticsLabel("100%");

        panel.add(createAnalyticsCard("TOTAL READINGS", totalLabel));
        panel.add(createAnalyticsCard("NORMAL", normalLabel));
        panel.add(createAnalyticsCard("WARNING", warningLabel));
        panel.add(createAnalyticsCard("CRITICAL", criticalLabel));
        panel.add(createAnalyticsCard("FAULT EVENTS", faultCountLabel));
        panel.add(createAnalyticsCard("AVERAGE RISK", averageRiskLabel));
        panel.add(createAnalyticsCard("RELIABILITY", reliabilityLabel));

        return panel;
    }

    private JLabel createAnalyticsLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        return label;
    }

    private JPanel createAnalyticsCard(String title, JLabel value) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(cardColor);
        panel.setBorder(new CompoundBorder(
            new LineBorder(new Color(51, 65, 85), 1, true),
            new EmptyBorder(9, 10, 9, 10)
        ));

        JLabel heading = new JLabel(title);
        heading.setForeground(new Color(148, 163, 184));
        heading.setFont(new Font("Segoe UI", Font.BOLD, 9));

        panel.add(heading);
        panel.add(Box.createVerticalStrut(6));
        panel.add(value);

        return panel;
    }

    // CONTROLS AND LOG
    private JPanel createControlsAndLog() {

        JPanel panel = new JPanel(new BorderLayout(12, 8));
        panel.setBackground(backgroundColor);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 5));
        controls.setBackground(backgroundColor);

        modeBox = new JComboBox<>(
            new String[]{"Normal", "Developing Fault", "Critical"}
        );

        modeBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JButton startButton = createButton("START", greenColor);
        JButton stopButton = createButton("STOP", orangeColor);
        JButton resetButton = createButton("RESET", redColor);
        JButton saveButton = createButton("SAVE CSV", blueColor);
        JButton historyButton = createButton("VIEW HISTORY", new Color(124, 58, 237));
        JButton reportButton = createButton("HEALTH REPORT", new Color(8, 145, 178));

        startButton.addActionListener(e -> startSimulation());
        stopButton.addActionListener(e -> stopSimulation());
        resetButton.addActionListener(e -> resetSimulation());
        saveButton.addActionListener(e -> saveCSV());
        historyButton.addActionListener(e -> showHistory());
        reportButton.addActionListener(e -> generateHealthReport());

        JLabel modeLabel = new JLabel("Mode:");
        modeLabel.setForeground(Color.WHITE);

        controls.add(modeLabel);
        controls.add(modeBox);
        controls.add(startButton);
        controls.add(stopButton);
        controls.add(resetButton);
        controls.add(saveButton);
        controls.add(historyButton);
        controls.add(reportButton);
        JButton hardwareButton = createButton("CONNECT ESP32", new Color(14, 165, 233));
hardwareButton.addActionListener(e -> toggleHardwareConnection(hardwareButton));
controls.add(hardwareButton);

        JPanel logPanel = new JPanel(new BorderLayout(5, 5));
        logPanel.setBackground(cardColor);
        logPanel.setBorder(new CompoundBorder(
            new LineBorder(new Color(51, 65, 85), 1, true),
            new EmptyBorder(8, 10, 8, 10)
        ));

        JLabel logTitle = new JLabel("SYSTEM EVENT LOG");
        logTitle.setForeground(Color.WHITE);
        logTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));

        logArea = new JTextArea(4, 30);
        logArea.setEditable(false);
        logArea.setBackground(new Color(15, 23, 42));
        logArea.setForeground(new Color(148, 163, 184));
        logArea.setFont(new Font("Consolas", Font.PLAIN, 11));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(null);

        logPanel.add(logTitle, BorderLayout.NORTH);
        logPanel.add(scroll, BorderLayout.CENTER);

        panel.add(controls, BorderLayout.NORTH);
        panel.add(logPanel, BorderLayout.CENTER);

        return panel;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFont(new Font("Segoe UI", Font.BOLD, 10));
        button.setBorder(new EmptyBorder(8, 12, 8, 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return button;
    }

    // START SIMULATION
    private void startSimulation() {
        if (serialReader.isConnected()) {
    log("Disconnect ESP32 before starting simulation.");
    return;
}

        selectedMode = (String) modeBox.getSelectedItem();

        if (!timer.isRunning()) {
            timer.start();
            log("Simulation started: " + selectedMode);
        }
    }

    // STOP SIMULATION
    private void stopSimulation() {

        if (timer.isRunning()) {
            timer.stop();
            log("Simulation stopped.");
        }
    }

    // SIMULATION UPDATE
   
private void updateSimulation() {

    int nextStep = step + 1;

    DeviceSimulator.SensorData data =
        simulator.generateData(selectedMode, nextStep);

    processReading(
        data.temperature(),
        data.vibration(),
        data.current()
    );
}

private void processReading(
        double newTemperature,
        double newVibration,
        double newCurrent) {

    step++;

    temperature = newTemperature;
    vibration = newVibration;
    current = newCurrent;

    risk = prediction.calculateRisk(temperature, vibration, current);

    health = healthEngine.calculateHealth(risk);

    String predicted = prediction.predict(risk);
    String reason = prediction.getReason(temperature, vibration, current);
    String fault = analysis.identifyFault(temperature, vibration, current);
    String recommendation = analysis.recommendation(fault);

    String status;

    if (risk >= 75) {
        status = "CRITICAL";
    } else if (risk >= 40) {
        status = "WARNING";
    } else {
        status = "NORMAL";
    }

    String maintenanceStatus =
        maintenanceEngine.getMaintenanceStatus(risk);

    String maintenanceSchedule =
        maintenanceEngine.getMaintenanceSchedule(risk);

    String maintenanceAction =
        maintenanceEngine.getMaintenanceAction(fault);

    String alert = smartAlert.check(
        temperature, vibration, current, risk
    );

    if (!alert.isEmpty()) {
        log(alert);
    }

    updateLabels(status, predicted);

    updateAnalysis(
        status, predicted, reason, fault,
        recommendation, maintenanceStatus,
        maintenanceSchedule, maintenanceAction
    );

    liveGraph.addReading(
        temperature, vibration, current, risk
    );

    dataLogger.log(
        temperature, vibration, current,
        risk, status, fault
    );

    analytics.record(status, risk);
    updateAnalyticsLabels();

    saveHistory(status, predicted, fault);
}

private void toggleHardwareConnection(JButton button) {
    if (serialReader.isConnected()) {
        serialReader.disconnect();
        hardwareMode = false;
        button.setText("CONNECT ESP32");
        log("ESP32 disconnected.");
        return;
    }

    timer.stop();
    calibrationSum = 0;
    calibrationSamples = 0;
    currentZeroVoltage = Double.NaN;

    boolean connected = serialReader.connect(
        "COM3",
        data -> SwingUtilities.invokeLater(() -> handleHardwareData(data)),
        status -> SwingUtilities.invokeLater(() -> log(status))
    );

    if (connected) {
        hardwareMode = true;
        button.setText("DISCONNECT ESP32");
    }
}

private void handleHardwareData(SerialReader.SensorData data) {

    // Calibrate ACS712 using the first 20 readings
    if (Double.isNaN(currentZeroVoltage)) {
        calibrationSum += data.currentVoltage;
        calibrationSamples++;

        if (calibrationSamples >= 20) {
            currentZeroVoltage = calibrationSum / calibrationSamples;
            log("ACS712 calibration completed: "
                    + String.format("%.3f V", currentZeroVoltage));
        }
        return;
    }

    // Convert voltage difference into approximate current
    double currentAmps =
            Math.abs(data.currentVoltage - currentZeroVoltage) / 0.185;

    processReading(
        data.temperature,
        data.vibration,
        currentAmps
    );
}
    // UPDATE SENSOR LABELS
    private void updateLabels(String status, String predicted) {

        temperatureLabel.setText(String.format("%.1f °C", temperature));
        vibrationLabel.setText(String.format("%.3f g", vibration));
        currentLabel.setText(String.format("%.2f A", current));
        statusLabel.setText(status);
        riskLabel.setText(risk + "%");
        predictionLabel.setText(predicted);
        healthLabel.setText(health + "%");

        Color statusColor;

        switch (status) {
            case "CRITICAL" -> statusColor = redColor;
            case "WARNING" -> statusColor = orangeColor;
            default -> statusColor = greenColor;
        }

        statusLabel.setForeground(statusColor);
        riskLabel.setForeground(statusColor);
        predictionLabel.setForeground(statusColor);

        if (health >= 75) {
            healthLabel.setForeground(greenColor);
        } else if (health >= 40) {
            healthLabel.setForeground(orangeColor);
        } else {
            healthLabel.setForeground(redColor);
        }
    }

    // FAILURE & MAINTENANCE ANALYSIS
    private void updateAnalysis(
        String status,
        String predicted,
        String reason,
        String fault,
        String recommendation,
        String maintenanceStatus,
        String maintenanceSchedule,
        String maintenanceAction) {

        analysisArea.setText(
            "DEVICE CONDITION\n" +
            "------------------------------------\n" +
            status + "\n\n" +

            "FAILURE RISK\n" +
            "------------------------------------\n" +
            risk + "%\n\n" +

            "DEVICE HEALTH\n" +
            "------------------------------------\n" +
            health + "% - " + healthEngine.getHealthStatus(health) + "\n" +
            healthEngine.getHealthAdvice(health) + "\n\n" +

            "PREDICTION\n" +
            "------------------------------------\n" +
            predicted + "\n\n" +

            "DETECTION REASON\n" +
            "------------------------------------\n" +
            reason + "\n\n" +

            "IDENTIFIED FAULT\n" +
            "------------------------------------\n" +
            fault + "\n\n" +

            "RECOMMENDATION\n" +
            "------------------------------------\n" +
            recommendation + "\n\n" +

            "MAINTENANCE STATUS\n" +
            "------------------------------------\n" +
            maintenanceStatus + "\n" +
            maintenanceSchedule + "\n\n" +

            "MAINTENANCE ACTION\n" +
            "------------------------------------\n" +
            maintenanceAction
        );

        analysisArea.setCaretPosition(0);
    }

    // ANALYTICS
    private void updateAnalyticsLabels() {

        totalLabel.setText(String.valueOf(analytics.getTotalReadings()));
        normalLabel.setText(String.valueOf(analytics.getNormalCount()));
        warningLabel.setText(String.valueOf(analytics.getWarningCount()));
        criticalLabel.setText(String.valueOf(analytics.getCriticalCount()));
        faultCountLabel.setText(String.valueOf(analytics.getFaultCount()));

        averageRiskLabel.setText(
            String.format("%.1f%%", analytics.getAverageRisk())
        );

        reliabilityLabel.setText(
            String.format("%.1f%%", analytics.getReliability())
        );
    }

    // HISTORY
    private void saveHistory(String status, String predicted, String fault) {

        String time = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("HH:mm:ss")
        );

        history.add(new String[]{
            time,
            String.format("%.2f", temperature),
            String.format("%.3f", vibration),
            String.format("%.2f", current),
            String.valueOf(risk),
            String.valueOf(health),
            status,
            predicted,
            fault
        });
    }

    // VIEW HISTORY
    private void showHistory() {

        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No history available yet.");
            return;
        }

        String[] columns = {
            "Time", "Temperature", "Vibration", "Current",
            "Risk", "Health", "Status", "Prediction", "Fault"
        };

        JTable table = new JTable(
            history.toArray(new String[0][]), columns
        );

        table.setRowHeight(24);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(1050, 350));

        JOptionPane.showMessageDialog(
            this, scroll, "Device Reading History",
            JOptionPane.PLAIN_MESSAGE
        );
    }

    // CSV EXPORT
    private void saveCSV() {

        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No readings to export.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Device History");
        chooser.setSelectedFile(new File("DeviceFailureReport.csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {

            writer.println(
                "Time,Temperature,Vibration,Current,Risk,Health,Status,Prediction,Fault"
            );

            for (String[] row : history) {

                for (int i = 0; i < row.length; i++) {

                    writer.print(
                        "\"" + row[i].replace("\"", "\"\"") + "\""
                    );

                    if (i < row.length - 1) {
                        writer.print(",");
                    }
                }

                writer.println();
            }

            JOptionPane.showMessageDialog(
                this,
                "CSV exported successfully!\n" + file.getAbsolutePath()
            );

            log("CSV report exported.");

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Error saving CSV: " + ex.getMessage(),
                "Export Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // HEALTH REPORT
    private void generateHealthReport() {

        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Start simulation and collect readings first."
            );
            return;
        }

        String fault = analysis.identifyFault(
            temperature, vibration, current
        );

        String maintenanceStatus =
            maintenanceEngine.getMaintenanceStatus(risk);

        String recommendation =
            analysis.recommendation(fault);

        String maintenanceAction =
            maintenanceEngine.getMaintenanceAction(fault);

        String completeRecommendation =
            recommendation + "\n" + maintenanceAction +
            "\n" + maintenanceEngine.getMaintenanceSchedule(risk);

        reportGenerator.generateReport(
            temperature,
            vibration,
            current,
            risk,
            prediction.predict(risk),
            fault,
            maintenanceStatus,
            completeRecommendation
        );

        log("Device health report generated.");

        JOptionPane.showMessageDialog(
            this,
            "Device health report generated!\n\n" +
            "File: DeviceHealthReport.txt\n" +
            "Health: " + health + "%\n" +
            "Risk: " + risk + "%",
            "Report Generated",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // RESET
    private void resetSimulation() {

        timer.stop();

        step = 0;
        temperature = 0;
        vibration = 0;
        current = 0;
        risk = 0;
        health = 100;

        history.clear();
        analytics.reset();
        liveGraph.clearGraph();
        dataLogger.clear();
        smartAlert.reset();

        temperatureLabel.setText("-- °C");
        vibrationLabel.setText("-- g");
        currentLabel.setText("-- A");

        statusLabel.setText("READY");
        riskLabel.setText("0%");
        predictionLabel.setText("WAITING");
        healthLabel.setText("100%");

        statusLabel.setForeground(Color.WHITE);
        riskLabel.setForeground(Color.WHITE);
        predictionLabel.setForeground(Color.WHITE);
        healthLabel.setForeground(Color.WHITE);

        analysisArea.setText(
            "Simulation reset.\nWaiting for sensor readings..."
        );

        updateAnalyticsLabels();

        log("All monitoring data reset.");
    }

    // EVENT LOG
    private void log(String message) {

        if (logArea == null) {
            return;
        }

        String time = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("HH:mm:ss")
        );

        logArea.append("[" + time + "] " + message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    // MAIN
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }

}

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReportGenerator {

    public void generateReport(
            double temperature,
            double vibration,
            double current,
            int risk,
            String prediction,
            String fault,
            String maintenanceStatus,
            String recommendation) {

        String time = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        String fileName = "DeviceHealthReport.txt";

        try (FileWriter writer = new FileWriter(fileName)) {

            writer.write("========================================\n");
            writer.write("    DEVICE FAILURE PREDICTION AI REPORT\n");
            writer.write("========================================\n\n");

            writer.write("Report Generated: " + time + "\n\n");

            writer.write("---- SENSOR DATA ----\n");
            writer.write("Temperature: " + temperature + " °C\n");
            writer.write("Vibration: " + vibration + "\n");
            writer.write("Current: " + current + " A\n\n");

            writer.write("---- DEVICE HEALTH ----\n");
            writer.write("Failure Risk: " + risk + "%\n");
            writer.write("Prediction: " + prediction + "\n");
            writer.write("Detected Fault: " + fault + "\n");
            writer.write("Maintenance Status: " + maintenanceStatus + "\n\n");

            writer.write("---- RECOMMENDATION ----\n");
            writer.write(recommendation + "\n\n");

            writer.write("========================================\n");
            writer.write("          END OF REPORT\n");
            writer.write("========================================\n");

            System.out.println("Report generated successfully!");
            System.out.println("File saved: " + fileName);

        } catch (IOException e) {
            System.out.println("Report generation failed: " + e.getMessage());
        }
    }
}
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class DataLogger {

    private final ArrayList<String> records = new ArrayList<>();

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void log(double temperature, double vibration,
                    double current, int risk, String status, String fault) {

        String time = LocalDateTime.now().format(formatter);

        String record = time + "," + temperature + "," + vibration + ","
                + current + "," + risk + "," + status + "," + fault;

        records.add(record);
    }

    public ArrayList<String> getRecords() {
        return records;
    }

    public int getRecordCount() {
        return records.size();
    }

    public void exportCSV() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("device_failure_history.csv"))) {

            writer.println("Timestamp,Temperature,Vibration,Current,Risk,Status,Fault");

            for (String record : records) {
                writer.println(record);
            }

            System.out.println("History exported successfully!");

        } catch (IOException e) {
            System.out.println("Error saving history: " + e.getMessage());
        }
    }

    public void clear() {
        records.clear();
    }
}
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HardwareConnector {

    private BufferedReader reader;
    private ExecutorService executor;
    private boolean connected = false;

    public void connect(String portName) {
        System.out.println("Connecting to ESP32 on " + portName);

        executor = Executors.newSingleThreadExecutor();

        executor.execute(() -> {
            try {
                Process process = new ProcessBuilder(
                    "cmd", "/c", "mode", portName,
                    "BAUD=115200", "PARITY=N", "DATA=8", "STOP=1"
                ).start();

                process.waitFor();

                Process serialProcess = new ProcessBuilder(
                    "powershell", "-Command",
                    "$port = New-Object System.IO.Ports.SerialPort '" +
                    portName + "',115200,None,8,one; " +
                    "$port.Open(); " +
                    "while($port.IsOpen){ " +
                    "$line=$port.ReadLine(); Write-Output $line }"
                ).start();

                reader = new BufferedReader(
                    new InputStreamReader(serialProcess.getInputStream())
                );

                connected = true;

                String line;
                while ((line = reader.readLine()) != null) {
                    processSensorData(line);
                }

            } catch (Exception e) {
                System.out.println("Hardware connection error: " + e.getMessage());
                connected = false;
            }
        });
    }

    private void processSensorData(String line) {
        try {
            if (!line.startsWith("TEMP:")) return;

            String[] parts = line.split(",");

            double temperature = Double.parseDouble(parts[0].split(":")[1]);
            double vibration = Double.parseDouble(parts[1].split(":")[1]);
            double current = Double.parseDouble(parts[2].split(":")[1]);

            System.out.println("LIVE SENSOR DATA");
            System.out.println("Temperature: " + temperature);
            System.out.println("Vibration: " + vibration);
            System.out.println("Current: " + current);

        } catch (Exception e) {
            System.out.println("Invalid sensor data received");
        }
    }

    public boolean isConnected() {
        return connected;
    }

    public void disconnect() {
        connected = false;

        try {
            if (reader != null) reader.close();
            if (executor != null) executor.shutdownNow();
        } catch (IOException e) {
            System.out.println("Disconnect error");
        }

        System.out.println("ESP32 disconnected");
    }
}
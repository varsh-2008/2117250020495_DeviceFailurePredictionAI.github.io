
import com.fazecast.jSerialComm.SerialPort;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.function.Consumer;

public class SerialReader {

    private SerialPort serialPort;
    private Thread readerThread;
    private volatile boolean running = false;

    public static class SensorData {
        public final double temperature;
        public final double vibration;
        public final double currentVoltage;

        public SensorData(double temperature,
                          double vibration,
                          double currentVoltage) {
            this.temperature = temperature;
            this.vibration = vibration;
            this.currentVoltage = currentVoltage;
        }
    }

    public boolean connect(
            String portName,
            Consumer<SensorData> onData,
            Consumer<String> onStatus) {

        serialPort = SerialPort.getCommPort(portName);

        serialPort.setBaudRate(115200);
        serialPort.setNumDataBits(8);
        serialPort.setNumStopBits(SerialPort.ONE_STOP_BIT);
        serialPort.setParity(SerialPort.NO_PARITY);
        serialPort.setComPortTimeouts(
            SerialPort.TIMEOUT_READ_SEMI_BLOCKING,
            1000, 0
        );

        if (!serialPort.openPort()) {
            onStatus.accept("Unable to open " + portName);
            return false;
        }

        running = true;
        onStatus.accept("Connected to ESP32: " + portName);

        readerThread = new Thread(() -> {

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(serialPort.getInputStream()))) {

                String line;

                while (running && (line = reader.readLine()) != null) {

                    try {
                        String[] values = line.trim().split(",");

                        if (values.length != 3) {
                            continue;
                        }

                        double temperature =
                            Double.parseDouble(values[0]);

                        double vibration =
                            Double.parseDouble(values[1]);

                        double currentVoltage =
                            Double.parseDouble(values[2]);

                        if (temperature < 0 ||
                            !Double.isFinite(vibration) ||
                            !Double.isFinite(currentVoltage)) {
                            continue;
                        }

                        onData.accept(new SensorData(
                            temperature,
                            vibration,
                            currentVoltage
                        ));

                    } catch (NumberFormatException ignored) {
                        // Ignore invalid serial lines
                    }
                }

            } catch (Exception e) {
                if (running) {
                    onStatus.accept(
                        "Serial error: " + e.getMessage()
                    );
                }
            }
        });

        readerThread.setDaemon(true);
        readerThread.start();

        return true;
    }

    public void disconnect() {

        running = false;

        if (serialPort != null && serialPort.isOpen()) {
            serialPort.closePort();
        }
    }

    public boolean isConnected() {
        return serialPort != null && serialPort.isOpen();
    }
}

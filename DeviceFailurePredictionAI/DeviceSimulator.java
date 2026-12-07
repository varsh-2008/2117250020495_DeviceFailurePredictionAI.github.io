
import java.util.Random;

public class DeviceSimulator {

    private final Random random = new Random();

    public SensorData generateData(String mode, int step) {

        double temperature;
        double vibration;
        double current;

        switch (mode) {

            case "Normal" -> {
                temperature = 30 + random.nextDouble() * 10;
                vibration = 0.10 + random.nextDouble() * 0.15;
                current = 0.8 + random.nextDouble() * 0.5;
            }

            case "Developing Fault" -> {
                temperature = 48 + step * 0.65 + random.nextDouble() * 4;
                vibration = 0.25 + step * 0.015 + random.nextDouble() * 0.1;
                current = 1.2 + step * 0.035 + random.nextDouble() * 0.25;
            }

            case "Critical" -> {
                temperature = 78 + random.nextDouble() * 15;
                vibration = 0.85 + random.nextDouble() * 0.14;
                current = 2.8 + random.nextDouble() * 1.2;
            }

            default -> {
                temperature = 30;
                vibration = 0.1;
                current = 1.0;
            }
        }

        return new SensorData(temperature, vibration, current);
    }

    public record SensorData(double temperature, double vibration, double current) {
    }
}

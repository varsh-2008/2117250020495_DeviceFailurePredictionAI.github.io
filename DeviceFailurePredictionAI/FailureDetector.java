public class FailureDetector {

    public String detect(DeviceSimulator.SensorData data) {

        if (data.temperature() >= 80 || data.vibration() >= 0.90
                || data.current() >= 3.0) {
            return "CRITICAL";
        }

        if (data.temperature() >= 60 || data.vibration() >= 0.60
                || data.current() >= 2.0) {
            return "WARNING";
        }

        return "NORMAL";
    }
}
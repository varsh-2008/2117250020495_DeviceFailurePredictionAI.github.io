
public class PredictionEngine {

    private double temperatureRisk(double temperature) {
        return normalize(temperature, 35, 80) * 40;
    }

    private double vibrationRisk(double vibration) {
        return normalize(vibration, 0.05, 0.50) * 60;
    }

    private double currentRisk(double current) {
        return normalize(current, 1.2, 3.0) * 25;
    }

    private double normalize(double value, double normal, double critical) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return 0;
        }

        return Math.max(0, Math.min(1,
                (value - normal) / (critical - normal)));
    }

    public int calculateRisk(double temperature, double vibration, double current) {

        double risk =
                temperatureRisk(temperature) +
                vibrationRisk(vibration) +
                currentRisk(current);

        // Match Java prediction with hardware LED thresholds
        if (vibration >= 0.50) {
            risk = Math.max(risk, 75);
        } else if (vibration >= 0.10) {
            risk = Math.max(risk, 40);
        }

        return (int) Math.round(Math.min(100, Math.max(0, risk)));
    }

    public String predict(int risk) {
        if (risk >= 75) {
            return "CRITICAL";
        } else if (risk >= 40) {
            return "WARNING";
        } else {
            return "NORMAL";
        }
    }

    public String getReason(double temperature, double vibration, double current) {

        StringBuilder reason = new StringBuilder();

        if (temperature >= 80) {
            reason.append("Critical temperature");
        } else if (temperature >= 60) {
            reason.append("High temperature");
        }

        if (vibration >= 0.50) {
            addReason(reason, "Critical vibration");
        } else if (vibration >= 0.10) {
            addReason(reason, "Abnormal vibration");
        }

        if (current >= 3.0) {
            addReason(reason, "Critical electrical current");
        } else if (current >= 2.0) {
            addReason(reason, "High electrical current");
        }

        if (reason.length() == 0) {
            return "Device operating within normal range";
        }

        return reason.toString();
    }

    private void addReason(StringBuilder reason, String message) {
        if (reason.length() > 0) {
            reason.append(", ");
        }

        reason.append(message);
    }
}

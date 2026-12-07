public class DeviceHealthScore {

    public int calculateHealth(int risk) {
        return Math.max(0, Math.min(100, 100 - risk));
    }

    public String getHealthStatus(int health) {
        if (health >= 90) {
            return "EXCELLENT";
        } else if (health >= 75) {
            return "GOOD";
        } else if (health >= 50) {
            return "FAIR";
        } else if (health >= 25) {
            return "POOR";
        } else {
            return "CRITICAL";
        }
    }

    public String getHealthAdvice(int health) {
        if (health >= 90) {
            return "Device is operating in excellent condition.";
        } else if (health >= 75) {
            return "Device is healthy. Continue regular monitoring.";
        } else if (health >= 50) {
            return "Monitor sensor readings and schedule inspection.";
        } else if (health >= 25) {
            return "Device condition is deteriorating. Maintenance recommended.";
        } else {
            return "Immediate inspection required. Stop if unsafe.";
        }
    }
}
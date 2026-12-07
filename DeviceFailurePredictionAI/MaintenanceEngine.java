public class MaintenanceEngine {

    public String getMaintenanceStatus(int risk) {
        if (risk >= 90) {
            return "IMMEDIATE MAINTENANCE";
        } else if (risk >= 75) {
            return "MAINTENANCE REQUIRED";
        } else if (risk >= 40) {
            return "INSPECTION ADVISED";
        } else {
            return "DEVICE HEALTHY";
        }
    }

    public String getMaintenanceSchedule(int risk) {
        if (risk >= 90) {
            return "Stop device. Inspect immediately.";
        } else if (risk >= 75) {
            return "Inspect within 24 hours.";
        } else if (risk >= 40) {
            return "Schedule inspection within 7 days.";
        } else {
            return "Next routine maintenance in 30 days.";
        }
    }

    public String getMaintenanceAction(String fault) {
        return switch (fault) {
            case "Overheating Fault" ->
                "Clean cooling vents and inspect motor temperature.";
            case "Excessive Vibration Fault" ->
                "Inspect bearings, alignment and mounting.";
            case "Electrical Overload" ->
                "Inspect wiring, power supply and motor load.";
            case "Possible Motor Stress" ->
                "Reduce load and inspect motor condition.";
            case "Mechanical Instability" ->
                "Tighten mounting and check alignment.";
            case "Abnormal Temperature" ->
                "Check cooling and temperature sensor.";
            case "High Current Consumption" ->
                "Check electrical connections and load.";
            case "Overheating + Excessive Vibration" ->
                "Stop device and perform complete inspection.";
            default ->
                "Continue monitoring and follow routine maintenance.";
        };
    }

    public String getMaintenanceReport(int risk, String fault) {
        return "MAINTENANCE REPORT\n"
                + "-------------------------\n"
                + "Status: " + getMaintenanceStatus(risk) + "\n"
                + "Schedule: " + getMaintenanceSchedule(risk) + "\n"
                + "Detected Fault: " + fault + "\n"
                + "Recommended Action: " + getMaintenanceAction(fault);
    }
}
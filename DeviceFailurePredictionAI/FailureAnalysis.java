
import java.util.ArrayList;
import java.util.List;

public class FailureAnalysis {

    public String identifyFault(double temperature, double vibration, double current) {

        List<String> faults = new ArrayList<>();

        if (temperature >= 80) {
            faults.add("Overheating Fault");
        } else if (temperature >= 60) {
            faults.add("Abnormal Temperature");
        }

        if (vibration >= 0.90) {
            faults.add("Excessive Vibration Fault");
        } else if (vibration >= 0.60) {
            faults.add("Mechanical Instability");
        }

        if (current >= 3.0) {
            faults.add("Electrical Overload");
        } else if (current >= 2.0) {
            faults.add("High Current Consumption");
        }

        if (temperature >= 60 && current >= 2.0) {
            faults.add("Possible Motor Stress");
        }

        if (faults.isEmpty()) {
            return "No Significant Fault";
        }

        return String.join(" + ", faults);
    }

    public String recommendation(String fault) {

        if (fault == null || fault.equals("No Significant Fault")) {
            return "Continue normal monitoring and routine maintenance.";
        }

        List<String> recommendations = new ArrayList<>();

        if (fault.contains("Overheating")) {
            recommendations.add("Stop device if temperature continues rising. Inspect cooling and airflow.");
        }

        if (fault.contains("Vibration") || fault.contains("Mechanical Instability")) {
            recommendations.add("Inspect bearings, mounting, alignment and loose components.");
        }

        if (fault.contains("Electrical Overload") ||
            fault.contains("High Current")) {
            recommendations.add("Inspect power supply, wiring and electrical load.");
        }

        if (fault.contains("Motor Stress")) {
            recommendations.add("Inspect motor load, temperature and operating conditions.");
        }

        if (fault.contains("Abnormal Temperature")) {
            recommendations.add("Monitor temperature and check the cooling system.");
        }

        if (recommendations.isEmpty()) {
            return "Continue monitoring and schedule maintenance inspection.";
        }

        return String.join("\n", recommendations);
    }
}

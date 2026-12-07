
public class DeviceAnalytics {

    private int totalReadings;
    private int normalCount;
    private int warningCount;
    private int criticalCount;
    private int faultCount;
    private int totalRisk;

    public void record(String status, int risk) {

        totalReadings++;
        totalRisk += risk;

        switch (status) {
            case "NORMAL" -> normalCount++;
            case "WARNING" -> warningCount++;
            case "CRITICAL" -> criticalCount++;
        }

        if (!status.equals("NORMAL")) {
            faultCount++;
        }
    }

    public int getTotalReadings() {
        return totalReadings;
    }

    public int getNormalCount() {
        return normalCount;
    }

    public int getWarningCount() {
        return warningCount;
    }

    public int getCriticalCount() {
        return criticalCount;
    }

    public int getFaultCount() {
        return faultCount;
    }

    public double getAverageRisk() {
        return totalReadings == 0 ? 0 : (double) totalRisk / totalReadings;
    }

    public double getReliability() {
        return totalReadings == 0 ? 100 :
                (double) normalCount / totalReadings * 100;
    }

    public void reset() {

        totalReadings = 0;
        normalCount = 0;
        warningCount = 0;
        criticalCount = 0;
        faultCount = 0;
        totalRisk = 0;
    }
}


import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SmartAlert {

    private final ArrayList<String> alerts = new ArrayList<>();
    private final Map<String, Long> lastAlertTimes = new HashMap<>();

    private static final long ALERT_COOLDOWN = 30_000;

    public String check(double temperature, double vibration,
                        double current, int risk) {

        String alert = "";

        if (risk >= 90) {
            alert = "EMERGENCY: Device failure risk extremely high!";
        } else if (temperature >= 85) {
            alert = "ALERT: Critical overheating detected!";
        } else if (vibration >= 0.95) {
            alert = "ALERT: Extreme vibration detected!";
        } else if (current >= 3.5) {
            alert = "ALERT: Electrical overload detected!";
        } else if (risk >= 75) {
            alert = "WARNING: Critical device condition!";
        }

        if (alert.isEmpty()) {
            return "";
        }

        long now = System.currentTimeMillis();
        Long lastTime = lastAlertTimes.get(alert);

        if (lastTime == null || now - lastTime >= ALERT_COOLDOWN) {
            alerts.add(alert);
            lastAlertTimes.put(alert, now);
            return alert;
        }

        return "";
    }

    public ArrayList<String> getAlerts() {
        return alerts;
    }

    public void reset() {
        alerts.clear();
        lastAlertTimes.clear();
    }
}

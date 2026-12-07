import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class LiveGraph extends JPanel {

    private final ArrayList<Double> temperature = new ArrayList<>();
    private final ArrayList<Double> vibration = new ArrayList<>();
    private final ArrayList<Double> current = new ArrayList<>();
    private final ArrayList<Double> risk = new ArrayList<>();

    private static final int MAX_POINTS = 60;

    public LiveGraph() {
        setBackground(new Color(18, 24, 38));
        setPreferredSize(new Dimension(700, 300));
    }

    public void addReading(double temp, double vib, double curr, int riskValue) {
        addPoint(temperature, temp);
        addPoint(vibration, vib);
        addPoint(current, curr);
        addPoint(risk, riskValue);
        repaint();
    }

    private void addPoint(ArrayList<Double> list, double value) {
        list.add(value);
        if (list.size() > MAX_POINTS) {
            list.remove(0);
        }
    }

    public void clearGraph() {
        temperature.clear();
        vibration.clear();
        current.clear();
        risk.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        int left = 60;
        int right = getWidth() - 25;
        int top = 45;
        int bottom = getHeight() - 45;

        g2.setColor(new Color(42, 51, 68));

        for (int i = 0; i <= 5; i++) {
            int y = top + (bottom - top) * i / 5;
            g2.drawLine(left, y, right, y);
        }

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2.drawString("LIVE SENSOR TREND", left, 25);

        drawLine(g2, temperature, new Color(255, 100, 100), 100, left, right, top, bottom);
        drawLine(g2, vibration, new Color(255, 200, 70), 1, left, right, top, bottom);
        drawLine(g2, current, new Color(80, 180, 255), 5, left, right, top, bottom);
        drawLine(g2, risk, new Color(180, 100, 255), 100, left, right, top, bottom);

        drawLegend(g2, left, getHeight() - 15);

        g2.dispose();
    }

    private void drawLine(
        Graphics2D g2,
        ArrayList<Double> values,
        Color color,
        double maxValue,
        int left,
        int right,
        int top,
        int bottom
    ) {
        if (values.size() < 2) return;

        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.5f));

        int width = right - left;
        int height = bottom - top;

        for (int i = 1; i < values.size(); i++) {
            int x1 = left + (i - 1) * width / (MAX_POINTS - 1);
            int x2 = left + i * width / (MAX_POINTS - 1);

            int y1 = bottom - (int) (Math.min(values.get(i - 1), maxValue) / maxValue * height);
            int y2 = bottom - (int) (Math.min(values.get(i), maxValue) / maxValue * height);

            g2.drawLine(x1, y1, x2, y2);
        }
    }

    private void drawLegend(Graphics2D g2, int x, int y) {
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));

        drawLegendItem(g2, x, y, new Color(255, 100, 100), "Temperature");
        drawLegendItem(g2, x + 120, y, new Color(255, 200, 70), "Vibration");
        drawLegendItem(g2, x + 230, y, new Color(80, 180, 255), "Current");
        drawLegendItem(g2, x + 330, y, new Color(180, 100, 255), "Risk");
    }

    private void drawLegendItem(Graphics2D g2, int x, int y, Color color, String text) {
        g2.setColor(color);
        g2.fillOval(x, y - 8, 8, 8);
        g2.setColor(Color.WHITE);
        g2.drawString(text, x + 12, y);
    }
}
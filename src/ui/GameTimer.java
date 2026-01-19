package ui;

import javax.swing.*;
import java.awt.*;

public class GameTimer extends JPanel {
    private int currentTime;
    private int totalTime = 0;

    public GameTimer() {
        setPreferredSize(new Dimension(180, 180));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
    }

    public void setTime(int time) {
        if (totalTime == 0 || time > totalTime) {
            totalTime = time;
        }
        currentTime = time;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int centerX = width / 2;
        int centerY = height / 2;

        int size = Math.min(width, height) - 30;
        if (size < 50) size = 50;

        int x = centerX - size / 2;
        int y = centerY - size / 2;

        // Фоновый круг
        g2.setColor(new Color(240, 240, 245));
        g2.fillOval(x, y, size, size);

        // Прогресс
        if (totalTime > 0) {
            double progress = 360.0 * currentTime / totalTime;

            Color progressColor;
            double percent = (double) currentTime / totalTime;
            if (percent > 0.6) {
                progressColor = Color.GREEN;
            } else if (percent > 0.3) {
                progressColor = Color.YELLOW;
            } else {
                progressColor = Color.RED;
            }

            g2.setColor(progressColor);
            g2.fillArc(x, y, size, size, 90, (int)progress);
        }

        // Обводка
        g2.setColor(Color.GRAY);
        g2.setStroke(new BasicStroke(4));
        g2.drawOval(x, y, size, size);

        // Текст времени
        g2.setColor(Color.BLACK);
        Font timeFont = new Font("Arial", Font.BOLD, 36);
        g2.setFont(timeFont);

        String timeText = String.valueOf(currentTime);
        FontMetrics fm = g2.getFontMetrics(timeFont);
        int textWidth = fm.stringWidth(timeText);

        g2.drawString(timeText, centerX - textWidth / 2, centerY + fm.getHeight() / 4);

        g2.setFont(new Font("Arial", Font.PLAIN, 14));
        g2.setColor(Color.DARK_GRAY);
        String secText = "сек";
        int secWidth = g2.getFontMetrics().stringWidth(secText);
        g2.drawString(secText, centerX - secWidth / 2, centerY + fm.getHeight() / 2);
    }
}
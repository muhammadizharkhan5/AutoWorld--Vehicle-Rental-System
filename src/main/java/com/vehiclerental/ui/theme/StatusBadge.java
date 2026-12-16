package com.vehiclerental.ui.theme;

import javax.swing.*;
import java.awt.*;

public class StatusBadge extends JLabel {

    private Color pillColor;

    public StatusBadge(String status) {
        super(status != null ? status.toUpperCase() : "UNKNOWN", SwingConstants.CENTER);
        setFont(new Font("SansSerif", Font.BOLD, 10));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        updateStatus(status);
    }

    public final void updateStatus(String status) {
        String s = status == null ? "" : status.toUpperCase();
        setText(s);
        switch (s) {
            case "AVAILABLE", "COMPLETED", "APPROVED" -> pillColor = AutoWorldTheme.STATUS_AVAILABLE;
            case "RENTED", "PENDING", "IN_PROGRESS" -> pillColor = AutoWorldTheme.STATUS_RENTED;
            case "SOLD", "REJECTED", "OVERDUE" -> pillColor = AutoWorldTheme.STATUS_SOLD;
            case "MAINTENANCE" -> pillColor = AutoWorldTheme.STATUS_MAINTENANCE;
            default -> pillColor = AutoWorldTheme.TEXT_SECONDARY;
        }
        setForeground(pillColor);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(pillColor.getRed(), pillColor.getGreen(), pillColor.getBlue(), 35));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 999, 999);
        g2.setColor(new Color(pillColor.getRed(), pillColor.getGreen(), pillColor.getBlue(), 140));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 999, 999);
        g2.dispose();
        super.paintComponent(g);
    }
}
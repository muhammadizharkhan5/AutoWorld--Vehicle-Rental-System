package com.vehiclerental.ui.theme;

import javax.swing.*;
import java.awt.*;

public class RoundedPanel extends JPanel {

    private int cornerRadius = 16;
    private Color fillColor = AutoWorldTheme.CARD_BG;
    private Color borderColor = AutoWorldTheme.BORDER_SUBTLE;

    public RoundedPanel() {
        setOpaque(false);
    }

    public RoundedPanel(int radius, Color fillColor) {
        this.cornerRadius = radius;
        this.fillColor = fillColor;
        setOpaque(false);
    }

    public RoundedPanel(LayoutManager layout, int radius, Color fillColor) {
        super(layout);
        this.cornerRadius = radius;
        this.fillColor = fillColor;
        setOpaque(false);
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(fillColor);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
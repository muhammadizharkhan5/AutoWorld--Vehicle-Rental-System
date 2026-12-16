package com.vehiclerental.ui.theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GoldButton extends JButton {

    private boolean primary;
    private boolean hovered = false;

    public GoldButton(String text) {
        this(text, true);
    }

    public GoldButton(String text, boolean primary) {
        super(text);
        this.primary = primary;
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(AutoWorldTheme.FONT_BODY_BOLD);
        setMargin(new Insets(8, 16, 8, 16));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (primary) {
            Color bg = !isEnabled() ? AutoWorldTheme.BORDER_SUBTLE
                : (hovered ? AutoWorldTheme.GOLD_HOVER : AutoWorldTheme.GOLD_PRIMARY);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            setForeground(AutoWorldTheme.TEXT_DARK);
        } else {
            Color bg = hovered ? AutoWorldTheme.CARD_HOVER : AutoWorldTheme.SIDEBAR_BG;
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(hovered ? AutoWorldTheme.GOLD_PRIMARY : AutoWorldTheme.BORDER_SUBTLE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            setForeground(isEnabled() ? AutoWorldTheme.TEXT_PRIMARY : AutoWorldTheme.TEXT_SECONDARY);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
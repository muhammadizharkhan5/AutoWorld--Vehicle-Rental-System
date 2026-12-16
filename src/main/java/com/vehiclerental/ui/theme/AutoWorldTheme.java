package com.vehiclerental.ui.theme;

import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public final class AutoWorldTheme {

    // Core Dark Navy, Charcoal & Gold Palette
    public static final Color NAVY_BG = new Color(11, 17, 32);          // #0B1120
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);       // #0F172A
    public static final Color CHARCOAL_SURFACE = new Color(17, 24, 39); // #111827
    public static final Color CARD_BG = new Color(30, 41, 59);          // #1E293B
    public static final Color CARD_HOVER = new Color(39, 53, 74);       // #27354A
    public static final Color BORDER_SUBTLE = new Color(51, 65, 85);    // #334155

    // Gold Accents
    public static final Color GOLD_PRIMARY = new Color(212, 175, 55);   // #D4AF37
    public static final Color GOLD_HOVER = new Color(234, 179, 8);      // #EAB308
    public static final Color GOLD_SOFT = new Color(212, 175, 55, 35);

    // Typography Colors
    public static final Color TEXT_PRIMARY = new Color(248, 250, 252);  // #F8FAFC
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184);// #94A3B8
    public static final Color TEXT_DARK = new Color(15, 23, 42);

    // Semantic Status Colors
    public static final Color STATUS_AVAILABLE = new Color(16, 185, 129);
    public static final Color STATUS_RENTED = new Color(245, 158, 11);
    public static final Color STATUS_SOLD = new Color(239, 68, 68);
    public static final Color STATUS_MAINTENANCE = new Color(59, 130, 246);

    // Fonts
    public static final Font FONT_BRAND = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_KPI_VALUE = new Font("SansSerif", Font.BOLD, 22);

    private AutoWorldTheme() {
    }

    public static void setup() {
        try {
            FlatDarkLaf.setup();
            UIManager.put("Panel.background", NAVY_BG);
            UIManager.put("OptionPane.background", CARD_BG);
            UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.thumb", BORDER_SUBTLE);
            UIManager.put("ScrollBar.track", NAVY_BG);
        } catch (Exception ignored) {
        }
    }

    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        );
    }

    public static void styleTextField(JTextField field) {
        field.setBackground(SIDEBAR_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(GOLD_PRIMARY);
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setBackground(SIDEBAR_BG);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFont(FONT_BODY);
    }

    public static void styleTable(JTable table) {
        table.setBackground(CARD_BG);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_BODY);
        table.setRowHeight(34);
        table.setGridColor(BORDER_SUBTLE);
        table.setSelectionBackground(new Color(212, 175, 55, 65));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(8, 1));

        JTableHeader header = table.getTableHeader();
        header.setBackground(SIDEBAR_BG);
        header.setForeground(GOLD_PRIMARY);
        header.setFont(FONT_BODY_BOLD);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD_BG : new Color(24, 34, 50));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }
}
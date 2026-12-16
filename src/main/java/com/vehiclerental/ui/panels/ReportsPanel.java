package com.vehiclerental.ui.panels;

import com.vehiclerental.services.ReportService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.ui.theme.RoundedPanel;
import com.vehiclerental.utils.CurrencyUtils;
import com.vehiclerental.utils.DocumentExportUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class ReportsPanel extends JPanel {

    private final ReportService reportService = new ReportService();

    private JLabel totalVehLbl, availVehLbl, rentedVehLbl, soldVehLbl, custLbl;
    private JLabel activeRentLbl, compRentLbl, salesRevLbl, rentalRevLbl, maintExpLbl;
    private DefaultTableModel txModel;
    private JTable table;

    public ReportsPanel() {
        initUI();
        refreshReports();
    }

    private void initUI() {
        setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(14, 16));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Executive Analytics, Fleet Status & Financial Reports");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBtns.setOpaque(false);
        GoldButton exportCsvBtn = new GoldButton("Export Financial Ledger (.csv)", false);
        GoldButton refreshBtn = new GoldButton("Refresh Live Report");
        exportCsvBtn.addActionListener(e -> DocumentExportUtils.exportTableToCsv(table, "AutoWorld_Financial_Report", this));
        refreshBtn.addActionListener(e -> refreshReports());
        rightBtns.add(exportCsvBtn);
        rightBtns.add(refreshBtn);

        top.add(title, BorderLayout.WEST);
        top.add(rightBtns, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel statsGrid = new JPanel(new GridLayout(2, 5, 12, 12));
        statsGrid.setOpaque(false);

        totalVehLbl = new JLabel("0");
        availVehLbl = new JLabel("0");
        rentedVehLbl = new JLabel("0");
        soldVehLbl = new JLabel("0");
        custLbl = new JLabel("0");
        activeRentLbl = new JLabel("0");
        compRentLbl = new JLabel("0");
        salesRevLbl = new JLabel("PKR 0");
        rentalRevLbl = new JLabel("PKR 0");
        maintExpLbl = new JLabel("PKR 0");

        statsGrid.add(statCard("TOTAL VEHICLES", totalVehLbl, AutoWorldTheme.GOLD_PRIMARY));
        statsGrid.add(statCard("AVAILABLE", availVehLbl, AutoWorldTheme.STATUS_AVAILABLE));
        statsGrid.add(statCard("RENTED", rentedVehLbl, AutoWorldTheme.STATUS_RENTED));
        statsGrid.add(statCard("SOLD", soldVehLbl, AutoWorldTheme.STATUS_SOLD));
        statsGrid.add(statCard("TOTAL CUSTOMERS", custLbl, AutoWorldTheme.TEXT_PRIMARY));
        statsGrid.add(statCard("ACTIVE RENTALS", activeRentLbl, AutoWorldTheme.STATUS_RENTED));
        statsGrid.add(statCard("COMPLETED RENTALS", compRentLbl, AutoWorldTheme.STATUS_AVAILABLE));
        statsGrid.add(statCard("TOTAL SALES REVENUE", salesRevLbl, AutoWorldTheme.GOLD_PRIMARY));
        statsGrid.add(statCard("TOTAL RENTAL REVENUE", rentalRevLbl, AutoWorldTheme.STATUS_AVAILABLE));
        statsGrid.add(statCard("MAINTENANCE EXPENSES", maintExpLbl, AutoWorldTheme.STATUS_SOLD));

        RoundedPanel tableCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        tableCard.setLayout(new BorderLayout(8, 8));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel tblHeader = new JLabel("Complete Financial Payments & Transactions Audit Log");
        tblHeader.setFont(AutoWorldTheme.FONT_SUBTITLE);
        tblHeader.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        tableCard.add(tblHeader, BorderLayout.NORTH);

        txModel = new DefaultTableModel(new String[]{"Payment Ref", "Type", "Customer", "Amount (PKR)", "Method", "Timestamp", "Notes"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(txModel);
        AutoWorldTheme.styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AutoWorldTheme.BORDER_SUBTLE));
        scroll.getViewport().setBackground(AutoWorldTheme.CARD_BG);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(statsGrid, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private RoundedPanel statCard(String title, JLabel valLabel, Color color) {
        RoundedPanel p = new RoundedPanel(14, AutoWorldTheme.CARD_BG);
        p.setLayout(new GridLayout(2, 1, 2, 4));
        p.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 10));
        t.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        valLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        valLabel.setForeground(color);
        p.add(t);
        p.add(valLabel);
        return p;
    }

    public final void refreshReports() {
        Map<String, Object> m = reportService.getDashboardMetrics();
        totalVehLbl.setText(String.valueOf(m.get("totalVehicles")));
        availVehLbl.setText(String.valueOf(m.get("availableVehicles")));
        rentedVehLbl.setText(String.valueOf(m.get("rentedVehicles")));
        soldVehLbl.setText(String.valueOf(m.get("soldVehicles")));
        custLbl.setText(String.valueOf(m.get("totalCustomers")));
        activeRentLbl.setText(String.valueOf(m.get("activeRentals")));
        compRentLbl.setText(String.valueOf(m.get("completedRentals")));
        salesRevLbl.setText(CurrencyUtils.formatPKR((Double) m.get("totalSalesRevenue")));
        rentalRevLbl.setText(CurrencyUtils.formatPKR((Double) m.get("totalRentalRevenue")));
        maintExpLbl.setText(CurrencyUtils.formatPKR((Double) m.get("totalMaintenanceExpenses")));

        txModel.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        List<Object[]> rows = reportService.getRecentTransactions(100);
        for (Object[] r : rows) {
            txModel.addRow(new Object[]{
                r[0], r[1], r[2], CurrencyUtils.formatPKR((Double) r[3]),
                r[4], r[5] != null ? ((LocalDateTime) r[5]).format(fmt) : "", r[6]
            });
        }
    }
}
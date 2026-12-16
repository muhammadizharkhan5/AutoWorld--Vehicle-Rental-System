package com.vehiclerental.ui.panels;

import com.vehiclerental.models.Rental;
import com.vehiclerental.services.RentalService;
import com.vehiclerental.services.ReportService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.ui.theme.RoundedPanel;
import com.vehiclerental.utils.CurrencyUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class DashboardHomePanel extends JPanel {

    private final ReportService reportService = new ReportService();
    private final RentalService rentalService = new RentalService();
    private final Consumer<String> navigator;

    private RoundedPanel alertBanner;
    private JLabel alertTitleLbl;
    private JLabel alertDetailLbl;

    private JLabel totalVehiclesVal;
    private JLabel availableVehiclesVal;
    private JLabel rentedVehiclesVal;
    private JLabel soldVehiclesVal;
    private JLabel totalCustomersVal;
    private JLabel activeRentalsVal;
    private JLabel salesRevenueVal;
    private DefaultTableModel recentTableModel;

    public DashboardHomePanel(Consumer<String> navigator) {
        this.navigator = navigator;
        initUI();
        refreshData();
    }

    private void initUI() {
        setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(16, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        // Top Header + Overdue Rental Alert Monitor
        JPanel northContainer = new JPanel(new BorderLayout(0, 12));
        northContainer.setOpaque(false);

        JPanel topBar = new JPanel(new BorderLayout(12, 8));
        topBar.setOpaque(false);

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        titleGroup.setOpaque(false);
        JLabel title = new JLabel("Executive Showroom Dashboard");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Live fleet analytics, overdue return monitor, and showroom revenue in PKR");
        sub.setFont(AutoWorldTheme.FONT_BODY);
        sub.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        titleGroup.add(title);
        titleGroup.add(sub);

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        quickBtns.setOpaque(false);
        GoldButton openShowroomBtn = new GoldButton("Browse 100-Car Showroom");
        GoldButton refreshBtn = new GoldButton("Refresh Metrics", false);
        openShowroomBtn.addActionListener(e -> navigator.accept("SHOWROOM"));
        refreshBtn.addActionListener(e -> refreshData());
        quickBtns.add(refreshBtn);
        quickBtns.add(openShowroomBtn);

        topBar.add(titleGroup, BorderLayout.WEST);
        topBar.add(quickBtns, BorderLayout.EAST);

        // Live Overdue Alert Banner
        alertBanner = new RoundedPanel(14, AutoWorldTheme.CARD_BG);
        alertBanner.setLayout(new BorderLayout(12, 4));
        alertBanner.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel alertTextBox = new JPanel(new GridLayout(2, 1, 0, 2));
        alertTextBox.setOpaque(false);
        alertTitleLbl = new JLabel("OVERDUE RENTAL MONITOR");
        alertTitleLbl.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        alertDetailLbl = new JLabel("Checking active rentals...");
        alertDetailLbl.setFont(AutoWorldTheme.FONT_SMALL);
        alertDetailLbl.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        alertTextBox.add(alertTitleLbl);
        alertTextBox.add(alertDetailLbl);

        GoldButton viewRentalsBtn = new GoldButton("Manage Rentals & Returns", false);
        viewRentalsBtn.addActionListener(e -> navigator.accept("RENTALS"));

        alertBanner.add(alertTextBox, BorderLayout.CENTER);
        alertBanner.add(viewRentalsBtn, BorderLayout.EAST);

        northContainer.add(topBar, BorderLayout.NORTH);
        northContainer.add(alertBanner, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // Center Content: 7 KPI Cards + Recent Transactions Table
        JPanel center = new JPanel(new BorderLayout(16, 16));
        center.setOpaque(false);

        JPanel kpiGrid = new JPanel(new GridLayout(2, 4, 14, 14));
        kpiGrid.setOpaque(false);

        totalVehiclesVal = new JLabel("0");
        availableVehiclesVal = new JLabel("0");
        rentedVehiclesVal = new JLabel("0");
        soldVehiclesVal = new JLabel("0");
        totalCustomersVal = new JLabel("0");
        activeRentalsVal = new JLabel("0");
        salesRevenueVal = new JLabel("PKR 0");

        kpiGrid.add(createKpiCard("TOTAL VEHICLES", totalVehiclesVal, AutoWorldTheme.GOLD_PRIMARY, "Complete Fleet Size"));
        kpiGrid.add(createKpiCard("AVAILABLE VEHICLES", availableVehiclesVal, AutoWorldTheme.STATUS_AVAILABLE, "Ready for Rent / Sale"));
        kpiGrid.add(createKpiCard("RENTED VEHICLES", rentedVehiclesVal, AutoWorldTheme.STATUS_RENTED, "Currently On Road"));
        kpiGrid.add(createKpiCard("SOLD VEHICLES", soldVehiclesVal, AutoWorldTheme.STATUS_SOLD, "Delivered to Buyers"));
        kpiGrid.add(createKpiCard("TOTAL CUSTOMERS", totalCustomersVal, AutoWorldTheme.TEXT_PRIMARY, "Verified Client Profiles"));
        kpiGrid.add(createKpiCard("ACTIVE RENTALS", activeRentalsVal, AutoWorldTheme.STATUS_RENTED, "Ongoing Agreements"));
        kpiGrid.add(createKpiCard("TOTAL SALES REVENUE", salesRevenueVal, AutoWorldTheme.GOLD_PRIMARY, "Lifetime Vehicle Sales"));

        RoundedPanel actionCard = new RoundedPanel(16, AutoWorldTheme.SIDEBAR_BG);
        actionCard.setBorderColor(AutoWorldTheme.GOLD_PRIMARY);
        actionCard.setLayout(new BorderLayout(6, 6));
        actionCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel actTitle = new JLabel("IMPORT & ORDER DESK");
        actTitle.setFont(AutoWorldTheme.FONT_SMALL);
        actTitle.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        JLabel actDesc = new JLabel("<html>Take custom car import orders &amp; assign customer visit times.</html>");
        actDesc.setFont(AutoWorldTheme.FONT_SMALL);
        actDesc.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        GoldButton goBtn = new GoldButton("Open Orders ->", false);
        goBtn.addActionListener(e -> navigator.accept("ORDERS"));
        actionCard.add(actTitle, BorderLayout.NORTH);
        actionCard.add(actDesc, BorderLayout.CENTER);
        actionCard.add(goBtn, BorderLayout.SOUTH);
        kpiGrid.add(actionCard);

        center.add(kpiGrid, BorderLayout.NORTH);

        // Recent Transactions Table Card
        RoundedPanel tableCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        tableCard.setLayout(new BorderLayout(10, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel tblTitle = new JLabel("Recent Showroom Financial Transactions (PostgreSQL Live Feed)");
        tblTitle.setFont(AutoWorldTheme.FONT_SUBTITLE);
        tblTitle.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        tableCard.add(tblTitle, BorderLayout.NORTH);

        String[] cols = {"Reference", "Transaction Type", "Customer", "Amount (PKR)", "Payment Method", "Date & Time", "Details"};
        recentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(recentTableModel);
        AutoWorldTheme.styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AutoWorldTheme.BORDER_SUBTLE));
        scroll.getViewport().setBackground(AutoWorldTheme.CARD_BG);
        tableCard.add(scroll, BorderLayout.CENTER);

        center.add(tableCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private RoundedPanel createKpiCard(String title, JLabel valueLabel, Color accentColor, String subtitle) {
        RoundedPanel card = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        card.setLayout(new BorderLayout(6, 6));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(AutoWorldTheme.FONT_SMALL);
        titleLbl.setForeground(AutoWorldTheme.TEXT_SECONDARY);

        valueLabel.setFont(AutoWorldTheme.FONT_KPI_VALUE);
        valueLabel.setForeground(accentColor);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(AutoWorldTheme.FONT_SMALL);
        subLbl.setForeground(AutoWorldTheme.TEXT_SECONDARY);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subLbl, BorderLayout.SOUTH);
        return card;
    }

    public final void refreshData() {
        try {
            // Update Overdue Alert Monitor
            List<Rental> overdue = rentalService.getOverdueRentals();
            if (!overdue.isEmpty()) {
                double totalFine = rentalService.getTotalOverdueLateFees();
                Rental first = overdue.get(0);
                alertBanner.setFillColor(new Color(69, 26, 26));
                alertBanner.setBorderColor(AutoWorldTheme.STATUS_SOLD);
                alertTitleLbl.setForeground(AutoWorldTheme.STATUS_SOLD);
                alertTitleLbl.setText("OVERDUE ALERT: " + overdue.size() + " Active Rental(s) Past Due Date  |  Accrued Late Fees: " + CurrencyUtils.formatPKR(totalFine));
                alertDetailLbl.setText("Priority Follow-up: " + first.getCustomer().getFullName() + " (" + first.getCustomer().getPhoneNumber()
                    + ") — " + first.getVehicle().getShortTitle() + " (Due: " + first.getDueDate() + ")");
            } else {
                alertBanner.setFillColor(AutoWorldTheme.CARD_BG);
                alertBanner.setBorderColor(AutoWorldTheme.STATUS_AVAILABLE);
                alertTitleLbl.setForeground(AutoWorldTheme.STATUS_AVAILABLE);
                alertTitleLbl.setText("FLEET SCHEDULE HEALTHY: 0 Overdue Rentals Detected");
                alertDetailLbl.setText("All active customer rentals are currently within their scheduled return window.");
            }

            Map<String, Object> stats = reportService.getDashboardMetrics();
            totalVehiclesVal.setText(String.valueOf(stats.get("totalVehicles")));
            availableVehiclesVal.setText(String.valueOf(stats.get("availableVehicles")));
            rentedVehiclesVal.setText(String.valueOf(stats.get("rentedVehicles")));
            soldVehiclesVal.setText(String.valueOf(stats.get("soldVehicles")));
            totalCustomersVal.setText(String.valueOf(stats.get("totalCustomers")));
            activeRentalsVal.setText(String.valueOf(stats.get("activeRentals")));
            salesRevenueVal.setText(CurrencyUtils.formatPKR((Double) stats.get("totalSalesRevenue")));

            recentTableModel.setRowCount(0);
            List<Object[]> rows = reportService.getRecentTransactions(12);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            for (Object[] r : rows) {
                recentTableModel.addRow(new Object[]{
                    r[0],
                    r[1],
                    r[2],
                    CurrencyUtils.formatPKR((Double) r[3]),
                    r[4],
                    r[5] != null ? ((java.time.LocalDateTime) r[5]).format(fmt) : "",
                    r[6]
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error refreshing dashboard: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
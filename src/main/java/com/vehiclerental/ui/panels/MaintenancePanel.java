package com.vehiclerental.ui.panels;

import com.vehiclerental.models.MaintenanceRecord;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.services.MaintenanceService;
import com.vehiclerental.services.VehicleService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.ui.theme.RoundedPanel;
import com.vehiclerental.utils.CurrencyUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MaintenancePanel extends JPanel {

    private final MaintenanceService maintenanceService = new MaintenanceService();
    private final VehicleService vehicleService = new VehicleService();
    private final Runnable onDataChanged;

    private JComboBox<Vehicle> vehicleCombo;
    private JTextField dateField, providerField, costField, descField;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<MaintenanceRecord> records = new ArrayList<>();

    public MaintenancePanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        initUI();
        refreshAll();
    }

    private void initUI() {
        setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Fleet Maintenance & Service Workshop");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        GoldButton completeBtn = new GoldButton("Complete Service & Restore Available");
        completeBtn.addActionListener(e -> completeSelectedMaintenance());

        top.add(title, BorderLayout.WEST);
        top.add(completeBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(360);
        split.setOpaque(false);
        split.setBorder(null);

        RoundedPanel formCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        formCard.setLayout(new GridLayout(0, 1, 6, 6));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel fTitle = new JLabel("Send Vehicle to Workshop");
        fTitle.setFont(AutoWorldTheme.FONT_SUBTITLE);
        fTitle.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        vehicleCombo = new JComboBox<>(); AutoWorldTheme.styleComboBox(vehicleCombo);
        dateField = new JTextField(LocalDate.now().toString()); AutoWorldTheme.styleTextField(dateField);
        providerField = new JTextField("AutoWorld Certified Service Center"); AutoWorldTheme.styleTextField(providerField);
        costField = new JTextField("18500"); AutoWorldTheme.styleTextField(costField);
        descField = new JTextField("Periodic engine oil, brake inspection & detailing"); AutoWorldTheme.styleTextField(descField);

        GoldButton logBtn = new GoldButton("Log Maintenance (Lock Vehicle)");
        logBtn.addActionListener(e -> startMaintenance());

        formCard.add(fTitle);
        formCard.add(lbl("Select Available Vehicle:")); formCard.add(vehicleCombo);
        formCard.add(lbl("Service Date (YYYY-MM-DD):")); formCard.add(dateField);
        formCard.add(lbl("Service Provider / Workshop:")); formCard.add(providerField);
        formCard.add(lbl("Maintenance Cost (PKR):")); formCard.add(costField);
        formCard.add(lbl("Work Description:")); formCard.add(descField);
        formCard.add(logBtn);

        tableModel = new DefaultTableModel(new String[]{"ID", "Vehicle", "Start Date", "Completed", "Service Provider", "Cost (PKR)", "Status", "Description"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        AutoWorldTheme.styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AutoWorldTheme.BORDER_SUBTLE));
        scroll.getViewport().setBackground(AutoWorldTheme.CARD_BG);

        split.setLeftComponent(formCard);
        split.setRightComponent(scroll);
        add(split, BorderLayout.CENTER);
    }

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t);
        l.setFont(AutoWorldTheme.FONT_SMALL);
        l.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        return l;
    }

    public final void refreshAll() {
        vehicleCombo.removeAllItems();
        for (Vehicle v : vehicleService.getAvailableVehicles()) vehicleCombo.addItem(v);

        records = maintenanceService.getAllMaintenanceRecords();
        tableModel.setRowCount(0);
        for (MaintenanceRecord m : records) {
            tableModel.addRow(new Object[]{
                m.getMaintenanceId(), m.getVehicle().getShortTitle(), m.getMaintenanceDate(),
                m.getCompletionDate() != null ? m.getCompletionDate() : "In Workshop",
                m.getServiceProvider(), CurrencyUtils.formatPKR(m.getMaintenanceCost()),
                m.getMaintenanceStatus(), m.getDescription()
            });
        }
    }

    private void startMaintenance() {
        try {
            Vehicle v = (Vehicle) vehicleCombo.getSelectedItem();
            if (v == null) return;
            maintenanceService.startMaintenance(
                v.getVehicleId(),
                LocalDate.parse(dateField.getText().trim()),
                descField.getText(),
                Double.parseDouble(costField.getText().trim()),
                providerField.getText()
            );
            refreshAll();
            if (onDataChanged != null) onDataChanged.run();
            JOptionPane.showMessageDialog(this, v.getShortTitle() + " is now locked in MAINTENANCE status.", "Logged", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Maintenance Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void completeSelectedMaintenance() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= records.size()) {
            JOptionPane.showMessageDialog(this, "Select an IN_PROGRESS maintenance row first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        MaintenanceRecord rec = records.get(row);
        try {
            maintenanceService.completeMaintenance(rec.getMaintenanceId(), LocalDate.now());
            refreshAll();
            if (onDataChanged != null) onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Maintenance completed! Vehicle is now AVAILABLE again.", "Completed", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
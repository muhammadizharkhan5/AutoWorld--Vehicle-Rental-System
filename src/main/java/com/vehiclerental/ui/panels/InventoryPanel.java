package com.vehiclerental.ui.panels;

import com.vehiclerental.models.Vehicle;
import com.vehiclerental.services.AuthService;
import com.vehiclerental.services.VehicleService;
import com.vehiclerental.ui.dialogs.VehicleDetailsDialog;
import com.vehiclerental.ui.dialogs.VehicleFormDialog;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.ui.theme.RoundedPanel;
import com.vehiclerental.utils.CurrencyUtils;
import com.vehiclerental.utils.DocumentExportUtils;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class InventoryPanel extends JPanel {

    private final VehicleService vehicleService = new VehicleService();
    private final Runnable onDataChanged;

    private JTextField searchField;
    private JComboBox<String> categoryCombo;
    private JComboBox<String> statusCombo;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Vehicle> currentVehicles = new ArrayList<>();

    public InventoryPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        initUI();
        reloadTable();
    }

    private void initUI() {
        setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Vehicle Inventory Management");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JPanel crudBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        crudBtns.setOpaque(false);
        GoldButton addBtn = new GoldButton("+ Add Vehicle");
        GoldButton editBtn = new GoldButton("Edit Selected", false);
        GoldButton photoBtn = new GoldButton("Change Photo", false);
        GoldButton viewBtn = new GoldButton("View Details", false);
        GoldButton exportBtn = new GoldButton("Export Excel (.csv)", false);
        GoldButton deleteBtn = new GoldButton("Delete", false);

        if (!AuthService.isAdmin()) {
            deleteBtn.setEnabled(false);
            deleteBtn.setToolTipText("Administrator privileges required to delete vehicles");
        }

        addBtn.addActionListener(e -> openAddDialog());
        editBtn.addActionListener(e -> openEditDialog());
        photoBtn.addActionListener(e -> changeSelectedPhoto());
        viewBtn.addActionListener(e -> viewSelectedDetails());
        exportBtn.addActionListener(e -> DocumentExportUtils.exportTableToCsv(table, "AutoWorld_Vehicle_Inventory", this));
        deleteBtn.addActionListener(e -> deleteSelectedVehicle());

        crudBtns.add(addBtn);
        crudBtns.add(editBtn);
        crudBtns.add(photoBtn);
        crudBtns.add(viewBtn);
        crudBtns.add(exportBtn);
        crudBtns.add(deleteBtn);

        header.add(title, BorderLayout.WEST);
        header.add(crudBtns, BorderLayout.EAST);

        RoundedPanel filterBar = new RoundedPanel(14, AutoWorldTheme.CARD_BG);
        filterBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

        searchField = new JTextField(22);
        AutoWorldTheme.styleTextField(searchField);
        categoryCombo = new JComboBox<>(new String[]{"ALL", "Luxury", "Family SUV", "Economy", "Truck", "Bus", "Bike"});
        AutoWorldTheme.styleComboBox(categoryCombo);
        statusCombo = new JComboBox<>(new String[]{"ALL", "AVAILABLE", "RENTED", "SOLD", "MAINTENANCE"});
        AutoWorldTheme.styleComboBox(statusCombo);

        GoldButton searchBtn = new GoldButton("Filter");
        searchBtn.addActionListener(e -> reloadTable());
        searchField.addActionListener(e -> reloadTable());
        categoryCombo.addActionListener(e -> reloadTable());
        statusCombo.addActionListener(e -> reloadTable());

        filterBar.add(new JLabel("Search:") {{ setForeground(AutoWorldTheme.TEXT_SECONDARY); }});
        filterBar.add(searchField);
        filterBar.add(new JLabel("Category:") {{ setForeground(AutoWorldTheme.TEXT_SECONDARY); }});
        filterBar.add(categoryCombo);
        filterBar.add(new JLabel("Status:") {{ setForeground(AutoWorldTheme.TEXT_SECONDARY); }});
        filterBar.add(statusCombo);
        filterBar.add(searchBtn);

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(header, BorderLayout.NORTH);
        north.add(filterBar, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        String[] cols = {"ID", "Reg #", "Brand", "Model", "Year", "Variant", "Category", "Engine", "Daily Rate", "Sale Price", "Status", "Photo"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        AutoWorldTheme.styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AutoWorldTheme.BORDER_SUBTLE));
        scroll.getViewport().setBackground(AutoWorldTheme.CARD_BG);
        add(scroll, BorderLayout.CENTER);
    }

    public final void reloadTable() {
        currentVehicles = vehicleService.searchVehicles(
            searchField.getText(),
            (String) categoryCombo.getSelectedItem(),
            (String) statusCombo.getSelectedItem()
        );
        tableModel.setRowCount(0);
        for (Vehicle v : currentVehicles) {
            tableModel.addRow(new Object[]{
                v.getVehicleId(),
                v.getRegistrationNumber(),
                v.getBrand(),
                v.getModel(),
                v.getManufacturingYear(),
                v.getVariant(),
                v.getCategory(),
                v.getEngine(),
                CurrencyUtils.formatPKR(v.getDailyRentalRate()),
                CurrencyUtils.formatPKR(v.getSalePrice()),
                v.getAvailabilityStatus(),
                v.getImagePath() != null ? "Assigned" : "Pending"
            });
        }
    }

    private Vehicle getSelectedVehicle() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentVehicles.size()) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle row from the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return currentVehicles.get(row);
    }

    private void openAddDialog() {
        Window win = SwingUtilities.getWindowAncestor(this);
        new VehicleFormDialog(win, vehicleService, null, () -> {
            reloadTable();
            if (onDataChanged != null) onDataChanged.run();
        }).setVisible(true);
    }

    private void openEditDialog() {
        Vehicle v = getSelectedVehicle();
        if (v == null) return;
        Window win = SwingUtilities.getWindowAncestor(this);
        new VehicleFormDialog(win, vehicleService, v, () -> {
            reloadTable();
            if (onDataChanged != null) onDataChanged.run();
        }).setVisible(true);
    }

    private void viewSelectedDetails() {
        Vehicle v = getSelectedVehicle();
        if (v == null) return;
        Window win = SwingUtilities.getWindowAncestor(this);
        new VehicleDetailsDialog(win, v, vehicleService, this::reloadTable).setVisible(true);
    }

    private void changeSelectedPhoto() {
        Vehicle v = getSelectedVehicle();
        if (v == null) return;
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Images (*.jpg, *.jpeg, *.png)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            try {
                vehicleService.uploadVehiclePhoto(v, file);
                reloadTable();
                JOptionPane.showMessageDialog(this, "Photo updated for " + v.getShortTitle(), "Photo Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedVehicle() {
        AuthService.requireAdmin();
        Vehicle v = getSelectedVehicle();
        if (v == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete " + v.getShortTitle() + " [" + v.getRegistrationNumber() + "]?",
            "Confirm Vehicle Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                vehicleService.deleteVehicle(v.getVehicleId());
                reloadTable();
                if (onDataChanged != null) onDataChanged.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Delete Vehicle", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
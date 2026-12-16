package com.vehiclerental.ui.panels;

import com.vehiclerental.models.Customer;
import com.vehiclerental.models.Rental;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.services.AuthService;
import com.vehiclerental.services.CustomerService;
import com.vehiclerental.services.RentalService;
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

public class RentalPanel extends JPanel {

    private final RentalService rentalService = new RentalService();
    private final VehicleService vehicleService = new VehicleService();
    private final CustomerService customerService = new CustomerService();
    private final Runnable onDataChanged;

    private JComboBox<Customer> customerCombo;
    private JComboBox<Vehicle> vehicleCombo;
    private JTextField startField, dueField, notesField, searchField;
    private JComboBox<String> paymentCombo, statusFilterCombo;
    private JLabel quoteLbl;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Rental> rentals = new ArrayList<>();

    public RentalPanel(Runnable onDataChanged) {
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
        JLabel title = new JLabel("Rental Operations & Return Late-Fee Engine");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterBar.setOpaque(false);
        searchField = new JTextField(16); AutoWorldTheme.styleTextField(searchField);
        statusFilterCombo = new JComboBox<>(new String[]{"ALL", "ACTIVE", "COMPLETED"});
        AutoWorldTheme.styleComboBox(statusFilterCombo);
        GoldButton filterBtn = new GoldButton("Filter");
        GoldButton returnBtn = new GoldButton("Return Selected Vehicle");

        filterBtn.addActionListener(e -> reloadRentalsTable());
        statusFilterCombo.addActionListener(e -> reloadRentalsTable());
        returnBtn.addActionListener(e -> processReturn());

        filterBar.add(searchField);
        filterBar.add(statusFilterCombo);
        filterBar.add(filterBtn);
        filterBar.add(returnBtn);

        top.add(title, BorderLayout.WEST);
        top.add(filterBar, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // Left: New Rental Form, Right: Rentals Table
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(360);
        split.setOpaque(false);
        split.setBorder(null);

        RoundedPanel formCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        formCard.setLayout(new GridLayout(0, 1, 6, 6));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel fTitle = new JLabel("Create New Rental Agreement");
        fTitle.setFont(AutoWorldTheme.FONT_SUBTITLE);
        fTitle.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        customerCombo = new JComboBox<>(); AutoWorldTheme.styleComboBox(customerCombo);
        vehicleCombo = new JComboBox<>(); AutoWorldTheme.styleComboBox(vehicleCombo);
        startField = new JTextField(LocalDate.now().toString()); AutoWorldTheme.styleTextField(startField);
        dueField = new JTextField(LocalDate.now().plusDays(4).toString()); AutoWorldTheme.styleTextField(dueField);
        paymentCombo = new JComboBox<>(new String[]{"CARD", "BANK_TRANSFER", "CASH"}); AutoWorldTheme.styleComboBox(paymentCombo);
        notesField = new JTextField("Standard rental contract"); AutoWorldTheme.styleTextField(notesField);

        quoteLbl = new JLabel("Quote: PKR 0");
        quoteLbl.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        quoteLbl.setForeground(AutoWorldTheme.STATUS_AVAILABLE);

        GoldButton calcBtn = new GoldButton("Calculate Rental Charge", false);
        GoldButton bookBtn = new GoldButton("Confirm Rental Booking");

        calcBtn.addActionListener(e -> updateQuote());
        vehicleCombo.addActionListener(e -> updateQuote());
        bookBtn.addActionListener(e -> createRental());

        formCard.add(fTitle);
        formCard.add(lbl("Customer:")); formCard.add(customerCombo);
        formCard.add(lbl("Available Vehicle:")); formCard.add(vehicleCombo);
        formCard.add(lbl("Rental Date (YYYY-MM-DD):")); formCard.add(startField);
        formCard.add(lbl("Due Date (YYYY-MM-DD):")); formCard.add(dueField);
        formCard.add(lbl("Payment Method:")); formCard.add(paymentCombo);
        formCard.add(lbl("Notes:")); formCard.add(notesField);
        formCard.add(calcBtn);
        formCard.add(quoteLbl);
        formCard.add(bookBtn);

        tableModel = new DefaultTableModel(new String[]{"ID", "Customer", "Vehicle", "Start", "Due", "Returned", "Base (PKR)", "Late Fee", "Total (PKR)", "Status"}, 0) {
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
        customerCombo.removeAllItems();
        for (Customer c : customerService.getAllCustomers()) customerCombo.addItem(c);

        vehicleCombo.removeAllItems();
        for (Vehicle v : vehicleService.getAvailableVehicles()) vehicleCombo.addItem(v);

        updateQuote();
        reloadRentalsTable();
    }

    private void updateQuote() {
        try {
            Vehicle v = (Vehicle) vehicleCombo.getSelectedItem();
            if (v == null) {
                quoteLbl.setText("No available vehicles");
                return;
            }
            LocalDate s = LocalDate.parse(startField.getText().trim());
            LocalDate d = LocalDate.parse(dueField.getText().trim());
            double q = rentalService.calculateRentalQuote(v, s, d);
            quoteLbl.setText("Total Rental Charge: " + CurrencyUtils.formatPKR(q));
        } catch (Exception ex) {
            quoteLbl.setText("Check date format (YYYY-MM-DD)");
        }
    }

    private void reloadRentalsTable() {
        rentals = rentalService.searchRentals(searchField.getText(), (String) statusFilterCombo.getSelectedItem());
        tableModel.setRowCount(0);
        for (Rental r : rentals) {
            tableModel.addRow(new Object[]{
                r.getRentalId(),
                r.getCustomer().getFullName(),
                r.getVehicle().getShortTitle(),
                r.getRentalDate(),
                r.getDueDate(),
                r.getReturnDate() != null ? r.getReturnDate() : "-",
                CurrencyUtils.formatPKR(r.getBaseAmount()),
                CurrencyUtils.formatPKR(r.getLateFee()),
                CurrencyUtils.formatPKR(r.getTotalAmount()),
                r.getRentalStatus()
            });
        }
    }

    private void createRental() {
        try {
            Customer c = (Customer) customerCombo.getSelectedItem();
            Vehicle v = (Vehicle) vehicleCombo.getSelectedItem();
            if (c == null || v == null) {
                JOptionPane.showMessageDialog(this, "Select both customer and available vehicle.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int staffId = AuthService.getCurrentUser() != null ? AuthService.getCurrentUser().getUserId() : 1;
            Rental r = rentalService.createRental(
                v.getVehicleId(), c.getCustomerId(), staffId,
                LocalDate.parse(startField.getText().trim()),
                LocalDate.parse(dueField.getText().trim()),
                (String) paymentCombo.getSelectedItem(),
                notesField.getText()
            );
            refreshAll();
            if (onDataChanged != null) onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Rental #" + r.getRentalId() + " created successfully!", "Booked", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Rental Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void processReturn() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= rentals.size()) {
            JOptionPane.showMessageDialog(this, "Select an ACTIVE rental row to process vehicle return.", "Select Rental", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Rental r = rentals.get(row);
        if ("COMPLETED".equalsIgnoreCase(r.getRentalStatus())) {
            JOptionPane.showMessageDialog(this, "This rental is already completed.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String inputDate = JOptionPane.showInputDialog(this,
            "Enter Return Date (YYYY-MM-DD) for " + r.getVehicle().getShortTitle()
            + "\n(Due Date: " + r.getDueDate() + " — Dates after Due Date incur polymorphic late fees):",
            LocalDate.now().toString());
        if (inputDate == null || inputDate.isBlank()) return;

        try {
            Rental completed = rentalService.returnVehicle(r.getRentalId(), LocalDate.parse(inputDate.trim()), "CASH");
            refreshAll();
            if (onDataChanged != null) onDataChanged.run();
            JOptionPane.showMessageDialog(this,
                "Vehicle Returned & Status Restored to AVAILABLE!\n"
                + "Late Fee Charged: " + CurrencyUtils.formatPKR(completed.getLateFee()) + "\n"
                + "Final Total     : " + CurrencyUtils.formatPKR(completed.getTotalAmount()),
                "Return Completed", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Return Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
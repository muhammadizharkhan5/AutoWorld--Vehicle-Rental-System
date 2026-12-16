package com.vehiclerental.ui.panels;

import com.vehiclerental.models.Customer;
import com.vehiclerental.models.VehicleOrder;
import com.vehiclerental.services.AuthService;
import com.vehiclerental.services.CustomerService;
import com.vehiclerental.services.OrderService;
import com.vehiclerental.services.VehicleService;
import com.vehiclerental.ui.dialogs.CustomerQuickRegisterDialog;
import com.vehiclerental.ui.dialogs.VehicleFormDialog;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.ui.theme.RoundedPanel;
import com.vehiclerental.utils.DocumentExportUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrdersPanel extends JPanel {

    private final OrderService orderService = new OrderService();
    private final CustomerService customerService = new CustomerService();
    private final VehicleService vehicleService = new VehicleService();
    private final Runnable onFleetUpdated;

    private JComboBox<Customer> customerCombo;
    private JTextField importModelField;
    private JComboBox<String> orderTypeCombo;
    private JTextField visitDateField;
    private JComboBox<String> visitTimeCombo;
    private JTextField notesField;

    private JTextField editVisitDateField;
    private JComboBox<String> editVisitTimeCombo;
    private JComboBox<String> editStatusCombo;

    private DefaultTableModel tableModel;
    private JTable table;
    private List<VehicleOrder> orders = new ArrayList<>();

    public OrdersPanel() {
        this(null);
    }

    public OrdersPanel(Runnable onFleetUpdated) {
        this.onFleetUpdated = onFleetUpdated;
        initUI();
        refreshAll();
    }

    private void initUI() {
        setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);
        JLabel title = new JLabel("Import Orders, Pre-Bookings & Showroom Visit Scheduler");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        RoundedPanel scheduleBar = new RoundedPanel(14, AutoWorldTheme.CARD_BG);
        scheduleBar.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 8));

        editVisitDateField = new JTextField(LocalDate.now().plusDays(5).toString(), 9);
        AutoWorldTheme.styleTextField(editVisitDateField);

        editVisitTimeCombo = new JComboBox<>(new String[]{"11:00 AM", "01:00 PM", "03:00 PM", "04:30 PM", "06:00 PM", "07:30 PM"});
        AutoWorldTheme.styleComboBox(editVisitTimeCombo);

        editStatusCombo = new JComboBox<>(new String[]{"IMPORT_SCHEDULED", "READY_FOR_PICKUP", "APPROVED", "COMPLETED", "REJECTED"});
        AutoWorldTheme.styleComboBox(editStatusCombo);

        GoldButton assignVisitBtn = new GoldButton("Update Visit");
        GoldButton arrivedBtn = new GoldButton("Car Arrived -> Inventory", false);
        GoldButton printPassBtn = new GoldButton("Print Pass", false);
        GoldButton deleteOrderBtn = new GoldButton("Delete Order", false);

        if (!AuthService.isAdmin()) {
            deleteOrderBtn.setEnabled(false);
            deleteOrderBtn.setToolTipText("Administrator privileges required to delete orders");
        }

        assignVisitBtn.addActionListener(e -> updateSelectedOrderVisit());
        arrivedBtn.addActionListener(e -> convertArrivedOrderToInventory());
        printPassBtn.addActionListener(e -> printSelectedVisitPass());
        deleteOrderBtn.addActionListener(e -> deleteSelectedOrder());

        scheduleBar.add(lbl("Visit:"));
        scheduleBar.add(editVisitDateField);
        scheduleBar.add(editVisitTimeCombo);
        scheduleBar.add(lbl("Status:"));
        scheduleBar.add(editStatusCombo);
        scheduleBar.add(assignVisitBtn);
        scheduleBar.add(arrivedBtn);
        scheduleBar.add(printPassBtn);
        scheduleBar.add(deleteOrderBtn);

        top.add(title, BorderLayout.NORTH);
        top.add(scheduleBar, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(360);
        split.setOpaque(false);
        split.setBorder(null);

        RoundedPanel formCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        formCard.setLayout(new GridLayout(0, 1, 6, 6));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel fTitle = new JLabel("Take New Import / Pre-Order");
        fTitle.setFont(AutoWorldTheme.FONT_SUBTITLE);
        fTitle.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JPanel custRow = new JPanel(new BorderLayout(6, 0));
        custRow.setOpaque(false);
        customerCombo = new JComboBox<>();
        AutoWorldTheme.styleComboBox(customerCombo);
        GoldButton newCustBtn = new GoldButton("+ New", false);
        newCustBtn.addActionListener(e -> {
            Window win = SwingUtilities.getWindowAncestor(this);
            CustomerQuickRegisterDialog reg = new CustomerQuickRegisterDialog(win);
            reg.setVisible(true);
            reg.getCreatedCustomer().ifPresent(c -> refreshAll());
        });
        custRow.add(customerCombo, BorderLayout.CENTER);
        custRow.add(newCustBtn, BorderLayout.EAST);

        importModelField = new JTextField("2026 Toyota Land Cruiser ZX (Japan Import)");
        AutoWorldTheme.styleTextField(importModelField);

        orderTypeCombo = new JComboBox<>(new String[]{"PURCHASE_IMPORT", "RENTAL_PREBOOKING_IMPORT"});
        AutoWorldTheme.styleComboBox(orderTypeCombo);

        visitDateField = new JTextField(LocalDate.now().plusDays(7).toString());
        AutoWorldTheme.styleTextField(visitDateField);

        visitTimeCombo = new JComboBox<>(new String[]{"11:00 AM", "01:00 PM", "03:00 PM", "04:30 PM", "06:00 PM"});
        visitTimeCombo.setSelectedItem("03:00 PM");
        AutoWorldTheme.styleComboBox(visitTimeCombo);

        notesField = new JTextField("Customer will visit showroom on scheduled date/time");
        AutoWorldTheme.styleTextField(notesField);

        GoldButton createBtn = new GoldButton("Book Import & Assign Visit Time");
        createBtn.addActionListener(e -> createImportOrder());

        formCard.add(fTitle);
        formCard.add(lbl("Customer:")); formCard.add(custRow);
        formCard.add(lbl("Vehicle to Import / Arrange:")); formCard.add(importModelField);
        formCard.add(lbl("Order Type:")); formCard.add(orderTypeCombo);
        formCard.add(lbl("Visit Date (YYYY-MM-DD):")); formCard.add(visitDateField);
        formCard.add(lbl("Visit Time:")); formCard.add(visitTimeCombo);
        formCard.add(lbl("Notes:")); formCard.add(notesField);
        formCard.add(createBtn);

        tableModel = new DefaultTableModel(
            new String[]{"Order #", "Ordered On", "Customer", "Vehicle / Import Model", "Type", "Visit Date", "Visit Time", "Status", "Notes"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        AutoWorldTheme.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateSelectedOrderEditor();
        });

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

        orders = orderService.getAllOrders();
        tableModel.setRowCount(0);
        for (VehicleOrder o : orders) {
            tableModel.addRow(new Object[]{
                o.getOrderNumber(),
                o.getOrderDate(),
                o.getCustomer().getFullName(),
                o.getVehicleDisplayTitle(),
                o.getOrderType(),
                o.getScheduledVisitDate() != null ? o.getScheduledVisitDate() : "Pending",
                o.getScheduledVisitTime() != null ? o.getScheduledVisitTime() : "-",
                o.getOrderStatus(),
                o.getNotes()
            });
        }
    }

    private VehicleOrder getSelectedOrder() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= orders.size()) {
            JOptionPane.showMessageDialog(this, "Please select an order row from the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return orders.get(row);
    }

    private void populateSelectedOrderEditor() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= orders.size()) return;
        VehicleOrder o = orders.get(row);
        if (o.getScheduledVisitDate() != null) {
            editVisitDateField.setText(o.getScheduledVisitDate().toString());
        }
        if (o.getScheduledVisitTime() != null) {
            editVisitTimeCombo.setSelectedItem(o.getScheduledVisitTime());
        }
        editStatusCombo.setSelectedItem(o.getOrderStatus());
    }

    private void createImportOrder() {
        try {
            Customer c = (Customer) customerCombo.getSelectedItem();
            if (c == null) return;
            VehicleOrder created = orderService.createImportOrder(
                c.getCustomerId(),
                null,
                importModelField.getText(),
                (String) orderTypeCombo.getSelectedItem(),
                LocalDate.parse(visitDateField.getText().trim()),
                (String) visitTimeCombo.getSelectedItem(),
                notesField.getText()
            );
            refreshAll();
            int printNow = JOptionPane.showConfirmDialog(this,
                "Import Order " + created.getOrderNumber() + " booked!\nVisit Scheduled: " + created.getFormattedVisitSchedule()
                + "\n\nOpen Printable Showroom Visit Pass in Browser?",
                "Import Order Scheduled", JOptionPane.YES_NO_OPTION);
            if (printNow == JOptionPane.YES_OPTION) {
                created.setCustomer(c);
                DocumentExportUtils.exportVisitPassToPrintableHtml(created, this);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Order Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSelectedOrderVisit() {
        VehicleOrder o = getSelectedOrder();
        if (o == null) return;
        try {
            LocalDate vDate = LocalDate.parse(editVisitDateField.getText().trim());
            String vTime = (String) editVisitTimeCombo.getSelectedItem();
            String status = (String) editStatusCombo.getSelectedItem();
            String updatedNote = "Car ready for showroom visit on " + vDate + " at " + vTime;

            orderService.scheduleVisitAndStatus(o.getOrderId(), vDate, vTime, status, updatedNote);
            refreshAll();
            JOptionPane.showMessageDialog(this,
                "Visit Schedule Confirmed: " + vDate + " at " + vTime + " [" + status + "]",
                "Updated", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Schedule Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void convertArrivedOrderToInventory() {
        VehicleOrder o = getSelectedOrder();
        if (o == null) return;

        Window win = SwingUtilities.getWindowAncestor(this);
        new VehicleFormDialog(
            win,
            vehicleService,
            null,
            o.getVehicleDisplayTitle(),
            "Imported for Customer " + o.getCustomer().getFullName() + " (Order #" + o.getOrderNumber() + ")",
            savedVehicle -> {
                orderService.markImportedCarArrivedInFleet(o.getOrderId(), savedVehicle.getVehicleId(), savedVehicle.getRegistrationNumber());
                refreshAll();
                if (onFleetUpdated != null) onFleetUpdated.run();
                JOptionPane.showMessageDialog(this,
                    savedVehicle.getShortTitle() + " is now LIVE in Showroom Inventory and Order #" + o.getOrderNumber() + " is marked READY_FOR_PICKUP!",
                    "Imported Car Added to Fleet", JOptionPane.INFORMATION_MESSAGE);
            }
        ).setVisible(true);
    }

    private void printSelectedVisitPass() {
        VehicleOrder o = getSelectedOrder();
        if (o == null) return;
        DocumentExportUtils.exportVisitPassToPrintableHtml(o, this);
    }

    private void deleteSelectedOrder() {
        try {
            AuthService.requireAdmin();
            VehicleOrder o = getSelectedOrder();
            if (o == null) return;

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete Order #" + o.getOrderNumber() + " (" + o.getVehicleDisplayTitle()
                + " — Status: " + o.getOrderStatus() + ") permanently?",
                "Confirm Order Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION) {
                orderService.deleteOrder(o.getOrderId());
                refreshAll();
                if (onFleetUpdated != null) onFleetUpdated.run();
                JOptionPane.showMessageDialog(
                    this,
                    "Order #" + o.getOrderNumber() + " deleted successfully!",
                    "Order Deleted",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Delete Order Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
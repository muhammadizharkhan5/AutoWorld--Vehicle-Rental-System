package com.vehiclerental.ui.panels;

import com.vehiclerental.models.Customer;
import com.vehiclerental.models.Rental;
import com.vehiclerental.models.Sale;
import com.vehiclerental.services.AuthService;
import com.vehiclerental.services.CustomerService;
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

public class CustomerPanel extends JPanel {

    private final CustomerService customerService = new CustomerService();
    private final Runnable onDataChanged;

    private JTextField searchField, nameField, phoneField, emailField, addressField;
    private DefaultTableModel customerModel, rentalHistModel, saleHistModel;
    private JTable customerTable;
    private List<Customer> customers = new ArrayList<>();
    private Customer selectedCustomer;

    public CustomerPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        initUI();
        reloadCustomers();
    }

    private void initUI() {
        setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);
        JLabel title = new JLabel("Customer Directory & Transaction Histories");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setOpaque(false);
        searchField = new JTextField(20);
        AutoWorldTheme.styleTextField(searchField);
        GoldButton searchBtn = new GoldButton("Search");
        searchBtn.addActionListener(e -> reloadCustomers());
        searchField.addActionListener(e -> reloadCustomers());
        searchBar.add(new JLabel("Search:") {{ setForeground(AutoWorldTheme.TEXT_SECONDARY); }});
        searchBar.add(searchField);
        searchBar.add(searchBtn);

        top.add(title, BorderLayout.WEST);
        top.add(searchBar, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(340);
        split.setOpaque(false);
        split.setBorder(null);

        RoundedPanel formCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        formCard.setLayout(new GridLayout(0, 1, 6, 6));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel formTitle = new JLabel("Customer Profile Form");
        formTitle.setFont(AutoWorldTheme.FONT_SUBTITLE);
        formTitle.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        nameField = new JTextField(); AutoWorldTheme.styleTextField(nameField);
        phoneField = new JTextField(); AutoWorldTheme.styleTextField(phoneField);
        emailField = new JTextField(); AutoWorldTheme.styleTextField(emailField);
        addressField = new JTextField(); AutoWorldTheme.styleTextField(addressField);

        GoldButton addBtn = new GoldButton("Add Customer");
        GoldButton updateBtn = new GoldButton("Update Selected", false);
        GoldButton deleteBtn = new GoldButton("Delete Selected", false);
        GoldButton clearBtn = new GoldButton("Clear Form", false);

        if (!AuthService.isAdmin()) {
            deleteBtn.setEnabled(false);
            deleteBtn.setToolTipText("Administrator role required to delete customers");
        }

        addBtn.addActionListener(e -> addCustomer());
        updateBtn.addActionListener(e -> updateCustomer());
        deleteBtn.addActionListener(e -> deleteCustomer());
        clearBtn.addActionListener(e -> clearForm());

        formCard.add(formTitle);
        formCard.add(lbl("Full Name:")); formCard.add(nameField);
        formCard.add(lbl("Phone Number:")); formCard.add(phoneField);
        formCard.add(lbl("Email Address:")); formCard.add(emailField);
        formCard.add(lbl("Residential / Office Address:")); formCard.add(addressField);
        formCard.add(addBtn);
        formCard.add(updateBtn);
        formCard.add(deleteBtn);
        formCard.add(clearBtn);

        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 0, 12));
        rightPanel.setOpaque(false);

        customerModel = new DefaultTableModel(new String[]{"ID", "Full Name", "Phone", "Email", "Address", "Registered"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        customerTable = new JTable(customerModel);
        AutoWorldTheme.styleTable(customerTable);
        customerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onRowSelected();
        });

        JScrollPane custScroll = new JScrollPane(customerTable);
        custScroll.setBorder(BorderFactory.createLineBorder(AutoWorldTheme.BORDER_SUBTLE));
        custScroll.getViewport().setBackground(AutoWorldTheme.CARD_BG);

        JTabbedPane historyTabs = new JTabbedPane();
        historyTabs.setFont(AutoWorldTheme.FONT_BODY_BOLD);

        rentalHistModel = new DefaultTableModel(new String[]{"Rental #", "Vehicle", "Start Date", "Due Date", "Return Date", "Total (PKR)", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable rHistTable = new JTable(rentalHistModel);
        AutoWorldTheme.styleTable(rHistTable);

        saleHistModel = new DefaultTableModel(new String[]{"Receipt #", "Vehicle", "Sale Date", "Total Paid (PKR)", "Payment Method"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable sHistTable = new JTable(saleHistModel);
        AutoWorldTheme.styleTable(sHistTable);

        historyTabs.addTab("Selected Customer Rental History", new JScrollPane(rHistTable));
        historyTabs.addTab("Selected Customer Purchase History", new JScrollPane(sHistTable));

        rightPanel.add(custScroll);
        rightPanel.add(historyTabs);

        split.setLeftComponent(formCard);
        split.setRightComponent(rightPanel);
        add(split, BorderLayout.CENTER);
    }

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t);
        l.setFont(AutoWorldTheme.FONT_SMALL);
        l.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        return l;
    }

    public final void reloadCustomers() {
        customers = customerService.searchCustomers(searchField.getText());
        customerModel.setRowCount(0);
        for (Customer c : customers) {
            customerModel.addRow(new Object[]{
                c.getCustomerId(), c.getFullName(), c.getPhoneNumber(),
                c.getEmail(), c.getAddress(), c.getRegistrationDate()
            });
        }
    }

    private void onRowSelected() {
        int row = customerTable.getSelectedRow();
        if (row < 0 || row >= customers.size()) return;
        selectedCustomer = customers.get(row);
        nameField.setText(selectedCustomer.getFullName());
        phoneField.setText(selectedCustomer.getPhoneNumber());
        emailField.setText(selectedCustomer.getEmail());
        addressField.setText(selectedCustomer.getAddress());

        rentalHistModel.setRowCount(0);
        for (Rental r : customerService.getCustomerRentalHistory(selectedCustomer.getCustomerId())) {
            rentalHistModel.addRow(new Object[]{
                r.getRentalId(), r.getVehicle().getShortTitle(), r.getRentalDate(),
                r.getDueDate(), r.getReturnDate() != null ? r.getReturnDate() : "Active",
                CurrencyUtils.formatPKR(r.getTotalAmount()), r.getRentalStatus()
            });
        }

        saleHistModel.setRowCount(0);
        for (Sale s : customerService.getCustomerPurchaseHistory(selectedCustomer.getCustomerId())) {
            saleHistModel.addRow(new Object[]{
                s.getReceiptNumber(), s.getVehicle().getShortTitle(), s.getSaleDate(),
                CurrencyUtils.formatPKR(s.getTotalAmount()), s.getPaymentMethod()
            });
        }
    }

    private void addCustomer() {
        try {
            Customer c = new Customer(nameField.getText(), phoneField.getText(), emailField.getText(), addressField.getText(), LocalDate.now());
            customerService.addCustomer(c);
            clearForm();
            reloadCustomers();
            if (onDataChanged != null) onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Customer registered successfully!", "Added", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCustomer() {
        if (selectedCustomer == null) {
            JOptionPane.showMessageDialog(this, "Select a customer from the table first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            selectedCustomer.setFullName(nameField.getText());
            selectedCustomer.setPhoneNumber(phoneField.getText());
            selectedCustomer.setEmail(emailField.getText());
            selectedCustomer.setAddress(addressField.getText());
            customerService.updateCustomer(selectedCustomer);
            reloadCustomers();
            JOptionPane.showMessageDialog(this, "Customer updated!", "Updated", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCustomer() {
        AuthService.requireAdmin();
        if (selectedCustomer == null) return;
        int ok = JOptionPane.showConfirmDialog(this, "Delete customer " + selectedCustomer.getFullName() + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                customerService.deleteCustomer(selectedCustomer.getCustomerId());
                clearForm();
                reloadCustomers();
                if (onDataChanged != null) onDataChanged.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Delete", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        selectedCustomer = null;
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
        customerTable.clearSelection();
    }
}
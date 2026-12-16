package com.vehiclerental.ui.dialogs;

import com.vehiclerental.models.Customer;
import com.vehiclerental.models.Rental;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.services.AuthService;
import com.vehiclerental.services.CustomerService;
import com.vehiclerental.services.RentalService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.utils.CurrencyUtils;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class QuickRentDialog extends JDialog {

    private final Vehicle vehicle;
    private final RentalService rentalService = new RentalService();
    private final CustomerService customerService = new CustomerService();
    private final Runnable onSuccess;

    private Customer lockedCustomer;
    private JComboBox<Customer> customerCombo;
    private JTextField startDateField;
    private JTextField dueDateField;
    private JComboBox<String> paymentMethodCombo;
    private JTextField notesField;
    private JLabel quoteLabel;

    public QuickRentDialog(Window owner, Vehicle vehicle, Runnable onSuccess) {
        super(owner, "Rent Vehicle — " + vehicle.getShortTitle(), ModalityType.APPLICATION_MODAL);
        this.vehicle = vehicle;
        this.onSuccess = onSuccess;
        this.lockedCustomer = AuthService.getCurrentCustomer();
        initUI();
    }

    private void initUI() {
        setSize(510, 460);
        setLocationRelativeTo(getOwner());
        getContentPane().setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(12, 12));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel header = new JLabel("Book Rental: " + vehicle.getShortTitle());
        header.setFont(AutoWorldTheme.FONT_TITLE);
        header.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.setOpaque(false);

        if (lockedCustomer != null) {
            form.add(makeLabel("Booking Customer (Your Registered Account):"));
            JLabel selfLbl = new JLabel("  " + lockedCustomer.getFullName() + "  (" + lockedCustomer.getPhoneNumber() + ")");
            selfLbl.setFont(AutoWorldTheme.FONT_BODY_BOLD);
            selfLbl.setForeground(AutoWorldTheme.GOLD_PRIMARY);
            form.add(selfLbl);
        } else {
            form.add(makeLabel("Select Customer (or Register New Walk-in Customer):"));
            JPanel custRow = new JPanel(new BorderLayout(8, 0));
            custRow.setOpaque(false);
            customerCombo = new JComboBox<>();
            AutoWorldTheme.styleComboBox(customerCombo);
            reloadCustomerDropdown(null);

            GoldButton newCustBtn = new GoldButton("+ Register New", false);
            newCustBtn.addActionListener(e -> {
                CustomerQuickRegisterDialog regDlg = new CustomerQuickRegisterDialog(this);
                regDlg.setVisible(true);
                regDlg.getCreatedCustomer().ifPresent(this::reloadCustomerDropdown);
            });

            custRow.add(customerCombo, BorderLayout.CENTER);
            custRow.add(newCustBtn, BorderLayout.EAST);
            form.add(custRow);
        }

        startDateField = new JTextField(LocalDate.now().toString());
        AutoWorldTheme.styleTextField(startDateField);

        dueDateField = new JTextField(LocalDate.now().plusDays(3).toString());
        AutoWorldTheme.styleTextField(dueDateField);

        paymentMethodCombo = new JComboBox<>(new String[]{"CARD", "BANK_TRANSFER", "CASH"});
        AutoWorldTheme.styleComboBox(paymentMethodCombo);

        notesField = new JTextField(lockedCustomer != null ? "Self-service showroom booking" : "Showroom desk booking");
        AutoWorldTheme.styleTextField(notesField);

        quoteLabel = new JLabel();
        quoteLabel.setFont(AutoWorldTheme.FONT_SUBTITLE);
        quoteLabel.setForeground(AutoWorldTheme.STATUS_AVAILABLE);
        recalculateQuote();

        GoldButton calcBtn = new GoldButton("Recalculate Rental Quote", false);
        calcBtn.addActionListener(e -> recalculateQuote());

        form.add(makeLabel("Rental Start Date (YYYY-MM-DD):"));
        form.add(startDateField);
        form.add(makeLabel("Due Return Date (YYYY-MM-DD):"));
        form.add(dueDateField);
        form.add(makeLabel("Payment Method:"));
        form.add(paymentMethodCombo);
        form.add(makeLabel("Agreement Notes:"));
        form.add(notesField);
        form.add(calcBtn);
        form.add(quoteLabel);

        add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        GoldButton cancelBtn = new GoldButton("Cancel", false);
        GoldButton confirmBtn = new GoldButton("Confirm & Book Rental");

        cancelBtn.addActionListener(e -> dispose());
        confirmBtn.addActionListener(e -> submitRental());

        actions.add(cancelBtn);
        actions.add(confirmBtn);
        add(actions, BorderLayout.SOUTH);
    }

    private void reloadCustomerDropdown(Customer selectTarget) {
        customerCombo.removeAllItems();
        List<Customer> all = customerService.getAllCustomers();
        for (Customer c : all) {
            customerCombo.addItem(c);
            if (selectTarget != null && c.getCustomerId() == selectTarget.getCustomerId()) {
                customerCombo.setSelectedItem(c);
            }
        }
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AutoWorldTheme.FONT_SMALL);
        l.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        return l;
    }

    private void recalculateQuote() {
        try {
            LocalDate start = LocalDate.parse(startDateField.getText().trim());
            LocalDate due = LocalDate.parse(dueDateField.getText().trim());
            double quote = rentalService.calculateRentalQuote(vehicle, start, due);
            quoteLabel.setText("Estimated Total: " + CurrencyUtils.formatPKR(quote));
        } catch (Exception ex) {
            quoteLabel.setText("Invalid dates — use YYYY-MM-DD format");
        }
    }

    private void submitRental() {
        try {
            Customer customer = lockedCustomer != null ? lockedCustomer : (Customer) customerCombo.getSelectedItem();
            if (customer == null) {
                JOptionPane.showMessageDialog(this, "Please select or register a customer first.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            LocalDate start = LocalDate.parse(startDateField.getText().trim());
            LocalDate due = LocalDate.parse(dueDateField.getText().trim());
            int staffId = AuthService.getCurrentUser() != null ? AuthService.getCurrentUser().getUserId() : 1;

            Rental rental = rentalService.createRental(
                vehicle.getVehicleId(),
                customer.getCustomerId(),
                staffId,
                start,
                due,
                (String) paymentMethodCombo.getSelectedItem(),
                notesField.getText()
            );

            JOptionPane.showMessageDialog(this,
                "Rental #" + rental.getRentalId() + " confirmed for " + customer.getFullName() + "!\n"
                + "Total Charged: " + CurrencyUtils.formatPKR(rental.getTotalAmount()),
                "Rental Confirmed", JOptionPane.INFORMATION_MESSAGE);
            if (onSuccess != null) onSuccess.run();
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Rental Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
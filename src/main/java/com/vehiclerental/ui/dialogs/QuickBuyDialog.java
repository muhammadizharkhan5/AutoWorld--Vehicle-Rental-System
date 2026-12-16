package com.vehiclerental.ui.dialogs;

import com.vehiclerental.models.Customer;
import com.vehiclerental.models.Sale;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.services.AuthService;
import com.vehiclerental.services.CustomerService;
import com.vehiclerental.services.SalesService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.utils.CurrencyUtils;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class QuickBuyDialog extends JDialog {

    private final Vehicle vehicle;
    private final SalesService salesService = new SalesService();
    private final CustomerService customerService = new CustomerService();
    private final Runnable onSuccess;

    private Customer lockedCustomer;
    private JComboBox<Customer> customerCombo;
    private JComboBox<String> paymentMethodCombo;
    private JTextField notesField;

    public QuickBuyDialog(Window owner, Vehicle vehicle, Runnable onSuccess) {
        super(owner, "Purchase Vehicle — " + vehicle.getShortTitle(), ModalityType.APPLICATION_MODAL);
        this.vehicle = vehicle;
        this.onSuccess = onSuccess;
        this.lockedCustomer = AuthService.getCurrentCustomer();
        initUI();
    }

    private void initUI() {
        setSize(510, 440);
        setLocationRelativeTo(getOwner());
        getContentPane().setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(12, 12));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel header = new JLabel("Purchase Vehicle: " + vehicle.getShortTitle());
        header.setFont(AutoWorldTheme.FONT_TITLE);
        header.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.setOpaque(false);

        if (lockedCustomer != null) {
            form.add(makeLabel("Buyer (Your Registered Account):"));
            JLabel selfLbl = new JLabel("  " + lockedCustomer.getFullName() + "  (" + lockedCustomer.getPhoneNumber() + ")");
            selfLbl.setFont(AutoWorldTheme.FONT_BODY_BOLD);
            selfLbl.setForeground(AutoWorldTheme.GOLD_PRIMARY);
            form.add(selfLbl);
        } else {
            form.add(makeLabel("Select Buyer (or Register New Customer):"));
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

        paymentMethodCombo = new JComboBox<>(new String[]{"BANK_TRANSFER", "CASH", "CARD", "FINANCING"});
        AutoWorldTheme.styleComboBox(paymentMethodCombo);

        notesField = new JTextField(lockedCustomer != null ? "Self-service showroom purchase" : "Direct showroom vehicle purchase");
        AutoWorldTheme.styleTextField(notesField);

        JLabel priceInfo = new JLabel("Base Price: " + CurrencyUtils.formatPKR(vehicle.getSalePrice())
            + "   |   Tax: " + CurrencyUtils.formatPKR(vehicle.calculateSaleTax()));
        priceInfo.setFont(AutoWorldTheme.FONT_BODY);
        priceInfo.setForeground(AutoWorldTheme.TEXT_PRIMARY);

        JLabel totalInfo = new JLabel("Grand Total Payable: " + CurrencyUtils.formatPKR(vehicle.calculateTotalPurchaseAmount()));
        totalInfo.setFont(AutoWorldTheme.FONT_SUBTITLE);
        totalInfo.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        form.add(makeLabel("Payment Method:"));
        form.add(paymentMethodCombo);
        form.add(makeLabel("Sale Notes:"));
        form.add(notesField);
        form.add(priceInfo);
        form.add(totalInfo);

        add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        GoldButton cancelBtn = new GoldButton("Cancel", false);
        GoldButton buyBtn = new GoldButton("Complete Sale & Generate Receipt");

        cancelBtn.addActionListener(e -> dispose());
        buyBtn.addActionListener(e -> executePurchase());

        actions.add(cancelBtn);
        actions.add(buyBtn);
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

    private void executePurchase() {
        try {
            Customer customer = lockedCustomer != null ? lockedCustomer : (Customer) customerCombo.getSelectedItem();
            if (customer == null) {
                JOptionPane.showMessageDialog(this, "Please select or register a buyer.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int staffId = AuthService.getCurrentUser() != null ? AuthService.getCurrentUser().getUserId() : 1;

            Sale sale = salesService.recordSale(
                vehicle.getVehicleId(),
                customer.getCustomerId(),
                staffId,
                LocalDate.now(),
                (String) paymentMethodCombo.getSelectedItem(),
                notesField.getText()
            );

            String receipt = """
                ===========================================
                     AUTOWORLD OFFICIAL SALE RECEIPT
                ===========================================
                Receipt No  : %s
                Date        : %s
                Buyer       : %s
                Vehicle     : %s [%s]
                Base Price  : %s
                Tax         : %s
                Total Paid  : %s
                Method      : %s
                ===========================================
                """.formatted(
                sale.getReceiptNumber(),
                sale.getSaleDate(),
                customer.getFullName(),
                vehicle.getDisplayName(),
                vehicle.getRegistrationNumber(),
                CurrencyUtils.formatPKR(sale.getSalePrice()),
                CurrencyUtils.formatPKR(sale.getTaxAmount()),
                CurrencyUtils.formatPKR(sale.getTotalAmount()),
                sale.getPaymentMethod()
            );

            JOptionPane.showMessageDialog(this, receipt, "Sale Completed — Official Receipt", JOptionPane.INFORMATION_MESSAGE);
            if (onSuccess != null) onSuccess.run();
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Sale Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
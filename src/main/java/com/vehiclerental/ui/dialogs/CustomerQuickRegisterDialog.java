package com.vehiclerental.ui.dialogs;

import com.vehiclerental.models.Customer;
import com.vehiclerental.services.CustomerService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.Optional;

public class CustomerQuickRegisterDialog extends JDialog {

    private final CustomerService customerService = new CustomerService();
    private Customer createdCustomer;

    private JTextField nameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField addressField;

    public CustomerQuickRegisterDialog(Window owner) {
        super(owner, "Register New Customer", ModalityType.APPLICATION_MODAL);
        initUI();
    }

    private void initUI() {
        setSize(440, 390);
        setLocationRelativeTo(getOwner());
        getContentPane().setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(12, 12));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("New Customer Registration");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.setOpaque(false);

        nameField = new JTextField(); AutoWorldTheme.styleTextField(nameField);
        phoneField = new JTextField(); AutoWorldTheme.styleTextField(phoneField);
        emailField = new JTextField(); AutoWorldTheme.styleTextField(emailField);
        addressField = new JTextField(); AutoWorldTheme.styleTextField(addressField);

        form.add(lbl("Customer Full Name:")); form.add(nameField);
        form.add(lbl("Phone Number (e.g. 0300-1234567):")); form.add(phoneField);
        form.add(lbl("Email Address:")); form.add(emailField);
        form.add(lbl("City / Residential Address:")); form.add(addressField);
        add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        GoldButton cancelBtn = new GoldButton("Cancel", false);
        GoldButton saveBtn = new GoldButton("Register & Select");

        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> registerCustomer());

        footer.add(cancelBtn);
        footer.add(saveBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AutoWorldTheme.FONT_SMALL);
        l.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        return l;
    }

    private void registerCustomer() {
        try {
            Customer c = new Customer(
                nameField.getText(),
                phoneField.getText(),
                emailField.getText(),
                addressField.getText(),
                LocalDate.now()
            );
            createdCustomer = customerService.addCustomer(c);
            JOptionPane.showMessageDialog(this,
                "Customer '" + createdCustomer.getFullName() + "' registered successfully!",
                "Registered", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Optional<Customer> getCreatedCustomer() {
        return Optional.ofNullable(createdCustomer);
    }
}
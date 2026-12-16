package com.vehiclerental.ui.frames;

import com.vehiclerental.models.Customer;
import com.vehiclerental.services.AuthService;
import com.vehiclerental.services.CustomerService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.ui.theme.RoundedPanel;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();
    private final CustomerService customerService = new CustomerService();

    // New Customer Registration Fields
    private JTextField regNameField;
    private JTextField regPhoneField;
    private JTextField regEmailField;
    private JTextField regAddressField;

    // Returning Customer Field
    private JTextField returningIdentifierField;

    // Staff / Admin Fields
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        initUI();
    }

    private void initUI() {
        setTitle("AutoWorld — Customer Registration & Showroom Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 600);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new GridLayout(1, 2));

        // Left Luxury Brand Showcase Panel
        JPanel brandSide = new JPanel(new BorderLayout(16, 16));
        brandSide.setBackground(AutoWorldTheme.SIDEBAR_BG);
        brandSide.setBorder(BorderFactory.createEmptyBorder(42, 36, 42, 36));

        JLabel logo = new JLabel("AUTOWORLD");
        logo.setFont(new Font("SansSerif", Font.BOLD, 34));
        logo.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JLabel tagline = new JLabel("<html><div style='line-height:1.55;'>"
            + "<b style='color:#F8FAFC;font-size:15px;'>Welcome to AutoWorld Showroom</b><br><br>"
            + "Arriving customers can register their own profile in seconds to browse 100+ luxury &amp; fleet vehicles, rent cars, or purchase with instant receipts.<br><br>"
            + "<span style='color:#D4AF37;'>&#9733;</span> Instant Customer Self-Registration<br>"
            + "<span style='color:#D4AF37;'>&#9733;</span> Direct Bookings Under Your Own Name<br>"
            + "<span style='color:#D4AF37;'>&#9733;</span> Separate Admin &amp; Staff Management Portal"
            + "</div></html>");
        tagline.setFont(AutoWorldTheme.FONT_BODY);
        tagline.setForeground(AutoWorldTheme.TEXT_SECONDARY);

        JLabel staffHint = new JLabel("<html><span style='color:#94A3B8;'>Staff/Admin Demo:</span> "
            + "<b style='color:#D4AF37;'>admin / admin123</b> &nbsp;|&nbsp; <b style='color:#F8FAFC;'>staff / staff123</b></html>");
        staffHint.setFont(AutoWorldTheme.FONT_SMALL);

        brandSide.add(logo, BorderLayout.NORTH);
        brandSide.add(tagline, BorderLayout.CENTER);
        brandSide.add(staffHint, BorderLayout.SOUTH);

        // Right Portal Tabs (1. New Customer Register | 2. Returning Customer | 3. Staff/Admin)
        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.setBackground(AutoWorldTheme.NAVY_BG);
        rightWrapper.setBorder(BorderFactory.createEmptyBorder(26, 26, 26, 26));

        JTabbedPane portalTabs = new JTabbedPane();
        portalTabs.setFont(AutoWorldTheme.FONT_BODY_BOLD);

        portalTabs.addTab("New Customer Register", buildNewCustomerTab());
        portalTabs.addTab("Returning Customer", buildReturningCustomerTab());
        portalTabs.addTab("Staff / Admin Login", buildStaffLoginTab());

        rightWrapper.add(portalTabs, BorderLayout.CENTER);

        add(brandSide);
        add(rightWrapper);
    }

    private JPanel buildNewCustomerTab() {
        RoundedPanel card = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        card.setLayout(new GridLayout(0, 1, 6, 6));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel title = new JLabel("Register With Your Own Name");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JLabel sub = new JLabel("Create your customer profile to rent or buy vehicles");
        sub.setFont(AutoWorldTheme.FONT_SMALL);
        sub.setForeground(AutoWorldTheme.TEXT_SECONDARY);

        regNameField = new JTextField(); AutoWorldTheme.styleTextField(regNameField);
        regPhoneField = new JTextField(); AutoWorldTheme.styleTextField(regPhoneField);
        regEmailField = new JTextField(); AutoWorldTheme.styleTextField(regEmailField);
        regAddressField = new JTextField(); AutoWorldTheme.styleTextField(regAddressField);

        GoldButton registerBtn = new GoldButton("Register & Enter Showroom");
        registerBtn.addActionListener(e -> handleCustomerRegistration());

        card.add(title);
        card.add(sub);
        card.add(makeFieldLabel("Your Full Name (e.g. Muhammad Izhar Khan)"));
        card.add(regNameField);
        card.add(makeFieldLabel("Phone Number (e.g. 0300-1234567)"));
        card.add(regPhoneField);
        card.add(makeFieldLabel("Email Address (e.g. izhar@email.com)"));
        card.add(regEmailField);
        card.add(makeFieldLabel("City / Address (e.g. Karachi, Pakistan)"));
        card.add(regAddressField);
        card.add(registerBtn);
        return card;
    }

    private JPanel buildReturningCustomerTab() {
        RoundedPanel card = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        card.setLayout(new GridLayout(0, 1, 10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(34, 24, 34, 24));

        JLabel title = new JLabel("Returning Customer Sign In");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JLabel sub = new JLabel("Enter the Phone Number or Email you registered with:");
        sub.setFont(AutoWorldTheme.FONT_BODY);
        sub.setForeground(AutoWorldTheme.TEXT_SECONDARY);

        returningIdentifierField = new JTextField();
        AutoWorldTheme.styleTextField(returningIdentifierField);
        returningIdentifierField.addActionListener(e -> handleReturningCustomerLogin());

        GoldButton enterBtn = new GoldButton("Access My Customer Showroom");
        enterBtn.addActionListener(e -> handleReturningCustomerLogin());

        card.add(title);
        card.add(sub);
        card.add(makeFieldLabel("Registered Phone Number or Email"));
        card.add(returningIdentifierField);
        card.add(enterBtn);
        return card;
    }

    private JPanel buildStaffLoginTab() {
        RoundedPanel card = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        card.setLayout(new GridLayout(0, 1, 8, 8));
        card.setBorder(BorderFactory.createEmptyBorder(28, 24, 28, 24));

        JLabel title = new JLabel("Staff & Admin Portal");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.TEXT_PRIMARY);

        JLabel sub = new JLabel("Authorized showroom management access");
        sub.setFont(AutoWorldTheme.FONT_SMALL);
        sub.setForeground(AutoWorldTheme.TEXT_SECONDARY);

        usernameField = new JTextField("admin");
        AutoWorldTheme.styleTextField(usernameField);

        passwordField = new JPasswordField("admin123");
        AutoWorldTheme.styleTextField(passwordField);
        passwordField.addActionListener(e -> performStaffLogin());

        GoldButton loginBtn = new GoldButton("Login to Admin Dashboard");
        loginBtn.addActionListener(e -> performStaffLogin());

        card.add(title);
        card.add(sub);
        card.add(makeFieldLabel("Username"));
        card.add(usernameField);
        card.add(makeFieldLabel("Password"));
        card.add(passwordField);
        card.add(loginBtn);
        return card;
    }

    private JLabel makeFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        l.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        return l;
    }

    private void handleCustomerRegistration() {
        try {
            Customer newCust = new Customer(
                regNameField.getText(),
                regPhoneField.getText(),
                regEmailField.getText(),
                regAddressField.getText(),
                LocalDate.now()
            );
            Customer saved = customerService.addCustomer(newCust);
            AuthService.setCurrentCustomer(saved);

            JOptionPane.showMessageDialog(this,
                "Welcome to AutoWorld, " + saved.getFullName() + "!\nYour Customer ID is #" + saved.getCustomerId() + ".",
                "Registration Successful", JOptionPane.INFORMATION_MESSAGE);

            dispose();
            new CustomerPortalFrame(saved).setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleReturningCustomerLogin() {
        try {
            Customer existing = authService.loginCustomerByPhoneOrEmail(returningIdentifierField.getText());
            dispose();
            new CustomerPortalFrame(existing).setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Customer Sign In", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void performStaffLogin() {
        try {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            authService.login(username, password);
            dispose();
            new MainDashboardFrame().setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Authentication Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
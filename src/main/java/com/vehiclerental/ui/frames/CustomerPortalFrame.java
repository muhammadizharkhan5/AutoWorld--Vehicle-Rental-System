package com.vehiclerental.ui.frames;

import com.vehiclerental.models.*;
import com.vehiclerental.services.*;
import com.vehiclerental.ui.panels.ShowroomPanel;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.ui.theme.RoundedPanel;
import com.vehiclerental.utils.CurrencyUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class CustomerPortalFrame extends JFrame {

    private final Customer customer;
    private final AuthService authService = new AuthService();
    private final CustomerService customerService = new CustomerService();
    private final VehicleService vehicleService = new VehicleService();
    private final OrderService orderService = new OrderService();
    private final FeedbackService feedbackService = new FeedbackService();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private JLabel headerWelcomeLbl;
    private ShowroomPanel showroomPanel;
    private DefaultTableModel myRentalsModel;
    private DefaultTableModel myPurchasesModel;
    private DefaultTableModel myOrdersModel;
    private JTextField importVehicleSpecField;
    private JComboBox<String> orderTypeCombo;
    private JTextField preferredVisitDateField;
    private JComboBox<String> preferredVisitTimeCombo;
    private JTextField orderNotesField;
    private JComboBox<Vehicle> reviewVehicleCombo;
    private JComboBox<Integer> reviewRatingCombo;
    private JTextArea reviewCommentArea;
    private JTextField profNameField, profPhoneField, profEmailField, profAddressField;

    public CustomerPortalFrame(Customer customer) {
        this.customer = customer;
        initUI();
    }

    private void initUI() {
        setTitle("AutoWorld Customer Showroom — Welcome, " + customer.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1340, 830);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout());

        // Left Customer Sidebar
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(AutoWorldTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(255, getHeight()));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, AutoWorldTheme.BORDER_SUBTLE));

        JPanel brandBox = new JPanel(new GridLayout(3, 1, 0, 3));
        brandBox.setBackground(AutoWorldTheme.SIDEBAR_BG);
        brandBox.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));

        JLabel brand = new JLabel("AUTOWORLD");
        brand.setFont(AutoWorldTheme.FONT_BRAND);
        brand.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JLabel portalBadge = new JLabel("CUSTOMER SELF-SERVICE PORTAL");
        portalBadge.setFont(new Font("SansSerif", Font.BOLD, 10));
        portalBadge.setForeground(AutoWorldTheme.STATUS_AVAILABLE);

        headerWelcomeLbl = new JLabel("Welcome, " + customer.getFullName());
        headerWelcomeLbl.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        headerWelcomeLbl.setForeground(AutoWorldTheme.TEXT_PRIMARY);

        brandBox.add(brand);
        brandBox.add(portalBadge);
        brandBox.add(headerWelcomeLbl);
        sidebar.add(brandBox, BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(7, 1, 0, 6));
        menu.setBackground(AutoWorldTheme.SIDEBAR_BG);
        menu.setBorder(BorderFactory.createEmptyBorder(10, 12, 20, 12));

        String[][] items = {
            {"SHOWROOM", "1.  Browse & Rent/Buy Cars"},
            {"HISTORY", "2.  My Rentals & Receipts"},
            {"ORDERS", "3.  Import Orders & Visit Time"},
            {"FEEDBACK", "4.  Write Vehicle Review"},
            {"PROFILE", "5.  My Profile Details"},
            {"LOGOUT", "6.  Logout / Switch User"}
        };

        for (String[] item : items) {
            JButton btn = createNavButton(item[1], "LOGOUT".equals(item[0]));
            btn.addActionListener(e -> navigate(item[0]));
            navButtons.put(item[0], btn);
            menu.add(btn);
        }
        sidebar.add(menu, BorderLayout.CENTER);

        JPanel footer = new JPanel(new GridLayout(2, 1, 0, 2));
        footer.setBackground(AutoWorldTheme.CHARCOAL_SURFACE);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel idLbl = new JLabel("Customer ID: #" + customer.getCustomerId());
        idLbl.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        idLbl.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        JLabel phLbl = new JLabel(customer.getPhoneNumber());
        phLbl.setFont(AutoWorldTheme.FONT_SMALL);
        phLbl.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        footer.add(idLbl);
        footer.add(phLbl);
        sidebar.add(footer, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);

        // Content Cards
        contentArea.setBackground(AutoWorldTheme.NAVY_BG);
        showroomPanel = new ShowroomPanel(() -> {
            refreshHistoryTables();
            refreshOrdersTable();
        });

        contentArea.add(showroomPanel, "SHOWROOM");
        contentArea.add(buildMyHistoryPanel(), "HISTORY");
        contentArea.add(buildMyOrdersPanel(), "ORDERS");
        contentArea.add(buildMyFeedbackPanel(), "FEEDBACK");
        contentArea.add(buildMyProfilePanel(), "PROFILE");

        add(contentArea, BorderLayout.CENTER);
        navigate("SHOWROOM");
    }

    private JButton createNavButton(String text, boolean isLogout) {
        JButton btn = new JButton(text);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        btn.setBackground(AutoWorldTheme.SIDEBAR_BG);
        btn.setForeground(isLogout ? AutoWorldTheme.STATUS_SOLD : AutoWorldTheme.TEXT_SECONDARY);
        return btn;
    }

    private JPanel buildMyHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(AutoWorldTheme.NAVY_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("My Active Rentals, Past Bookings & Purchase Receipts");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        panel.add(title, BorderLayout.NORTH);

        JPanel grids = new JPanel(new GridLayout(2, 1, 0, 14));
        grids.setOpaque(false);

        myRentalsModel = new DefaultTableModel(new String[]{"Rental #", "Vehicle", "Start Date", "Due Date", "Returned", "Total (PKR)", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable rTable = new JTable(myRentalsModel);
        AutoWorldTheme.styleTable(rTable);

        myPurchasesModel = new DefaultTableModel(new String[]{"Receipt #", "Vehicle", "Purchase Date", "Base Price", "Tax", "Total Paid (PKR)", "Method"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable sTable = new JTable(myPurchasesModel);
        AutoWorldTheme.styleTable(sTable);

        RoundedPanel rCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        rCard.setLayout(new BorderLayout(8, 8));
        rCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        rCard.add(new JLabel("My Rental Agreements") {{ setFont(AutoWorldTheme.FONT_SUBTITLE); setForeground(AutoWorldTheme.STATUS_AVAILABLE); }}, BorderLayout.NORTH);
        rCard.add(new JScrollPane(rTable), BorderLayout.CENTER);

        RoundedPanel sCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        sCard.setLayout(new BorderLayout(8, 8));
        sCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        sCard.add(new JLabel("My Purchased Vehicles & Official Receipts") {{ setFont(AutoWorldTheme.FONT_SUBTITLE); setForeground(AutoWorldTheme.GOLD_PRIMARY); }}, BorderLayout.NORTH);
        sCard.add(new JScrollPane(sTable), BorderLayout.CENTER);

        grids.add(rCard);
        grids.add(sCard);
        panel.add(grids, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMyOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(AutoWorldTheme.NAVY_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("Import Orders & Scheduled Showroom Visit Appointments");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        panel.add(title, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(375);
        split.setOpaque(false);
        split.setBorder(null);

        RoundedPanel form = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        form.setLayout(new GridLayout(0, 1, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        importVehicleSpecField = new JTextField("2026 Mercedes-Benz G63 AMG (Import)");
        AutoWorldTheme.styleTextField(importVehicleSpecField);

        orderTypeCombo = new JComboBox<>(new String[]{"PURCHASE_IMPORT", "RENTAL_PREBOOKING_IMPORT"});
        AutoWorldTheme.styleComboBox(orderTypeCombo);

        preferredVisitDateField = new JTextField(LocalDate.now().plusDays(7).toString());
        AutoWorldTheme.styleTextField(preferredVisitDateField);

        preferredVisitTimeCombo = new JComboBox<>(new String[]{"11:00 AM", "01:00 PM", "03:00 PM", "04:30 PM", "06:00 PM"});
        preferredVisitTimeCombo.setSelectedItem("04:30 PM");
        AutoWorldTheme.styleComboBox(preferredVisitTimeCombo);

        orderNotesField = new JTextField("Please have the car ready for showroom inspection & delivery");
        AutoWorldTheme.styleTextField(orderNotesField);

        GoldButton submitOrderBtn = new GoldButton("Book Import & Schedule Visit");
        submitOrderBtn.addActionListener(e -> {
            try {
                VehicleOrder ord = orderService.createImportOrder(
                    customer.getCustomerId(),
                    null,
                    importVehicleSpecField.getText(),
                    (String) orderTypeCombo.getSelectedItem(),
                    LocalDate.parse(preferredVisitDateField.getText().trim()),
                    (String) preferredVisitTimeCombo.getSelectedItem(),
                    orderNotesField.getText()
                );
                refreshOrdersTable();
                JOptionPane.showMessageDialog(this,
                    "Import Order " + ord.getOrderNumber() + " Confirmed!\n"
                    + "Please visit AutoWorld Showroom on " + ord.getFormattedVisitSchedule() + " — your car will be ready!",
                    "Visit Appointment Scheduled", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Order Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        form.add(new JLabel("Request Vehicle Import") {{ setFont(AutoWorldTheme.FONT_SUBTITLE); setForeground(AutoWorldTheme.GOLD_PRIMARY); }});
        form.add(lbl("Customer: " + customer.getFullName()));
        form.add(lbl("Car Model to Import:")); form.add(importVehicleSpecField);
        form.add(lbl("Order Purpose:")); form.add(orderTypeCombo);
        form.add(lbl("Showroom Visit Date (YYYY-MM-DD):")); form.add(preferredVisitDateField);
        form.add(lbl("Showroom Visit Time:")); form.add(preferredVisitTimeCombo);
        form.add(lbl("Special Requests:")); form.add(orderNotesField);
        form.add(submitOrderBtn);

        myOrdersModel = new DefaultTableModel(
            new String[]{"Order #", "Ordered Date", "Vehicle / Import Model", "Type", "Visit Date", "Visit Time", "Status", "Instructions"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable oTable = new JTable(myOrdersModel);
        AutoWorldTheme.styleTable(oTable);

        split.setLeftComponent(form);
        split.setRightComponent(new JScrollPane(oTable));
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMyFeedbackPanel() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(AutoWorldTheme.NAVY_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("Share Your Experience & Rate Showroom Vehicles");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        panel.add(title, BorderLayout.NORTH);

        RoundedPanel card = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        card.setLayout(new GridLayout(0, 1, 8, 8));
        card.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        reviewVehicleCombo = new JComboBox<>(); AutoWorldTheme.styleComboBox(reviewVehicleCombo);
        reviewRatingCombo = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1}); AutoWorldTheme.styleComboBox(reviewRatingCombo);
        reviewCommentArea = new JTextArea("Excellent comfort, clean interior, and smooth booking process!", 4, 30);
        reviewCommentArea.setLineWrap(true);
        reviewCommentArea.setWrapStyleWord(true);
        reviewCommentArea.setBackground(AutoWorldTheme.SIDEBAR_BG);
        reviewCommentArea.setForeground(AutoWorldTheme.TEXT_PRIMARY);
        reviewCommentArea.setFont(AutoWorldTheme.FONT_BODY);

        GoldButton sendReviewBtn = new GoldButton("Publish My Review");
        sendReviewBtn.addActionListener(e -> {
            try {
                Vehicle v = (Vehicle) reviewVehicleCombo.getSelectedItem();
                if (v == null) return;
                feedbackService.submitFeedback(customer.getCustomerId(), v.getVehicleId(), (Integer) reviewRatingCombo.getSelectedItem(), reviewCommentArea.getText());
                JOptionPane.showMessageDialog(this, "Thank you " + customer.getFullName() + "! Your rating has been published.", "Review Published", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        card.add(lbl("Posting As: " + customer.getFullName()));
        card.add(lbl("Select Vehicle to Rate:")); card.add(reviewVehicleCombo);
        card.add(lbl("Star Rating (1 to 5):")); card.add(reviewRatingCombo);
        card.add(lbl("Your Review Comments:")); card.add(new JScrollPane(reviewCommentArea));
        card.add(sendReviewBtn);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        card.setPreferredSize(new Dimension(560, 440));
        wrapper.add(card);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMyProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(AutoWorldTheme.NAVY_BG);

        RoundedPanel card = new RoundedPanel(18, AutoWorldTheme.CARD_BG);
        card.setPreferredSize(new Dimension(500, 420));
        card.setLayout(new GridLayout(0, 1, 8, 8));
        card.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("My Registered Customer Profile");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        profNameField = new JTextField(customer.getFullName()); AutoWorldTheme.styleTextField(profNameField);
        profPhoneField = new JTextField(customer.getPhoneNumber()); AutoWorldTheme.styleTextField(profPhoneField);
        profEmailField = new JTextField(customer.getEmail()); AutoWorldTheme.styleTextField(profEmailField);
        profAddressField = new JTextField(customer.getAddress()); AutoWorldTheme.styleTextField(profAddressField);

        GoldButton updateBtn = new GoldButton("Save Profile Changes");
        updateBtn.addActionListener(e -> {
            try {
                customer.setFullName(profNameField.getText());
                customer.setPhoneNumber(profPhoneField.getText());
                customer.setEmail(profEmailField.getText());
                customer.setAddress(profAddressField.getText());
                customerService.updateCustomer(customer);
                headerWelcomeLbl.setText("Welcome, " + customer.getFullName());
                setTitle("AutoWorld Customer Showroom — Welcome, " + customer.getFullName());
                JOptionPane.showMessageDialog(this, "Your profile details have been updated!", "Profile Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        card.add(title);
        card.add(lbl("Full Name:")); card.add(profNameField);
        card.add(lbl("Phone Number:")); card.add(profPhoneField);
        card.add(lbl("Email Address:")); card.add(profEmailField);
        card.add(lbl("Residential Address:")); card.add(profAddressField);
        card.add(updateBtn);

        panel.add(card);
        return panel;
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AutoWorldTheme.FONT_SMALL);
        l.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        return l;
    }

    private void refreshHistoryTables() {
        myRentalsModel.setRowCount(0);
        for (Rental r : customerService.getCustomerRentalHistory(customer.getCustomerId())) {
            myRentalsModel.addRow(new Object[]{
                r.getRentalId(), r.getVehicle().getShortTitle(), r.getRentalDate(),
                r.getDueDate(), r.getReturnDate() != null ? r.getReturnDate() : "Active",
                CurrencyUtils.formatPKR(r.getTotalAmount()), r.getRentalStatus()
            });
        }

        myPurchasesModel.setRowCount(0);
        for (Sale s : customerService.getCustomerPurchaseHistory(customer.getCustomerId())) {
            myPurchasesModel.addRow(new Object[]{
                s.getReceiptNumber(), s.getVehicle().getShortTitle(), s.getSaleDate(),
                CurrencyUtils.formatPKR(s.getSalePrice()), CurrencyUtils.formatPKR(s.getTaxAmount()),
                CurrencyUtils.formatPKR(s.getTotalAmount()), s.getPaymentMethod()
            });
        }
    }

    private void refreshOrdersTable() {
        myOrdersModel.setRowCount(0);
        for (VehicleOrder o : orderService.getAllOrders()) {
            if (o.getCustomer().getCustomerId() == customer.getCustomerId()) {
                myOrdersModel.addRow(new Object[]{
                    o.getOrderNumber(),
                    o.getOrderDate(),
                    o.getVehicleDisplayTitle(),
                    o.getOrderType(),
                    o.getScheduledVisitDate() != null ? o.getScheduledVisitDate() : "Confirming...",
                    o.getScheduledVisitTime() != null ? o.getScheduledVisitTime() : "-",
                    o.getOrderStatus(),
                    o.getNotes()
                });
            }
        }
    }

    public void navigate(String key) {
        if ("LOGOUT".equals(key)) {
            authService.logout();
            dispose();
            new LoginFrame().setVisible(true);
            return;
        }

        switch (key) {
            case "SHOWROOM" -> showroomPanel.reloadShowroom();
            case "HISTORY" -> refreshHistoryTables();
            case "ORDERS" -> refreshOrdersTable();
            case "FEEDBACK" -> {
                reviewVehicleCombo.removeAllItems();
                for (Vehicle v : vehicleService.getAllVehicles()) reviewVehicleCombo.addItem(v);
            }
        }

        cardLayout.show(contentArea, key);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            if ("LOGOUT".equals(entry.getKey())) continue;
            boolean active = entry.getKey().equals(key);
            entry.getValue().setBackground(active ? AutoWorldTheme.CARD_BG : AutoWorldTheme.SIDEBAR_BG);
            entry.getValue().setForeground(active ? AutoWorldTheme.GOLD_PRIMARY : AutoWorldTheme.TEXT_SECONDARY);
        }
    }
}
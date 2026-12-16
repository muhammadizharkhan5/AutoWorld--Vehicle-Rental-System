package com.vehiclerental.ui.frames;

import com.vehiclerental.models.User;
import com.vehiclerental.services.AuthService;
import com.vehiclerental.ui.panels.*;
import com.vehiclerental.ui.theme.AutoWorldTheme;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainDashboardFrame extends JFrame {

    private final AuthService authService = new AuthService();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private DashboardHomePanel homePanel;
    private ShowroomPanel showroomPanel;
    private InventoryPanel inventoryPanel;
    private CustomerPanel customerPanel;
    private RentalPanel rentalPanel;
    private SalesPanel salesPanel;
    private OrdersPanel ordersPanel;
    private MaintenancePanel maintenancePanel;
    private FeedbackPanel feedbackPanel;
    private ReportsPanel reportsPanel;
    private StaffManagementPanel staffPanel;

    public MainDashboardFrame() {
        initUI();
    }

    private void initUI() {
        setTitle("AutoWorld — Luxury Vehicle Rental & Sales Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1360, 840);
        setMinimumSize(new Dimension(1150, 720));
        setLocationRelativeTo(null);
        getContentPane().setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(AutoWorldTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(245, getHeight()));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, AutoWorldTheme.BORDER_SUBTLE));

        JPanel brandPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        brandPanel.setBackground(AutoWorldTheme.SIDEBAR_BG);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));
        JLabel brandTitle = new JLabel("AUTOWORLD");
        brandTitle.setFont(AutoWorldTheme.FONT_BRAND);
        brandTitle.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        JLabel brandSub = new JLabel("LUXURY FLEET & SALES");
        brandSub.setFont(new Font("SansSerif", Font.BOLD, 10));
        brandSub.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        brandPanel.add(brandTitle);
        brandPanel.add(brandSub);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        JPanel menuList = new JPanel(new GridLayout(12, 1, 0, 3));
        menuList.setBackground(AutoWorldTheme.SIDEBAR_BG);
        menuList.setBorder(BorderFactory.createEmptyBorder(4, 12, 10, 12));

        String[][] navItems = {
            {"DASHBOARD", "1.  Dashboard"},
            {"SHOWROOM", "2.  Vehicle Showroom"},
            {"INVENTORY", "3.  Vehicle Inventory"},
            {"CUSTOMERS", "4.  Customers"},
            {"RENTALS", "5.  Rentals"},
            {"SALES", "6.  Sales"},
            {"ORDERS", "7.  Orders & Imports"},
            {"MAINTENANCE", "8.  Maintenance"},
            {"FEEDBACK", "9.  Feedback"},
            {"REPORTS", "10. Reports"},
            {"STAFF", "11. Staff & Access"},
            {"LOGOUT", "12. Logout"}
        };

        for (String[] item : navItems) {
            String key = item[0];
            String label = item[1];
            JButton btn = createNavButton(label, "LOGOUT".equals(key));
            if ("STAFF".equals(key) && !AuthService.isAdmin()) {
                btn.setEnabled(false);
                btn.setToolTipText("Admin role required");
            }
            btn.addActionListener(e -> handleNavigation(key));
            navButtons.put(key, btn);
            menuList.add(btn);
        }
        sidebar.add(menuList, BorderLayout.CENTER);

        User currentUser = AuthService.getCurrentUser();
        JPanel userFooter = new JPanel(new GridLayout(2, 1, 0, 2));
        userFooter.setBackground(AutoWorldTheme.CHARCOAL_SURFACE);
        userFooter.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel uName = new JLabel(currentUser != null ? currentUser.getFullName() : "Admin User");
        uName.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        uName.setForeground(AutoWorldTheme.TEXT_PRIMARY);
        JLabel uRole = new JLabel("Role: " + (currentUser != null ? currentUser.getRole() : "ADMIN") + "  •  PostgreSQL Live");
        uRole.setFont(AutoWorldTheme.FONT_SMALL);
        uRole.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        userFooter.add(uName);
        userFooter.add(uRole);
        sidebar.add(userFooter, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);

        contentArea.setBackground(AutoWorldTheme.NAVY_BG);
        homePanel = new DashboardHomePanel(this::handleNavigation);
        showroomPanel = new ShowroomPanel(() -> homePanel.refreshData());
        inventoryPanel = new InventoryPanel(() -> homePanel.refreshData());
        customerPanel = new CustomerPanel(() -> homePanel.refreshData());
        rentalPanel = new RentalPanel(() -> homePanel.refreshData());
        salesPanel = new SalesPanel(() -> homePanel.refreshData());
        ordersPanel = new OrdersPanel(() -> {
            inventoryPanel.reloadTable();
            showroomPanel.reloadShowroom();
            homePanel.refreshData();
        });
        maintenancePanel = new MaintenancePanel(() -> homePanel.refreshData());
        feedbackPanel = new FeedbackPanel();
        reportsPanel = new ReportsPanel();
        staffPanel = new StaffManagementPanel();

        contentArea.add(homePanel, "DASHBOARD");
        contentArea.add(showroomPanel, "SHOWROOM");
        contentArea.add(inventoryPanel, "INVENTORY");
        contentArea.add(customerPanel, "CUSTOMERS");
        contentArea.add(rentalPanel, "RENTALS");
        contentArea.add(salesPanel, "SALES");
        contentArea.add(ordersPanel, "ORDERS");
        contentArea.add(maintenancePanel, "MAINTENANCE");
        contentArea.add(feedbackPanel, "FEEDBACK");
        contentArea.add(reportsPanel, "REPORTS");
        contentArea.add(staffPanel, "STAFF");

        add(contentArea, BorderLayout.CENTER);
        handleNavigation("DASHBOARD");
    }

    private JButton createNavButton(String text, boolean isLogout) {
        JButton btn = new JButton(text);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        btn.setBackground(AutoWorldTheme.SIDEBAR_BG);
        btn.setForeground(isLogout ? AutoWorldTheme.STATUS_SOLD : AutoWorldTheme.TEXT_SECONDARY);
        return btn;
    }

    public void handleNavigation(String key) {
        if ("LOGOUT".equals(key)) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out of AutoWorld?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                authService.logout();
                dispose();
                new LoginFrame().setVisible(true);
            }
            return;
        }

        switch (key) {
            case "DASHBOARD" -> homePanel.refreshData();
            case "SHOWROOM" -> showroomPanel.reloadShowroom();
            case "INVENTORY" -> inventoryPanel.reloadTable();
            case "CUSTOMERS" -> customerPanel.reloadCustomers();
            case "RENTALS" -> rentalPanel.refreshAll();
            case "SALES" -> salesPanel.refreshAll();
            case "ORDERS" -> ordersPanel.refreshAll();
            case "MAINTENANCE" -> maintenancePanel.refreshAll();
            case "FEEDBACK" -> feedbackPanel.refreshAll();
            case "REPORTS" -> reportsPanel.refreshReports();
            case "STAFF" -> staffPanel.reloadUsers();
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
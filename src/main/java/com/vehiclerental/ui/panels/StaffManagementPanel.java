package com.vehiclerental.ui.panels;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.services.AuthService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.ui.theme.RoundedPanel;
import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StaffManagementPanel extends JPanel {

    private JTextField usernameField, fullNameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private DefaultTableModel tableModel;
    private JTable table;

    public StaffManagementPanel() {
        initUI();
        reloadUsers();
    }

    private void initUI() {
        setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Role-Based Access Control & Showroom Staff Accounts");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        GoldButton toggleActiveBtn = new GoldButton("Toggle Active / Deactivate Selected", false);
        toggleActiveBtn.addActionListener(e -> toggleSelectedUserStatus());

        top.add(title, BorderLayout.WEST);
        top.add(toggleActiveBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(350);
        split.setOpaque(false);
        split.setBorder(null);

        RoundedPanel formCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        formCard.setLayout(new GridLayout(0, 1, 6, 6));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel fTitle = new JLabel("Create New Staff / Admin Account");
        fTitle.setFont(AutoWorldTheme.FONT_SUBTITLE);
        fTitle.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        fullNameField = new JTextField(); AutoWorldTheme.styleTextField(fullNameField);
        usernameField = new JTextField(); AutoWorldTheme.styleTextField(usernameField);
        passwordField = new JPasswordField(); AutoWorldTheme.styleTextField(passwordField);
        roleCombo = new JComboBox<>(new String[]{"STAFF", "ADMIN"}); AutoWorldTheme.styleComboBox(roleCombo);

        GoldButton createBtn = new GoldButton("Create Authorized Account");
        createBtn.addActionListener(e -> createUserAccount());

        formCard.add(fTitle);
        formCard.add(lbl("Staff Full Name:")); formCard.add(fullNameField);
        formCard.add(lbl("Login Username:")); formCard.add(usernameField);
        formCard.add(lbl("Password (BCrypt Hashed):")); formCard.add(passwordField);
        formCard.add(lbl("System Role:")); formCard.add(roleCombo);
        formCard.add(createBtn);

        tableModel = new DefaultTableModel(new String[]{"User ID", "Username", "Full Name", "Role", "Account Status"}, 0) {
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

    public final void reloadUsers() {
        tableModel.setRowCount(0);
        String sql = "SELECT user_id, username, full_name, role, is_active FROM users ORDER BY user_id";
        try (Connection conn = DatabaseConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("full_name"),
                    rs.getString("role"),
                    rs.getBoolean("is_active") ? "ACTIVE" : "DEACTIVATED"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading users: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createUserAccount() {
        try {
            AuthService.requireAdmin();
            String fullName = fullNameField.getText().trim();
            String uname = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword()).trim();
            String role = (String) roleCombo.getSelectedItem();

            if (fullName.isEmpty() || uname.isEmpty() || pass.length() < 5) {
                JOptionPane.showMessageDialog(this, "Enter full name, username, and a password of at least 5 characters.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String hash = BCrypt.hashpw(pass, BCrypt.gensalt(10));
            String sql = "INSERT INTO users (username, password_hash, full_name, role, is_active) VALUES (?, ?, ?, ?, TRUE)";
            try (Connection conn = DatabaseConnectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, uname);
                ps.setString(2, hash);
                ps.setString(3, fullName);
                ps.setString(4, role);
                ps.executeUpdate();
            }

            fullNameField.setText("");
            usernameField.setText("");
            passwordField.setText("");
            reloadUsers();
            JOptionPane.showMessageDialog(this, "Account '" + uname + "' [" + role + "] created successfully!", "Created", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleSelectedUserStatus() {
        try {
            AuthService.requireAdmin();
            int row = table.getSelectedRow();
            if (row < 0) return;
            int uid = (int) tableModel.getValueAt(row, 0);
            String uname = (String) tableModel.getValueAt(row, 1);
            boolean currentlyActive = "ACTIVE".equals(tableModel.getValueAt(row, 4));

            if (AuthService.getCurrentUser() != null && AuthService.getCurrentUser().getUserId() == uid) {
                JOptionPane.showMessageDialog(this, "You cannot deactivate your own active Admin account.", "Protected Account", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String sql = "UPDATE users SET is_active = ? WHERE user_id = ?";
            try (Connection conn = DatabaseConnectionManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setBoolean(1, !currentlyActive);
                ps.setInt(2, uid);
                ps.executeUpdate();
            }
            reloadUsers();
            JOptionPane.showMessageDialog(this, "Updated status for user '" + uname + "'.", "Updated", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
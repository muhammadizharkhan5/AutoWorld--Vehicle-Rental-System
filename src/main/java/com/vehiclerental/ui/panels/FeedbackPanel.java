package com.vehiclerental.ui.panels;

import com.vehiclerental.models.Customer;
import com.vehiclerental.models.Feedback;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.services.CustomerService;
import com.vehiclerental.services.FeedbackService;
import com.vehiclerental.services.VehicleService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.ui.theme.RoundedPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FeedbackPanel extends JPanel {

    private final FeedbackService feedbackService = new FeedbackService();
    private final CustomerService customerService = new CustomerService();
    private final VehicleService vehicleService = new VehicleService();

    private JComboBox<Customer> customerCombo;
    private JComboBox<Vehicle> vehicleCombo;
    private JComboBox<Integer> ratingCombo;
    private JTextArea commentArea;
    private JLabel avgRatingLbl;
    private DefaultTableModel tableModel;

    public FeedbackPanel() {
        initUI();
        refreshAll();
    }

    private void initUI() {
        setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("Customer Reviews & Vehicle Experience Ratings");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        add(title, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(360);
        split.setOpaque(false);
        split.setBorder(null);

        RoundedPanel formCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        formCard.setLayout(new BorderLayout(8, 10));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel fields = new JPanel(new GridLayout(0, 1, 6, 6));
        fields.setOpaque(false);

        JLabel fTitle = new JLabel("Submit Customer Feedback");
        fTitle.setFont(AutoWorldTheme.FONT_SUBTITLE);
        fTitle.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        customerCombo = new JComboBox<>(); AutoWorldTheme.styleComboBox(customerCombo);
        vehicleCombo = new JComboBox<>(); AutoWorldTheme.styleComboBox(vehicleCombo);
        ratingCombo = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1}); AutoWorldTheme.styleComboBox(ratingCombo);

        avgRatingLbl = new JLabel("Vehicle Average Rating: -");
        avgRatingLbl.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        avgRatingLbl.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        vehicleCombo.addActionListener(e -> updateAvgRating());

        fields.add(fTitle);
        fields.add(lbl("Customer:")); fields.add(customerCombo);
        fields.add(lbl("Vehicle:")); fields.add(vehicleCombo);
        fields.add(avgRatingLbl);
        fields.add(lbl("Rating (1 to 5 Stars):")); fields.add(ratingCombo);
        fields.add(lbl("Comments:"));

        commentArea = new JTextArea("Outstanding showroom condition, smooth engine performance, and punctual service.", 4, 24);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setBackground(AutoWorldTheme.SIDEBAR_BG);
        commentArea.setForeground(AutoWorldTheme.TEXT_PRIMARY);
        commentArea.setFont(AutoWorldTheme.FONT_BODY);
        commentArea.setBorder(BorderFactory.createLineBorder(AutoWorldTheme.BORDER_SUBTLE));

        GoldButton submitBtn = new GoldButton("Submit Review");
        submitBtn.addActionListener(e -> submitFeedback());

        formCard.add(fields, BorderLayout.NORTH);
        formCard.add(new JScrollPane(commentArea), BorderLayout.CENTER);
        formCard.add(submitBtn, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Date", "Customer", "Vehicle", "Rating", "Customer Comments"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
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
        for (Vehicle v : vehicleService.getAllVehicles()) vehicleCombo.addItem(v);

        updateAvgRating();
        List<Feedback> list = feedbackService.getAllFeedback();
        tableModel.setRowCount(0);
        for (Feedback f : list) {
            tableModel.addRow(new Object[]{
                f.getFeedbackId(), f.getFeedbackDate(), f.getCustomer().getFullName(),
                f.getVehicle().getShortTitle(), f.getRating() + " / 5 ★", f.getComments()
            });
        }
    }

    private void updateAvgRating() {
        Vehicle v = (Vehicle) vehicleCombo.getSelectedItem();
        if (v == null) return;
        double avg = feedbackService.getAverageRatingForVehicle(v.getVehicleId());
        avgRatingLbl.setText(avg > 0 ? String.format("Vehicle Average Rating: %.1f / 5.0 ★", avg) : "Vehicle Average Rating: No reviews yet");
    }

    private void submitFeedback() {
        try {
            Customer c = (Customer) customerCombo.getSelectedItem();
            Vehicle v = (Vehicle) vehicleCombo.getSelectedItem();
            if (c == null || v == null) return;
            feedbackService.submitFeedback(c.getCustomerId(), v.getVehicleId(), (Integer) ratingCombo.getSelectedItem(), commentArea.getText());
            refreshAll();
            JOptionPane.showMessageDialog(this, "Thank you! Customer feedback recorded.", "Submitted", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Feedback Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
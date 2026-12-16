package com.vehiclerental.ui.dialogs;

import com.vehiclerental.models.Customer;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.models.VehicleOrder;
import com.vehiclerental.services.AuthService;
import com.vehiclerental.services.CustomerService;
import com.vehiclerental.services.OrderService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ImportOrderDialog extends JDialog {

    private final Vehicle targetVehicle; // null if custom import request
    private final OrderService orderService = new OrderService();
    private final CustomerService customerService = new CustomerService();
    private final Runnable onOrderPlaced;

    private Customer lockedCustomer;
    private JComboBox<Customer> customerCombo;
    private JTextField vehicleSpecField;
    private JComboBox<String> purposeCombo;
    private JTextField visitDateField;
    private JComboBox<String> visitTimeCombo;
    private JTextField notesField;

    public ImportOrderDialog(Window owner, Vehicle targetVehicle, Runnable onOrderPlaced) {
        super(owner, "Import / Pre-Order Vehicle & Schedule Visit", ModalityType.APPLICATION_MODAL);
        this.targetVehicle = targetVehicle;
        this.onOrderPlaced = onOrderPlaced;
        this.lockedCustomer = AuthService.getCurrentCustomer();
        initUI();
    }

    private void initUI() {
        setSize(540, 520);
        setLocationRelativeTo(getOwner());
        getContentPane().setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(12, 12));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel headerBox = new JPanel(new GridLayout(2, 1, 0, 3));
        headerBox.setOpaque(false);
        JLabel title = new JLabel(targetVehicle != null
            ? "Import / Pre-Order Unavailable Vehicle"
            : "Request Custom Vehicle Import");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JLabel sub = new JLabel(targetVehicle != null
            ? "Currently " + targetVehicle.getAvailabilityStatus() + " — Book import & get your showroom visit date/time"
            : "Specify the car you want us to import and schedule your showroom pickup visit");
        sub.setFont(AutoWorldTheme.FONT_SMALL);
        sub.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        headerBox.add(title);
        headerBox.add(sub);
        add(headerBox, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.setOpaque(false);

        if (lockedCustomer != null) {
            form.add(lbl("Ordering Customer (Your Registered Account):"));
            JLabel selfLbl = new JLabel("  " + lockedCustomer.getFullName() + "  (" + lockedCustomer.getPhoneNumber() + ")");
            selfLbl.setFont(AutoWorldTheme.FONT_BODY_BOLD);
            selfLbl.setForeground(AutoWorldTheme.GOLD_PRIMARY);
            form.add(selfLbl);
        } else {
            form.add(lbl("Select Customer (or Register New):"));
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            customerCombo = new JComboBox<>();
            AutoWorldTheme.styleComboBox(customerCombo);
            reloadCustomerDropdown(null);

            GoldButton newBtn = new GoldButton("+ Register New", false);
            newBtn.addActionListener(e -> {
                CustomerQuickRegisterDialog reg = new CustomerQuickRegisterDialog(this);
                reg.setVisible(true);
                reg.getCreatedCustomer().ifPresent(this::reloadCustomerDropdown);
            });
            row.add(customerCombo, BorderLayout.CENTER);
            row.add(newBtn, BorderLayout.EAST);
            form.add(row);
        }

        String defaultSpec = targetVehicle != null
            ? targetVehicle.getDisplayName() + " (" + targetVehicle.getVariant() + " — Fresh Import)"
            : "2026 Toyota Land Cruiser Prado TX-L (Japan Grade-5 Import)";

        vehicleSpecField = new JTextField(defaultSpec);
        AutoWorldTheme.styleTextField(vehicleSpecField);
        if (targetVehicle != null) {
            vehicleSpecField.setEditable(false);
        }

        purposeCombo = new JComboBox<>(new String[]{"PURCHASE_IMPORT", "RENTAL_PREBOOKING_IMPORT"});
        AutoWorldTheme.styleComboBox(purposeCombo);

        // Default 7 days lead time for import & showroom readiness
        visitDateField = new JTextField(LocalDate.now().plusDays(7).toString());
        AutoWorldTheme.styleTextField(visitDateField);

        visitTimeCombo = new JComboBox<>(new String[]{
            "11:00 AM", "01:00 PM", "03:00 PM", "04:30 PM", "06:00 PM", "07:30 PM"
        });
        visitTimeCombo.setSelectedItem("04:30 PM");
        AutoWorldTheme.styleComboBox(visitTimeCombo);

        notesField = new JTextField("Exterior Pearl White / Black Interior — Notify on arrival");
        AutoWorldTheme.styleTextField(notesField);

        form.add(lbl("Vehicle Model & Import Specification:"));
        form.add(vehicleSpecField);
        form.add(lbl("Order Purpose:"));
        form.add(purposeCombo);
        form.add(lbl("Scheduled Showroom Visit Date (YYYY-MM-DD — Ready Date):"));
        form.add(visitDateField);
        form.add(lbl("Scheduled Showroom Visit Time:"));
        form.add(visitTimeCombo);
        form.add(lbl("Color / Trim Preference & Notes:"));
        form.add(notesField);

        add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        GoldButton cancelBtn = new GoldButton("Cancel", false);
        GoldButton confirmBtn = new GoldButton("Confirm Import Order & Book Visit");

        cancelBtn.addActionListener(e -> dispose());
        confirmBtn.addActionListener(e -> submitImportOrder());

        footer.add(cancelBtn);
        footer.add(confirmBtn);
        add(footer, BorderLayout.SOUTH);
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

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AutoWorldTheme.FONT_SMALL);
        l.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        return l;
    }

    private void submitImportOrder() {
        try {
            Customer customer = lockedCustomer != null ? lockedCustomer : (Customer) customerCombo.getSelectedItem();
            if (customer == null) {
                JOptionPane.showMessageDialog(this, "Please select or register a customer first.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDate visitDate = LocalDate.parse(visitDateField.getText().trim());
            String visitTime = (String) visitTimeCombo.getSelectedItem();
            Integer vid = targetVehicle != null ? targetVehicle.getVehicleId() : null;

            VehicleOrder order = orderService.createImportOrder(
                customer.getCustomerId(),
                vid,
                vehicleSpecField.getText(),
                (String) purposeCombo.getSelectedItem(),
                visitDate,
                visitTime,
                notesField.getText()
            );

            String appointmentSlip = """
                ======================================================
                   AUTOWORLD IMPORT ORDER & SHOWROOM VISIT SLIP
                ======================================================
                Order Number    : %s
                Customer Name   : %s
                Phone           : %s
                Vehicle Ordered : %s
                Order Type      : %s
                ------------------------------------------------------
                VISIT DATE      : %s
                VISIT TIME      : %s
                STATUS          : %s
                ------------------------------------------------------
                Your requested vehicle will be imported, inspected,
                and ready at AutoWorld Showroom on the date & time
                above. Please visit us with this Order Number!
                ======================================================
                """.formatted(
                order.getOrderNumber(),
                customer.getFullName(),
                customer.getPhoneNumber(),
                order.getVehicleDisplayTitle(),
                order.getOrderType(),
                order.getScheduledVisitDate(),
                order.getScheduledVisitTime(),
                order.getOrderStatus()
            );

            JOptionPane.showMessageDialog(this, appointmentSlip, "Import Order Confirmed — Visit Scheduled", JOptionPane.INFORMATION_MESSAGE);
            if (onOrderPlaced != null) onOrderPlaced.run();
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Import Order Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
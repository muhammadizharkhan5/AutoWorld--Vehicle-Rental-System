package com.vehiclerental.ui.panels;

import com.vehiclerental.models.Customer;
import com.vehiclerental.models.Sale;
import com.vehiclerental.models.Vehicle;
import com.vehiclerental.services.AuthService;
import com.vehiclerental.services.CustomerService;
import com.vehiclerental.services.SalesService;
import com.vehiclerental.services.VehicleService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.ui.theme.RoundedPanel;
import com.vehiclerental.utils.CurrencyUtils;
import com.vehiclerental.utils.DocumentExportUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SalesPanel extends JPanel {

    private final SalesService salesService = new SalesService();
    private final VehicleService vehicleService = new VehicleService();
    private final CustomerService customerService = new CustomerService();
    private final Runnable onDataChanged;

    private JComboBox<Customer> customerCombo;
    private JComboBox<Vehicle> vehicleCombo;
    private JComboBox<String> paymentCombo;
    private JTextField dateField, notesField, searchField;
    private JLabel priceSummaryLbl;
    private DefaultTableModel tableModel;
    private JTable table;
    private List<Sale> salesList = new ArrayList<>();

    public SalesPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        initUI();
        refreshAll();
    }

    private void initUI() {
        setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Vehicle Sales & Official Receipt Ledger");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setOpaque(false);
        searchField = new JTextField(16); AutoWorldTheme.styleTextField(searchField);
        GoldButton searchBtn = new GoldButton("Search");
        GoldButton printReceiptBtn = new GoldButton("Print / PDF Receipt");
        GoldButton exportCsvBtn = new GoldButton("Export CSV", false);

        searchBtn.addActionListener(e -> reloadSalesTable());
        printReceiptBtn.addActionListener(e -> printSelectedReceipt());
        exportCsvBtn.addActionListener(e -> DocumentExportUtils.exportTableToCsv(table, "AutoWorld_Sales_Ledger", this));

        searchBar.add(searchField);
        searchBar.add(searchBtn);
        searchBar.add(printReceiptBtn);
        searchBar.add(exportCsvBtn);

        top.add(title, BorderLayout.WEST);
        top.add(searchBar, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(360);
        split.setOpaque(false);
        split.setBorder(null);

        RoundedPanel formCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        formCard.setLayout(new GridLayout(0, 1, 6, 6));
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel fTitle = new JLabel("Record Showroom Vehicle Sale");
        fTitle.setFont(AutoWorldTheme.FONT_SUBTITLE);
        fTitle.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        customerCombo = new JComboBox<>(); AutoWorldTheme.styleComboBox(customerCombo);
        vehicleCombo = new JComboBox<>(); AutoWorldTheme.styleComboBox(vehicleCombo);
        paymentCombo = new JComboBox<>(new String[]{"BANK_TRANSFER", "CASH", "CARD", "FINANCING"}); AutoWorldTheme.styleComboBox(paymentCombo);
        dateField = new JTextField(LocalDate.now().toString()); AutoWorldTheme.styleTextField(dateField);
        notesField = new JTextField("Showroom full ownership transfer"); AutoWorldTheme.styleTextField(notesField);

        priceSummaryLbl = new JLabel("Select a vehicle to view total");
        priceSummaryLbl.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        priceSummaryLbl.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        vehicleCombo.addActionListener(e -> updatePricePreview());

        GoldButton sellBtn = new GoldButton("Complete Sale & Issue Receipt");
        sellBtn.addActionListener(e -> recordSale());

        formCard.add(fTitle);
        formCard.add(lbl("Buyer (Customer):")); formCard.add(customerCombo);
        formCard.add(lbl("Available Vehicle:")); formCard.add(vehicleCombo);
        formCard.add(lbl("Sale Date (YYYY-MM-DD):")); formCard.add(dateField);
        formCard.add(lbl("Payment Method:")); formCard.add(paymentCombo);
        formCard.add(lbl("Notes:")); formCard.add(notesField);
        formCard.add(priceSummaryLbl);
        formCard.add(sellBtn);

        tableModel = new DefaultTableModel(new String[]{"Receipt #", "Date", "Buyer", "Vehicle", "Sale Price", "Tax", "Total Paid", "Method"}, 0) {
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

    public final void refreshAll() {
        customerCombo.removeAllItems();
        for (Customer c : customerService.getAllCustomers()) customerCombo.addItem(c);

        vehicleCombo.removeAllItems();
        for (Vehicle v : vehicleService.getAvailableVehicles()) vehicleCombo.addItem(v);

        updatePricePreview();
        reloadSalesTable();
    }

    private void updatePricePreview() {
        Vehicle v = (Vehicle) vehicleCombo.getSelectedItem();
        if (v == null) {
            priceSummaryLbl.setText("No available vehicles");
            return;
        }
        priceSummaryLbl.setText("Total (incl. tax): " + CurrencyUtils.formatPKR(v.calculateTotalPurchaseAmount()));
    }

    private void reloadSalesTable() {
        salesList = salesService.searchSales(searchField.getText());
        tableModel.setRowCount(0);
        for (Sale s : salesList) {
            tableModel.addRow(new Object[]{
                s.getReceiptNumber(), s.getSaleDate(), s.getCustomer().getFullName(),
                s.getVehicle().getShortTitle(), CurrencyUtils.formatPKR(s.getSalePrice()),
                CurrencyUtils.formatPKR(s.getTaxAmount()), CurrencyUtils.formatPKR(s.getTotalAmount()),
                s.getPaymentMethod()
            });
        }
    }

    private void recordSale() {
        try {
            Customer c = (Customer) customerCombo.getSelectedItem();
            Vehicle v = (Vehicle) vehicleCombo.getSelectedItem();
            if (c == null || v == null) {
                JOptionPane.showMessageDialog(this, "Select buyer and available vehicle.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int staffId = AuthService.getCurrentUser() != null ? AuthService.getCurrentUser().getUserId() : 1;
            Sale sale = salesService.recordSale(
                v.getVehicleId(), c.getCustomerId(), staffId,
                LocalDate.parse(dateField.getText().trim()),
                (String) paymentCombo.getSelectedItem(),
                notesField.getText()
            );
            refreshAll();
            if (onDataChanged != null) onDataChanged.run();
            DocumentExportUtils.exportReceiptToPrintableHtml(sale, this);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Sale Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printSelectedReceipt() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= salesList.size()) {
            JOptionPane.showMessageDialog(this, "Select a sale record first to print its official receipt.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DocumentExportUtils.exportReceiptToPrintableHtml(salesList.get(row), this);
    }
}
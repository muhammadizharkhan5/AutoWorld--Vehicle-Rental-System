package com.vehiclerental.ui.dialogs;

import com.vehiclerental.models.Vehicle;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.ui.theme.RoundedPanel;
import com.vehiclerental.utils.CurrencyUtils;
import com.vehiclerental.utils.VehicleImageManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class VehicleCompareDialog extends JDialog {

    private final List<Vehicle> vehicles;

    public VehicleCompareDialog(Window owner, List<Vehicle> vehicles) {
        super(owner, "AutoWorld Head-to-Head Vehicle Comparison", ModalityType.APPLICATION_MODAL);
        this.vehicles = vehicles;
        initUI();
    }

    private void initUI() {
        setSize(980, 640);
        setLocationRelativeTo(getOwner());
        getContentPane().setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(14, 14));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("Side-by-Side Vehicle Specification & Value Comparison");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        add(title, BorderLayout.NORTH);

        int maxHp = vehicles.stream().mapToInt(Vehicle::getHorsepower).max().orElse(0);
        double minRent = vehicles.stream().mapToDouble(Vehicle::getDailyRentalRate).min().orElse(0);
        double minSale = vehicles.stream().mapToDouble(Vehicle::getSalePrice).min().orElse(0);

        int cols = vehicles.size() + 1;
        JPanel grid = new JPanel(new GridLayout(0, cols, 12, 8));
        grid.setBackground(AutoWorldTheme.NAVY_BG);

        // Header Row with Photos
        grid.add(makeCell("SPECIFICATION", true, false));
        for (Vehicle v : vehicles) {
            RoundedPanel headCard = new RoundedPanel(14, AutoWorldTheme.CARD_BG);
            headCard.setLayout(new BorderLayout(4, 6));
            headCard.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            JLabel img = new JLabel(VehicleImageManager.getVehicleImage(v, 220, 115));
            img.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel name = new JLabel(v.getShortTitle(), SwingConstants.CENTER);
            name.setFont(AutoWorldTheme.FONT_BODY_BOLD);
            name.setForeground(AutoWorldTheme.GOLD_PRIMARY);
            headCard.add(img, BorderLayout.CENTER);
            headCard.add(name, BorderLayout.SOUTH);
            grid.add(headCard);
        }

        addRow(grid, "Registration #", vehicles.stream().map(Vehicle::getRegistrationNumber).toList(), -1);
        addRow(grid, "Category", vehicles.stream().map(Vehicle::getCategory).toList(), -1);
        addRow(grid, "Variant", vehicles.stream().map(Vehicle::getVariant).toList(), -1);
        addRow(grid, "Engine", vehicles.stream().map(Vehicle::getEngine).toList(), -1);
        addRow(grid, "Transmission", vehicles.stream().map(Vehicle::getTransmission).toList(), -1);
        addRow(grid, "Fuel Type", vehicles.stream().map(Vehicle::getFuelType).toList(), -1);

        int bestHpIdx = -1;
        for (int i = 0; i < vehicles.size(); i++) if (vehicles.get(i).getHorsepower() == maxHp) bestHpIdx = i;
        addRow(grid, "Horsepower (Power)",
            vehicles.stream().map(v -> v.getHorsepower() + " HP" + (v.getHorsepower() == maxHp ? "  [BEST POWER]" : "")).toList(),
            bestHpIdx);

        addRow(grid, "Seating Capacity", vehicles.stream().map(v -> v.getSeatingCapacity() + " Persons").toList(), -1);
        addRow(grid, "Mileage", vehicles.stream().map(v -> String.format("%,d km", v.getMileageKm())).toList(), -1);

        int bestRentIdx = -1;
        for (int i = 0; i < vehicles.size(); i++) if (Double.compare(vehicles.get(i).getDailyRentalRate(), minRent) == 0) bestRentIdx = i;
        addRow(grid, "Daily Rental Rate",
            vehicles.stream().map(v -> CurrencyUtils.formatDailyRate(v.getDailyRentalRate()) + (Double.compare(v.getDailyRentalRate(), minRent) == 0 ? "  [BEST RATE]" : "")).toList(),
            bestRentIdx);

        int bestSaleIdx = -1;
        for (int i = 0; i < vehicles.size(); i++) if (Double.compare(vehicles.get(i).getSalePrice(), minSale) == 0) bestSaleIdx = i;
        addRow(grid, "Showroom Sale Price",
            vehicles.stream().map(v -> CurrencyUtils.formatPKR(v.getSalePrice()) + (Double.compare(v.getSalePrice(), minSale) == 0 ? "  [BEST VALUE]" : "")).toList(),
            bestSaleIdx);

        addRow(grid, "Availability Status", vehicles.stream().map(Vehicle::getAvailabilityStatus).toList(), -1);

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(AutoWorldTheme.NAVY_BG);
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        GoldButton closeBtn = new GoldButton("Close Comparison");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private void addRow(JPanel grid, String label, List<String> values, int highlightIndex) {
        grid.add(makeCell(label, true, false));
        for (int i = 0; i < values.size(); i++) {
            grid.add(makeCell(values.get(i), false, i == highlightIndex));
        }
    }

    private JComponent makeCell(String text, boolean isHeader, boolean highlight) {
        RoundedPanel cell = new RoundedPanel(10, isHeader ? AutoWorldTheme.SIDEBAR_BG : AutoWorldTheme.CARD_BG);
        if (highlight) {
            cell.setBorderColor(AutoWorldTheme.GOLD_PRIMARY);
        }
        cell.setLayout(new BorderLayout());
        cell.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JLabel lbl = new JLabel(text);
        lbl.setFont(isHeader || highlight ? AutoWorldTheme.FONT_BODY_BOLD : AutoWorldTheme.FONT_BODY);
        lbl.setForeground(highlight ? AutoWorldTheme.GOLD_PRIMARY : (isHeader ? AutoWorldTheme.TEXT_SECONDARY : AutoWorldTheme.TEXT_PRIMARY));
        cell.add(lbl, BorderLayout.CENTER);
        return cell;
    }
}
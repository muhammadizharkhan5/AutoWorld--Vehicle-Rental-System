package com.vehiclerental.ui.dialogs;

import com.vehiclerental.models.Vehicle;
import com.vehiclerental.models.VehicleFactory;
import com.vehiclerental.services.VehicleService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.UUID;
import java.util.function.Consumer;

public class VehicleFormDialog extends JDialog {

    private final VehicleService vehicleService;
    private final Vehicle existingVehicle;
    private final Runnable onSaved;
    private final Consumer<Vehicle> onVehicleSavedConsumer;
    private final String prefillVehicleTitle;
    private final String prefillDescription;

    private JTextField regField, brandField, modelField, yearField, variantField;
    private JComboBox<String> categoryCombo, conditionCombo, statusCombo, transCombo, fuelCombo;
    private JTextField showroomCatField, engineField, mileageField, seatsField, hpField;
    private JTextField dailyRateField, salePriceField;
    private JTextArea descArea;
    private File pendingPhotoFile;
    private JLabel photoStatusLabel;

    public VehicleFormDialog(Window owner, VehicleService vehicleService, Vehicle existingVehicle, Runnable onSaved) {
        this(owner, vehicleService, existingVehicle, null, null, v -> {
            if (onSaved != null) onSaved.run();
        });
    }

    public VehicleFormDialog(Window owner, VehicleService vehicleService, Vehicle existingVehicle,
                             String prefillVehicleTitle, String prefillDescription,
                             Consumer<Vehicle> onVehicleSavedConsumer) {
        super(owner, existingVehicle == null ? "Add New Vehicle to Fleet" : "Update Vehicle — " + existingVehicle.getShortTitle(), ModalityType.APPLICATION_MODAL);
        this.vehicleService = vehicleService;
        this.existingVehicle = existingVehicle;
        this.onSaved = null;
        this.prefillVehicleTitle = prefillVehicleTitle;
        this.prefillDescription = prefillDescription;
        this.onVehicleSavedConsumer = onVehicleSavedConsumer;
        initUI();
    }

    private void initUI() {
        setSize(760, 650);
        setLocationRelativeTo(getOwner());
        getContentPane().setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(12, 12));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel(prefillVehicleTitle != null
            ? "Register Arrived Import Vehicle into Showroom Fleet"
            : (existingVehicle == null ? "Register New Showroom Vehicle" : "Edit Vehicle Specifications"));
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        add(title, BorderLayout.NORTH);

        String defaultReg = existingVehicle != null ? existingVehicle.getRegistrationNumber()
            : (prefillVehicleTitle != null ? "IMP-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase() : "");
        String defaultBrand = existingVehicle != null ? existingVehicle.getBrand() : "";
        String defaultModel = existingVehicle != null ? existingVehicle.getModel() : "";

        if (prefillVehicleTitle != null && !prefillVehicleTitle.isBlank()) {
            String cleaned = prefillVehicleTitle.replaceFirst("^20\\d{2}\\s+", "").trim();
            int spaceIdx = cleaned.indexOf(' ');
            if (spaceIdx > 0) {
                defaultBrand = cleaned.substring(0, spaceIdx).trim();
                defaultModel = cleaned.substring(spaceIdx + 1).trim();
            } else {
                defaultBrand = cleaned;
                defaultModel = "Import Edition";
            }
        }

        JPanel formGrid = new JPanel(new GridLayout(0, 4, 10, 10));
        formGrid.setOpaque(false);

        regField = createField(defaultReg);
        brandField = createField(defaultBrand);
        modelField = createField(defaultModel);
        yearField = createField(existingVehicle != null ? String.valueOf(existingVehicle.getManufacturingYear()) : "2026");
        variantField = createField(existingVehicle != null ? existingVehicle.getVariant() : (prefillVehicleTitle != null ? "Fresh Import Grade-A" : ""));

        categoryCombo = new JComboBox<>(new String[]{"Luxury", "Family SUV", "Economy", "Truck", "Bus", "Bike"});
        AutoWorldTheme.styleComboBox(categoryCombo);
        if (existingVehicle != null) categoryCombo.setSelectedItem(existingVehicle.getCategory());

        showroomCatField = createField(existingVehicle != null ? existingVehicle.getShowroomCategory() : "Imported Luxury");
        engineField = createField(existingVehicle != null ? existingVehicle.getEngine() : "3.5L Twin-Turbo V6");

        transCombo = new JComboBox<>(new String[]{"Automatic 8-Speed", "Automatic CVT", "Automatic 6-Speed", "Manual 6-Speed", "Manual 5-Speed"});
        AutoWorldTheme.styleComboBox(transCombo);
        if (existingVehicle != null) transCombo.setSelectedItem(existingVehicle.getTransmission());

        fuelCombo = new JComboBox<>(new String[]{"Petrol", "Hybrid", "Diesel", "Electric"});
        AutoWorldTheme.styleComboBox(fuelCombo);
        if (existingVehicle != null) fuelCombo.setSelectedItem(existingVehicle.getFuelType());

        mileageField = createField(existingVehicle != null ? String.valueOf(existingVehicle.getMileageKm()) : "0");
        seatsField = createField(existingVehicle != null ? String.valueOf(existingVehicle.getSeatingCapacity()) : "5");
        hpField = createField(existingVehicle != null ? String.valueOf(existingVehicle.getHorsepower()) : "320");

        conditionCombo = new JComboBox<>(new String[]{"Brand New", "Showroom Mint", "Certified Pre-Owned", "Excellent"});
        AutoWorldTheme.styleComboBox(conditionCombo);
        if (existingVehicle != null) conditionCombo.setSelectedItem(existingVehicle.getVehicleCondition());

        dailyRateField = createField(existingVehicle != null ? String.valueOf((long) existingVehicle.getDailyRentalRate()) : "35000");
        salePriceField = createField(existingVehicle != null ? String.valueOf((long) existingVehicle.getSalePrice()) : "28500000");

        statusCombo = new JComboBox<>(new String[]{"AVAILABLE", "RENTED", "SOLD", "MAINTENANCE"});
        AutoWorldTheme.styleComboBox(statusCombo);
        if (existingVehicle != null) statusCombo.setSelectedItem(existingVehicle.getAvailabilityStatus());

        formGrid.add(lbl("Registration #:")); formGrid.add(regField);
        formGrid.add(lbl("Brand:")); formGrid.add(brandField);
        formGrid.add(lbl("Model:")); formGrid.add(modelField);
        formGrid.add(lbl("Year:")); formGrid.add(yearField);
        formGrid.add(lbl("Variant:")); formGrid.add(variantField);
        formGrid.add(lbl("Category:")); formGrid.add(categoryCombo);
        formGrid.add(lbl("Showroom Class:")); formGrid.add(showroomCatField);
        formGrid.add(lbl("Engine:")); formGrid.add(engineField);
        formGrid.add(lbl("Transmission:")); formGrid.add(transCombo);
        formGrid.add(lbl("Fuel Type:")); formGrid.add(fuelCombo);
        formGrid.add(lbl("Mileage (km):")); formGrid.add(mileageField);
        formGrid.add(lbl("Seats:")); formGrid.add(seatsField);
        formGrid.add(lbl("Horsepower (HP):")); formGrid.add(hpField);
        formGrid.add(lbl("Condition:")); formGrid.add(conditionCombo);
        formGrid.add(lbl("Daily Rate (PKR):")); formGrid.add(dailyRateField);
        formGrid.add(lbl("Sale Price (PKR):")); formGrid.add(salePriceField);
        formGrid.add(lbl("Availability:")); formGrid.add(statusCombo);

        GoldButton pickPhotoBtn = new GoldButton("Select Local Photo...", false);
        photoStatusLabel = new JLabel(existingVehicle != null && existingVehicle.getImagePath() != null
            ? "Photo assigned" : "No file selected");
        photoStatusLabel.setFont(AutoWorldTheme.FONT_SMALL);
        photoStatusLabel.setForeground(AutoWorldTheme.GOLD_PRIMARY);
        pickPhotoBtn.addActionListener(e -> choosePhoto());
        formGrid.add(pickPhotoBtn);
        formGrid.add(photoStatusLabel);

        JPanel centerBox = new JPanel(new BorderLayout(0, 10));
        centerBox.setOpaque(false);
        centerBox.add(formGrid, BorderLayout.CENTER);

        JPanel descBox = new JPanel(new BorderLayout(4, 4));
        descBox.setOpaque(false);
        descBox.add(lbl("Showroom Description:"), BorderLayout.NORTH);
        String defaultDesc = existingVehicle != null ? existingVehicle.getDescription()
            : (prefillDescription != null ? prefillDescription : "Showroom certified vehicle with full inspection report.");
        descArea = new JTextArea(defaultDesc, 3, 40);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBackground(AutoWorldTheme.SIDEBAR_BG);
        descArea.setForeground(AutoWorldTheme.TEXT_PRIMARY);
        descArea.setFont(AutoWorldTheme.FONT_BODY);
        descArea.setBorder(BorderFactory.createLineBorder(AutoWorldTheme.BORDER_SUBTLE));
        descBox.add(new JScrollPane(descArea), BorderLayout.CENTER);
        centerBox.add(descBox, BorderLayout.SOUTH);

        add(centerBox, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        GoldButton cancelBtn = new GoldButton("Cancel", false);
        GoldButton saveBtn = new GoldButton(existingVehicle == null ? "Save Vehicle to Fleet" : "Update Vehicle");
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> saveVehicle());
        footer.add(cancelBtn);
        footer.add(saveBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private JTextField createField(String val) {
        JTextField tf = new JTextField(val);
        AutoWorldTheme.styleTextField(tf);
        return tf;
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AutoWorldTheme.FONT_SMALL);
        l.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        return l;
    }

    private void choosePhoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Image Files (*.jpg, *.jpeg, *.png)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            pendingPhotoFile = fc.getSelectedFile();
            photoStatusLabel.setText(pendingPhotoFile.getName());
        }
    }

    private void saveVehicle() {
        try {
            Vehicle v = VehicleFactory.createFullVehicle(
                regField.getText(),
                brandField.getText(),
                modelField.getText(),
                Integer.parseInt(yearField.getText().trim()),
                variantField.getText(),
                (String) categoryCombo.getSelectedItem(),
                showroomCatField.getText(),
                engineField.getText(),
                (String) transCombo.getSelectedItem(),
                (String) fuelCombo.getSelectedItem(),
                Integer.parseInt(mileageField.getText().trim()),
                Integer.parseInt(seatsField.getText().trim()),
                Integer.parseInt(hpField.getText().trim()),
                (String) conditionCombo.getSelectedItem(),
                Double.parseDouble(dailyRateField.getText().trim()),
                Double.parseDouble(salePriceField.getText().trim()),
                descArea.getText(),
                existingVehicle != null ? existingVehicle.getImagePath() : null,
                existingVehicle != null ? existingVehicle.getImageAttribution() : null,
                (String) statusCombo.getSelectedItem()
            );

            if (existingVehicle == null) {
                v = vehicleService.addVehicle(v);
            } else {
                v.setVehicleId(existingVehicle.getVehicleId());
                vehicleService.updateVehicle(v);
            }

            if (pendingPhotoFile != null) {
                vehicleService.uploadVehiclePhoto(v, pendingPhotoFile);
            }

            JOptionPane.showMessageDialog(this, "Vehicle '" + v.getShortTitle() + "' saved to showroom fleet!", "Success", JOptionPane.INFORMATION_MESSAGE);
            if (onVehicleSavedConsumer != null) onVehicleSavedConsumer.accept(v);
            if (onSaved != null) onSaved.run();
            dispose();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values for Year, Mileage, Seats, HP, and Prices.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
package com.vehiclerental.ui.dialogs;

import com.vehiclerental.models.Vehicle;
import com.vehiclerental.services.FeedbackService;
import com.vehiclerental.services.VehicleService;
import com.vehiclerental.ui.theme.AutoWorldTheme;
import com.vehiclerental.ui.theme.GoldButton;
import com.vehiclerental.ui.theme.RoundedPanel;
import com.vehiclerental.ui.theme.StatusBadge;
import com.vehiclerental.utils.CurrencyUtils;
import com.vehiclerental.utils.VehicleImageManager;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

public class VehicleDetailsDialog extends JDialog {

    private final Vehicle vehicle;
    private final VehicleService vehicleService;
    private final Runnable onPhotoUpdated;
    private JLabel imageLabel;

    public VehicleDetailsDialog(Window owner, Vehicle vehicle, VehicleService vehicleService, Runnable onPhotoUpdated) {
        super(owner, "Vehicle Specifications — " + vehicle.getShortTitle(), ModalityType.APPLICATION_MODAL);
        this.vehicle = vehicle;
        this.vehicleService = vehicleService;
        this.onPhotoUpdated = onPhotoUpdated;
        initUI();
    }

    private void initUI() {
        setSize(820, 560);
        setLocationRelativeTo(getOwner());
        getContentPane().setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(16, 16));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // Top Header
        JPanel header = new JPanel(new BorderLayout(12, 4));
        header.setOpaque(false);
        JLabel title = new JLabel(vehicle.getDisplayName());
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JLabel sub = new JLabel("Reg #: " + vehicle.getRegistrationNumber() + "   |   Class: " + vehicle.getVehicleClassBadge());
        sub.setFont(AutoWorldTheme.FONT_BODY);
        sub.setForeground(AutoWorldTheme.TEXT_SECONDARY);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(sub);

        header.add(titleBox, BorderLayout.WEST);
        header.add(new StatusBadge(vehicle.getAvailabilityStatus()), BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Center Split: Photo on Left, Specs Grid on Right
        JPanel center = new JPanel(new GridLayout(1, 2, 18, 0));
        center.setOpaque(false);

        RoundedPanel leftCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        leftCard.setLayout(new BorderLayout(8, 10));
        leftCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        imageLabel = new JLabel(VehicleImageManager.getVehicleImage(vehicle, 355, 220));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        leftCard.add(imageLabel, BorderLayout.CENTER);

        JPanel photoButtons = new JPanel(new GridLayout(1, 2, 8, 0));
        photoButtons.setOpaque(false);
        GoldButton uploadBtn = new GoldButton("Upload Local Photo", false);
        GoldButton fetchBtn = new GoldButton("Auto-Fetch Photo", false);

        uploadBtn.addActionListener(e -> handleUploadPhoto());
        fetchBtn.addActionListener(e -> handleAutoFetch(fetchBtn));
        photoButtons.add(uploadBtn);
        photoButtons.add(fetchBtn);

        double avgRating = new FeedbackService().getAverageRatingForVehicle(vehicle.getVehicleId());
        String ratingText = avgRating > 0 ? String.format("Customer Rating: %.1f / 5.0 Stars", avgRating) : "No customer ratings yet";
        JLabel ratingLbl = new JLabel(ratingText, SwingConstants.CENTER);
        ratingLbl.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        ratingLbl.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JPanel southPhotoBox = new JPanel(new BorderLayout(0, 8));
        southPhotoBox.setOpaque(false);
        southPhotoBox.add(ratingLbl, BorderLayout.NORTH);
        southPhotoBox.add(photoButtons, BorderLayout.SOUTH);
        leftCard.add(southPhotoBox, BorderLayout.SOUTH);

        RoundedPanel rightCard = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        rightCard.setLayout(new BorderLayout(8, 8));
        rightCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel specsGrid = new JPanel(new GridLayout(0, 2, 10, 8));
        specsGrid.setOpaque(false);
        addSpecRow(specsGrid, "Category:", vehicle.getCategory());
        addSpecRow(specsGrid, "Showroom Type:", vehicle.getShowroomCategory());
        addSpecRow(specsGrid, "Engine:", vehicle.getEngine());
        addSpecRow(specsGrid, "Transmission:", vehicle.getTransmission());
        addSpecRow(specsGrid, "Fuel Type:", vehicle.getFuelType());
        addSpecRow(specsGrid, "Horsepower:", vehicle.getHorsepower() + " HP");
        addSpecRow(specsGrid, "Seating:", vehicle.getSeatingCapacity() + " Persons");
        addSpecRow(specsGrid, "Mileage:", String.format("%,d km", vehicle.getMileageKm()));
        addSpecRow(specsGrid, "Condition:", vehicle.getVehicleCondition());
        addSpecRow(specsGrid, "Daily Rental Rate:", CurrencyUtils.formatDailyRate(vehicle.getDailyRentalRate()));
        addSpecRow(specsGrid, "Late Fee / Day:", CurrencyUtils.formatPKR(vehicle.calculateLateFeePerDay()));
        addSpecRow(specsGrid, "Sale Price:", CurrencyUtils.formatPKR(vehicle.getSalePrice()));

        JTextArea descArea = new JTextArea(vehicle.getDescription());
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setEditable(false);
        descArea.setBackground(AutoWorldTheme.SIDEBAR_BG);
        descArea.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        descArea.setFont(AutoWorldTheme.FONT_SMALL);
        descArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        rightCard.add(specsGrid, BorderLayout.CENTER);
        rightCard.add(descArea, BorderLayout.SOUTH);

        center.add(leftCard);
        center.add(rightCard);
        add(center, BorderLayout.CENTER);

        // Footer Close
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        GoldButton closeBtn = new GoldButton("Close");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private void addSpecRow(JPanel panel, String label, String value) {
        JLabel k = new JLabel(label);
        k.setFont(AutoWorldTheme.FONT_SMALL);
        k.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        JLabel v = new JLabel(value);
        v.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        v.setForeground(AutoWorldTheme.TEXT_PRIMARY);
        panel.add(k);
        panel.add(v);
    }

    private void handleUploadPhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Photograph for " + vehicle.getShortTitle());
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files (*.jpg, *.jpeg, *.png)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                vehicleService.uploadVehiclePhoto(vehicle, file);
                imageLabel.setIcon(VehicleImageManager.getVehicleImage(vehicle, 355, 220));
                if (onPhotoUpdated != null) onPhotoUpdated.run();
                JOptionPane.showMessageDialog(this, "Vehicle photograph updated and saved!", "Photo Updated", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Upload Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleAutoFetch(JButton btn) {
        btn.setEnabled(false);
        btn.setText("Fetching...");
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return vehicleService.fetchRealPhotoFromWeb(vehicle);
            }

            @Override
            protected void done() {
                btn.setEnabled(true);
                btn.setText("Auto-Fetch Photo");
                try {
                    if (get()) {
                        imageLabel.setIcon(VehicleImageManager.getVehicleImage(vehicle, 355, 220));
                        if (onPhotoUpdated != null) onPhotoUpdated.run();
                        JOptionPane.showMessageDialog(VehicleDetailsDialog.this,
                            "Real photograph downloaded from Wikimedia Commons and cached locally!",
                            "Photo Downloaded", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(VehicleDetailsDialog.this,
                            "Could not fetch image automatically (check internet or use 'Upload Local Photo').",
                            "Auto-Fetch Info", JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception ignored) {
                }
            }
        }.execute();
    }
}
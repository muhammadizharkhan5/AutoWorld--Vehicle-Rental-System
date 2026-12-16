package com.vehiclerental.ui.panels;

import com.vehiclerental.models.Vehicle;
import com.vehiclerental.services.VehicleService;
import com.vehiclerental.ui.dialogs.*;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShowroomPanel extends JPanel {

    private final VehicleService vehicleService = new VehicleService();
    private final Runnable onTransactionCompleted;
    private final Map<Integer, Vehicle> selectedForCompare = new LinkedHashMap<>();

    private JTextField searchField;
    private JComboBox<String> categoryCombo;
    private JComboBox<String> statusCombo;
    private JLabel countLabel;
    private JPanel cardsGrid;
    private GoldButton autoFetchBatchBtn;
    private GoldButton compareBtn;

    public ShowroomPanel(Runnable onTransactionCompleted) {
        this.onTransactionCompleted = onTransactionCompleted;
        initUI();
        reloadShowroom();
    }

    private void initUI() {
        setBackground(AutoWorldTheme.NAVY_BG);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel topContainer = new JPanel(new BorderLayout(10, 10));
        topContainer.setOpaque(false);

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);
        JLabel title = new JLabel("AutoWorld Luxury & Fleet Showroom");
        title.setFont(AutoWorldTheme.FONT_TITLE);
        title.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        countLabel = new JLabel("Loading fleet...");
        countLabel.setFont(AutoWorldTheme.FONT_BODY);
        countLabel.setForeground(AutoWorldTheme.TEXT_SECONDARY);

        JPanel topRightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topRightBtns.setOpaque(false);

        compareBtn = new GoldButton("Compare Selected (0)", false);
        compareBtn.addActionListener(e -> openComparisonArena());

        GoldButton customImportBtn = new GoldButton("+ Custom Import Order");
        customImportBtn.addActionListener(e -> {
            Window win = SwingUtilities.getWindowAncestor(this);
            new ImportOrderDialog(win, null, onTransactionCompleted).setVisible(true);
        });

        autoFetchBatchBtn = new GoldButton("Auto-Fetch Real Photos (Batch 15)", false);
        autoFetchBatchBtn.addActionListener(e -> runBatchPhotoFetch());

        topRightBtns.add(compareBtn);
        topRightBtns.add(customImportBtn);
        topRightBtns.add(autoFetchBatchBtn);

        JPanel leftTitle = new JPanel(new GridLayout(2, 1, 0, 2));
        leftTitle.setOpaque(false);
        leftTitle.add(title);
        leftTitle.add(countLabel);

        titleBar.add(leftTitle, BorderLayout.WEST);
        titleBar.add(topRightBtns, BorderLayout.EAST);

        // Filter Bar
        RoundedPanel filterBar = new RoundedPanel(14, AutoWorldTheme.CARD_BG);
        filterBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

        searchField = new JTextField(22);
        AutoWorldTheme.styleTextField(searchField);

        categoryCombo = new JComboBox<>(new String[]{"ALL", "Luxury", "Family SUV", "Economy", "Truck", "Bus", "Bike"});
        AutoWorldTheme.styleComboBox(categoryCombo);

        statusCombo = new JComboBox<>(new String[]{"ALL", "AVAILABLE", "RENTED", "SOLD", "MAINTENANCE"});
        AutoWorldTheme.styleComboBox(statusCombo);

        GoldButton filterBtn = new GoldButton("Search & Filter");
        GoldButton resetBtn = new GoldButton("Reset", false);

        filterBtn.addActionListener(e -> reloadShowroom());
        searchField.addActionListener(e -> reloadShowroom());
        categoryCombo.addActionListener(e -> reloadShowroom());
        statusCombo.addActionListener(e -> reloadShowroom());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            categoryCombo.setSelectedIndex(0);
            statusCombo.setSelectedIndex(0);
            selectedForCompare.clear();
            updateCompareButton();
            reloadShowroom();
        });

        filterBar.add(makeFilterLabel("Search:"));
        filterBar.add(searchField);
        filterBar.add(makeFilterLabel("Category:"));
        filterBar.add(categoryCombo);
        filterBar.add(makeFilterLabel("Status:"));
        filterBar.add(statusCombo);
        filterBar.add(filterBtn);
        filterBar.add(resetBtn);

        topContainer.add(titleBar, BorderLayout.NORTH);
        topContainer.add(filterBar, BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        cardsGrid = new JPanel(new GridLayout(0, 3, 16, 16));
        cardsGrid.setBackground(AutoWorldTheme.NAVY_BG);
        cardsGrid.setBorder(BorderFactory.createEmptyBorder(4, 4, 16, 4));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AutoWorldTheme.NAVY_BG);
        wrapper.add(cardsGrid, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(AutoWorldTheme.NAVY_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(22);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JLabel makeFilterLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        l.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        return l;
    }

    private void updateCompareButton() {
        compareBtn.setText("Compare Selected (" + selectedForCompare.size() + ")");
    }

    private void openComparisonArena() {
        if (selectedForCompare.size() < 2) {
            JOptionPane.showMessageDialog(this,
                "Tick the 'Compare' checkbox on 2 or 3 vehicle cards first to compare them side-by-side!",
                "Select 2 to 3 Vehicles", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Window win = SwingUtilities.getWindowAncestor(this);
        new VehicleCompareDialog(win, List.copyOf(selectedForCompare.values())).setVisible(true);
    }

    public final void reloadShowroom() {
        String keyword = searchField.getText();
        String category = (String) categoryCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();

        List<Vehicle> vehicles = vehicleService.searchVehicles(keyword, category, status);
        countLabel.setText("Showing " + vehicles.size() + " vehicles — Tick 'Compare' on any 2–3 cards for head-to-head specs, or pre-order imports");

        cardsGrid.removeAll();
        for (Vehicle v : vehicles) {
            cardsGrid.add(createVehicleCard(v));
        }
        cardsGrid.revalidate();
        cardsGrid.repaint();
    }

    private JPanel createVehicleCard(Vehicle v) {
        RoundedPanel card = new RoundedPanel(16, AutoWorldTheme.CARD_BG);
        card.setLayout(new BorderLayout(8, 8));
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topImgBox = new JPanel(new BorderLayout(0, 6));
        topImgBox.setOpaque(false);

        JPanel badgeRow = new JPanel(new BorderLayout());
        badgeRow.setOpaque(false);
        JLabel catPill = new JLabel(v.getCategory().toUpperCase() + "  •  " + v.getRegistrationNumber());
        catPill.setFont(new Font("SansSerif", Font.BOLD, 10));
        catPill.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightTop.setOpaque(false);
        JCheckBox compareChk = new JCheckBox("Compare");
        compareChk.setOpaque(false);
        compareChk.setFont(new Font("SansSerif", Font.BOLD, 10));
        compareChk.setForeground(AutoWorldTheme.TEXT_SECONDARY);
        compareChk.setSelected(selectedForCompare.containsKey(v.getVehicleId()));
        compareChk.addActionListener(e -> {
            if (compareChk.isSelected()) {
                if (selectedForCompare.size() >= 3) {
                    compareChk.setSelected(false);
                    JOptionPane.showMessageDialog(this, "Maximum 3 vehicles can be compared at once.", "Limit Reached", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                selectedForCompare.put(v.getVehicleId(), v);
            } else {
                selectedForCompare.remove(v.getVehicleId());
            }
            updateCompareButton();
        });

        rightTop.add(compareChk);
        rightTop.add(new StatusBadge(v.getAvailabilityStatus()));

        badgeRow.add(catPill, BorderLayout.WEST);
        badgeRow.add(rightTop, BorderLayout.EAST);

        JLabel imgLabel = new JLabel(VehicleImageManager.getVehicleImage(v, 310, 165));
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);

        topImgBox.add(badgeRow, BorderLayout.NORTH);
        topImgBox.add(imgLabel, BorderLayout.CENTER);
        card.add(topImgBox, BorderLayout.NORTH);

        JPanel infoBox = new JPanel(new GridLayout(0, 1, 2, 3));
        infoBox.setOpaque(false);

        JLabel nameLbl = new JLabel(v.getManufacturingYear() + " " + v.getBrand() + " " + v.getModel());
        nameLbl.setFont(AutoWorldTheme.FONT_SUBTITLE);
        nameLbl.setForeground(AutoWorldTheme.TEXT_PRIMARY);

        JLabel variantLbl = new JLabel(v.getVariant() + "  |  " + v.getTransmission() + "  |  " + v.getFuelType());
        variantLbl.setFont(AutoWorldTheme.FONT_SMALL);
        variantLbl.setForeground(AutoWorldTheme.TEXT_SECONDARY);

        JLabel rentLbl = new JLabel("Rent: " + CurrencyUtils.formatDailyRate(v.getDailyRentalRate()));
        rentLbl.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        rentLbl.setForeground(AutoWorldTheme.STATUS_AVAILABLE);

        JLabel saleLbl = new JLabel("Buy : " + CurrencyUtils.formatPKR(v.getSalePrice()));
        saleLbl.setFont(AutoWorldTheme.FONT_BODY_BOLD);
        saleLbl.setForeground(AutoWorldTheme.GOLD_PRIMARY);

        infoBox.add(nameLbl);
        infoBox.add(variantLbl);
        infoBox.add(rentLbl);
        infoBox.add(saleLbl);
        card.add(infoBox, BorderLayout.CENTER);

        JPanel bottomActions = new JPanel(new BorderLayout(0, 6));
        bottomActions.setOpaque(false);

        boolean available = v.isAvailableForRent();
        if (available) {
            JPanel topRow = new JPanel(new GridLayout(1, 2, 6, 0));
            topRow.setOpaque(false);

            GoldButton rentBtn = new GoldButton("Rent Now", true);
            rentBtn.addActionListener(e -> {
                Window win = SwingUtilities.getWindowAncestor(this);
                new QuickRentDialog(win, v, () -> {
                    reloadShowroom();
                    if (onTransactionCompleted != null) onTransactionCompleted.run();
                }).setVisible(true);
            });

            GoldButton buyBtn = new GoldButton("Buy Now", false);
            buyBtn.addActionListener(e -> {
                Window win = SwingUtilities.getWindowAncestor(this);
                new QuickBuyDialog(win, v, () -> {
                    reloadShowroom();
                    if (onTransactionCompleted != null) onTransactionCompleted.run();
                }).setVisible(true);
            });

            topRow.add(rentBtn);
            topRow.add(buyBtn);
            bottomActions.add(topRow, BorderLayout.NORTH);
        } else {
            GoldButton importBtn = new GoldButton("Import / Pre-Order (" + v.getAvailabilityStatus() + ")", true);
            importBtn.addActionListener(e -> {
                Window win = SwingUtilities.getWindowAncestor(this);
                new ImportOrderDialog(win, v, () -> {
                    if (onTransactionCompleted != null) onTransactionCompleted.run();
                }).setVisible(true);
            });
            bottomActions.add(importBtn, BorderLayout.NORTH);
        }

        JPanel secondRow = new JPanel(new GridLayout(1, 2, 6, 0));
        secondRow.setOpaque(false);

        GoldButton detailsBtn = new GoldButton("View Details", false);
        detailsBtn.addActionListener(e -> {
            Window win = SwingUtilities.getWindowAncestor(this);
            new VehicleDetailsDialog(win, v, vehicleService, this::reloadShowroom).setVisible(true);
        });

        GoldButton photoBtn = new GoldButton("Assign Photo", false);
        photoBtn.addActionListener(e -> quickAssignPhoto(v));

        secondRow.add(detailsBtn);
        secondRow.add(photoBtn);
        bottomActions.add(secondRow, BorderLayout.SOUTH);

        card.add(bottomActions, BorderLayout.SOUTH);
        return card;
    }

    private void quickAssignPhoto(Vehicle v) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Photograph for " + v.getShortTitle());
        chooser.setFileFilter(new FileNameExtensionFilter("Images (*.jpg, *.jpeg, *.png)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                vehicleService.uploadVehiclePhoto(v, file);
                reloadShowroom();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Photo Upload Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void runBatchPhotoFetch() {
        autoFetchBatchBtn.setEnabled(false);
        autoFetchBatchBtn.setText("Downloading Real Car Photos...");

        new SwingWorker<Integer, String>() {
            @Override
            protected Integer doInBackground() {
                return vehicleService.batchAutoFetchMissingPhotos(15, (done, total) ->
                    publish("Fetching real photos: " + done + " / " + total + "...")
                );
            }

            @Override
            protected void process(List<String> chunks) {
                if (!chunks.isEmpty()) {
                    countLabel.setText(chunks.get(chunks.size() - 1));
                }
            }

            @Override
            protected void done() {
                autoFetchBatchBtn.setEnabled(true);
                autoFetchBatchBtn.setText("Auto-Fetch Real Photos (Batch 15)");
                try {
                    int downloaded = get();
                    reloadShowroom();
                    JOptionPane.showMessageDialog(ShowroomPanel.this,
                        "Downloaded & cached " + downloaded + " real vehicle photographs into vehicle-images/!",
                        "Real Photos Updated", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    reloadShowroom();
                }
            }
        }.execute();
    }
}
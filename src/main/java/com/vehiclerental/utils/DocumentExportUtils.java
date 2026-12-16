package com.vehiclerental.utils;

import com.vehiclerental.models.Sale;
import com.vehiclerental.models.VehicleOrder;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;
import java.awt.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class DocumentExportUtils {

    private DocumentExportUtils() {
    }

    private static Path getExportsDir() throws Exception {
        Path dir = Paths.get("exports");
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
        return dir;
    }

    private static String buildQrSvg(String seedText) {
        int hash = seedText != null ? seedText.hashCode() : 1234567;
        StringBuilder svg = new StringBuilder("<svg width='96' height='96' viewBox='0 0 9 9' xmlns='http://www.w3.org/2000/svg' style='background:#0B1120;padding:6px;border-radius:8px;border:1px solid #D4AF37;'>");
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                boolean corner = (r < 3 && c < 3) || (r < 3 && c > 5) || (r > 5 && c < 3);
                boolean bit = corner || (((hash >> ((r * 9 + c) % 31)) & 1) == 1);
                if (bit) {
                    svg.append("<rect x='").append(c).append("' y='").append(r)
                       .append("' width='0.88' height='0.88' fill='#D4AF37'/>");
                }
            }
        }
        svg.append("</svg>");
        return svg.toString();
    }

    public static void exportReceiptToPrintableHtml(Sale sale, Component parent) {
        try {
            Path dir = getExportsDir();
            String safeRef = sale.getReceiptNumber().replaceAll("[^a-zA-Z0-9_-]", "_");
            Path outFile = dir.resolve("Receipt_" + safeRef + ".html");

            String html = """
                <!DOCTYPE html>
                <html>
                <head>
                  <meta charset="UTF-8">
                  <title>AutoWorld Official Receipt - %s</title>
                  <style>
                    body { font-family: 'Segoe UI', Arial, sans-serif; background: #0B1120; color: #F8FAFC; padding: 30px; }
                    .sheet { max-width: 720px; margin: auto; background: #111827; border: 2px solid #D4AF37; border-radius: 14px; padding: 32px; }
                    .top { display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #334155; padding-bottom: 18px; }
                    .brand { font-size: 28px; font-weight: 800; color: #D4AF37; letter-spacing: 2px; }
                    .sub { color: #94A3B8; font-size: 12px; }
                    table { width: 100%%; border-collapse: collapse; margin-top: 20px; }
                    td { padding: 10px 8px; border-bottom: 1px solid #1E293B; font-size: 14px; }
                    td.lbl { color: #94A3B8; width: 38%%; }
                    td.val { font-weight: 600; color: #F8FAFC; }
                    .total-row td { font-size: 18px; color: #D4AF37; border-top: 2px solid #D4AF37; border-bottom: none; padding-top: 14px; }
                    .footer { margin-top: 24px; display: flex; justify-content: space-between; align-items: center; font-size: 12px; color: #94A3B8; }
                    .print-btn { background: #D4AF37; color: #0F172A; border: none; padding: 10px 20px; font-weight: bold; border-radius: 8px; cursor: pointer; }
                    @media print { .print-btn { display: none; } body { background: #fff; color: #000; } .sheet { background: #fff; color: #000; } td.val { color: #000; } }
                  </style>
                </head>
                <body>
                  <div class="sheet">
                    <div class="top">
                      <div>
                        <div class="brand">AUTOWORLD</div>
                        <div class="sub">OFFICIAL VEHICLE SALE RECEIPT &amp; OWNERSHIP CERTIFICATE</div>
                        <div class="sub" style="margin-top:6px;">Receipt No: <b style="color:#D4AF37;">%s</b> | Date: %s</div>
                      </div>
                      <div>%s</div>
                    </div>
                    <table>
                      <tr><td class="lbl">Buyer Full Name</td><td class="val">%s</td></tr>
                      <tr><td class="lbl">Contact / Phone</td><td class="val">%s</td></tr>
                      <tr><td class="lbl">Vehicle Purchased</td><td class="val">%s</td></tr>
                      <tr><td class="lbl">Registration Number</td><td class="val">%s</td></tr>
                      <tr><td class="lbl">Payment Method</td><td class="val">%s</td></tr>
                      <tr><td class="lbl">Vehicle Base Price</td><td class="val">%s</td></tr>
                      <tr><td class="lbl">Registration &amp; Govt Tax</td><td class="val">%s</td></tr>
                      <tr class="total-row"><td class="lbl" style="color:#D4AF37;">GRAND TOTAL PAID</td><td class="val" style="color:#D4AF37;">%s</td></tr>
                    </table>
                    <div class="footer">
                      <div>Verified Digitally by AutoWorld Showroom System<br>Generated: %s</div>
                      <button class="print-btn" onclick="window.print()">Print / Save as PDF</button>
                    </div>
                  </div>
                </body>
                </html>
                """.formatted(
                sale.getReceiptNumber(),
                sale.getReceiptNumber(),
                sale.getSaleDate(),
                buildQrSvg(sale.getReceiptNumber()),
                sale.getCustomer().getFullName(),
                sale.getCustomer().getPhoneNumber(),
                sale.getVehicle().getDisplayName(),
                sale.getVehicle().getRegistrationNumber(),
                sale.getPaymentMethod(),
                CurrencyUtils.formatPKR(sale.getSalePrice()),
                CurrencyUtils.formatPKR(sale.getTaxAmount()),
                CurrencyUtils.formatPKR(sale.getTotalAmount()),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            );

            Files.writeString(outFile, html, StandardCharsets.UTF_8);
            openFileInSystem(outFile.toFile(), parent, "Official Receipt saved to:\n" + outFile.toAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Could not generate printable receipt: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void exportVisitPassToPrintableHtml(VehicleOrder order, Component parent) {
        try {
            Path dir = getExportsDir();
            String safeRef = order.getOrderNumber().replaceAll("[^a-zA-Z0-9_-]", "_");
            Path outFile = dir.resolve("VisitPass_" + safeRef + ".html");

            String html = """
                <!DOCTYPE html>
                <html>
                <head>
                  <meta charset="UTF-8">
                  <title>AutoWorld Showroom Visit Pass - %s</title>
                  <style>
                    body { font-family: 'Segoe UI', Arial, sans-serif; background: #0B1120; color: #F8FAFC; padding: 30px; }
                    .sheet { max-width: 700px; margin: auto; background: #111827; border: 2px solid #D4AF37; border-radius: 14px; padding: 32px; }
                    .top { display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #334155; padding-bottom: 18px; }
                    .brand { font-size: 28px; font-weight: 800; color: #D4AF37; letter-spacing: 2px; }
                    .banner { background: #1E293B; border-left: 4px solid #D4AF37; padding: 14px 18px; margin: 18px 0; border-radius: 8px; }
                    table { width: 100%%; border-collapse: collapse; }
                    td { padding: 10px 8px; border-bottom: 1px solid #1E293B; font-size: 14px; }
                    td.lbl { color: #94A3B8; width: 38%%; }
                    td.val { font-weight: 600; }
                    .print-btn { background: #D4AF37; color: #0F172A; border: none; padding: 10px 20px; font-weight: bold; border-radius: 8px; cursor: pointer; margin-top: 18px; }
                    @media print { .print-btn { display: none; } body { background: #fff; color: #000; } .sheet { background: #fff; color: #000; } }
                  </style>
                </head>
                <body>
                  <div class="sheet">
                    <div class="top">
                      <div>
                        <div class="brand">AUTOWORLD</div>
                        <div style="color:#94A3B8;font-size:12px;">IMPORT ORDER &amp; SHOWROOM APPOINTMENT PASS</div>
                      </div>
                      <div>%s</div>
                    </div>
                    <div class="banner">
                      <div style="font-size:12px;color:#94A3B8;">SCHEDULED SHOWROOM VISIT &amp; VEHICLE READINESS</div>
                      <div style="font-size:20px;font-weight:bold;color:#D4AF37;margin-top:4px;">%s</div>
                    </div>
                    <table>
                      <tr><td class="lbl">Order Reference</td><td class="val">%s</td></tr>
                      <tr><td class="lbl">Customer Name</td><td class="val">%s</td></tr>
                      <tr><td class="lbl">Phone Number</td><td class="val">%s</td></tr>
                      <tr><td class="lbl">Vehicle Ordered</td><td class="val">%s</td></tr>
                      <tr><td class="lbl">Order Type</td><td class="val">%s</td></tr>
                      <tr><td class="lbl">Current Status</td><td class="val" style="color:#10B981;">%s</td></tr>
                      <tr><td class="lbl">Instructions</td><td class="val">%s</td></tr>
                    </table>
                    <button class="print-btn" onclick="window.print()">Print / Save Visit Pass</button>
                  </div>
                </body>
                </html>
                """.formatted(
                order.getOrderNumber(),
                buildQrSvg(order.getOrderNumber()),
                order.getFormattedVisitSchedule(),
                order.getOrderNumber(),
                order.getCustomer().getFullName(),
                order.getCustomer().getPhoneNumber(),
                order.getVehicleDisplayTitle(),
                order.getOrderType(),
                order.getOrderStatus(),
                order.getNotes() != null ? order.getNotes() : ""
            );

            Files.writeString(outFile, html, StandardCharsets.UTF_8);
            openFileInSystem(outFile.toFile(), parent, "Showroom Visit Pass saved to:\n" + outFile.toAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Could not generate visit pass: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void openFileInSystem(File file, Component parent, String fallbackMsg) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(file.toURI());
                return;
            }
        } catch (Exception ignored) {
        }
        JOptionPane.showMessageDialog(parent, fallbackMsg, "Document Generated", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void exportTableToCsv(JTable table, String defaultFileName, Component parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Table to Excel (.csv)");
        chooser.setSelectedFile(new File(defaultFileName + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Spreadsheet (*.csv)", "csv"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try {
            TableModel model = table.getModel();
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < model.getColumnCount(); c++) {
                sb.append(escapeCsv(model.getColumnName(c)));
                if (c < model.getColumnCount() - 1) sb.append(',');
            }
            sb.append('\n');

            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    Object val = model.getValueAt(r, c);
                    sb.append(escapeCsv(val != null ? val.toString() : ""));
                    if (c < model.getColumnCount() - 1) sb.append(',');
                }
                sb.append('\n');
            }

            Files.writeString(file.toPath(), sb.toString(), StandardCharsets.UTF_8);
            int openNow = JOptionPane.showConfirmDialog(parent,
                "Exported " + model.getRowCount() + " rows successfully to:\n" + file.getAbsolutePath() + "\n\nOpen file now?",
                "Excel CSV Export Complete", JOptionPane.YES_NO_OPTION);
            if (openNow == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "CSV Export failed: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escapeCsv(String text) {
        String escaped = text.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
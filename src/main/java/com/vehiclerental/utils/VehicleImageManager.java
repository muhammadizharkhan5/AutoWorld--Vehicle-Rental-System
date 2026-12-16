package com.vehiclerental.utils;

import com.vehiclerental.config.AppConfig;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.exceptions.ValidationException;
import com.vehiclerental.models.Vehicle;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class VehicleImageManager {

    private static final Map<String, ImageIcon> ICON_CACHE = new ConcurrentHashMap<>();
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(8))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();

    private static final Pattern THUMB_URL_PATTERN = Pattern.compile("\"thumburl\":\"([^\"]+)\"");
    private static final Pattern FULL_URL_PATTERN = Pattern.compile("\"url\":\"([^\"]+)\"");
    private static final Pattern TITLE_PATTERN = Pattern.compile("\"title\":\"(File:[^\"]+)\"");

    private VehicleImageManager() {
    }

    public static Path getImagesRootDir() {
        Path dir = Paths.get(AppConfig.getImagesDirectory());
        try {
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
        } catch (IOException e) {
            throw new AutoWorldException("Unable to create vehicle-images directory: " + e.getMessage(), e);
        }
        return dir;
    }

    public static ImageIcon getVehicleImage(Vehicle vehicle, int width, int height) {
        String path = vehicle != null ? vehicle.getImagePath() : null;
        String cacheKey = (path != null ? path : "FALLBACK_" + (vehicle != null ? vehicle.getCategory() : "CAR"))
            + "_" + width + "x" + height;

        ImageIcon cached = ICON_CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        BufferedImage source = loadLocalImage(path);
        if (source == null) {
            source = createCategoryFallbackImage(vehicle, width, height);
        }

        BufferedImage scaled = scaleCover(source, width, height);
        ImageIcon icon = new ImageIcon(scaled);
        ICON_CACHE.put(cacheKey, icon);
        return icon;
    }

    private static BufferedImage loadLocalImage(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }
        try {
            File file = new File(imagePath);
            if (!file.exists()) {
                file = getImagesRootDir().resolve(Paths.get(imagePath).getFileName()).toFile();
            }
            if (file.exists() && file.isFile()) {
                return ImageIO.read(file);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public static String assignManualImage(Vehicle vehicle, File selectedFile) {
        if (vehicle == null) {
            throw new ValidationException("Vehicle must be saved before assigning an image.");
        }
        if (selectedFile == null || !selectedFile.exists() || !selectedFile.isFile()) {
            throw new ValidationException("Please select a valid image file.");
        }

        try {
            BufferedImage img = ImageIO.read(selectedFile);
            if (img == null) {
                throw new ValidationException("Selected file is not a valid readable image (JPG/PNG).");
            }

            String safeName = sanitizeFilename("veh_" + vehicle.getVehicleId() + "_" + vehicle.getBrand() + "_" + vehicle.getModel()) + ".jpg";
            Path targetPath = getImagesRootDir().resolve(safeName);

            BufferedImage rgbImage = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = rgbImage.createGraphics();
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, img.getWidth(), img.getHeight());
            g2.drawImage(img, 0, 0, null);
            g2.dispose();

            ImageIO.write(rgbImage, "jpg", targetPath.toFile());
            String relativePath = AppConfig.getImagesDirectory() + "/" + safeName;
            clearCacheFor(vehicle.getImagePath());
            clearCacheFor(relativePath);
            return relativePath;
        } catch (IOException e) {
            throw new AutoWorldException("Failed to save vehicle image: " + e.getMessage(), e);
        }
    }

    public static Optional<String> autoFetchFromWikimedia(Vehicle vehicle) {
        if (vehicle == null) {
            return Optional.empty();
        }
        try {
            String query = vehicle.getBrand() + " " + vehicle.getModel() + " car";
            if ("Bike".equalsIgnoreCase(vehicle.getCategory())) {
                query = vehicle.getBrand() + " " + vehicle.getModel() + " motorcycle";
            } else if ("Bus".equalsIgnoreCase(vehicle.getCategory())) {
                query = vehicle.getBrand() + " " + vehicle.getModel() + " bus";
            } else if ("Truck".equalsIgnoreCase(vehicle.getCategory())) {
                query = vehicle.getBrand() + " " + vehicle.getModel() + " truck";
            }

            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
            String apiUrl = "https://commons.wikimedia.org/w/api.php?action=query&generator=search"
                + "&gsrsearch=filetype:bitmap+" + encodedQuery
                + "&gsrnamespace=6&gsrlimit=5&prop=imageinfo&iiprop=url|mime&iiurlwidth=800&format=json";

            HttpRequest apiReq = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("User-Agent", "AutoWorldShowroomApp/1.0 (University OOP Lab Project)")
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

            HttpResponse<String> apiRes = HTTP_CLIENT.send(apiReq, HttpResponse.BodyHandlers.ofString());
            if (apiRes.statusCode() != 200) {
                return Optional.empty();
            }

            String body = apiRes.body();
            String imageUrl = extractFirstUrl(THUMB_URL_PATTERN, body);
            if (imageUrl == null) {
                imageUrl = extractFirstUrl(FULL_URL_PATTERN, body);
            }
            if (imageUrl == null) {
                return Optional.empty();
            }

            String fileTitle = extractFirstUrl(TITLE_PATTERN, body);
            HttpRequest imgReq = HttpRequest.newBuilder()
                .uri(URI.create(imageUrl))
                .header("User-Agent", "AutoWorldShowroomApp/1.0 (University OOP Lab Project)")
                .timeout(Duration.ofSeconds(12))
                .GET()
                .build();

            HttpResponse<byte[]> imgRes = HTTP_CLIENT.send(imgReq, HttpResponse.BodyHandlers.ofByteArray());
            if (imgRes.statusCode() != 200 || imgRes.body() == null || imgRes.body().length < 2048) {
                return Optional.empty();
            }

            BufferedImage downloaded = ImageIO.read(new ByteArrayInputStream(imgRes.body()));
            if (downloaded == null) {
                return Optional.empty();
            }

            String safeName = sanitizeFilename("veh_" + vehicle.getVehicleId() + "_" + vehicle.getBrand() + "_" + vehicle.getModel()) + ".jpg";
            Path targetPath = getImagesRootDir().resolve(safeName);

            BufferedImage rgbImage = new BufferedImage(downloaded.getWidth(), downloaded.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = rgbImage.createGraphics();
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, downloaded.getWidth(), downloaded.getHeight());
            g2.drawImage(downloaded, 0, 0, null);
            g2.dispose();

            ImageIO.write(rgbImage, "jpg", targetPath.toFile());
            String relativePath = AppConfig.getImagesDirectory() + "/" + safeName;
            vehicle.setImageAttribution("Wikimedia Commons" + (fileTitle != null ? " (" + fileTitle + ")" : ""));
            clearCacheFor(vehicle.getImagePath());
            clearCacheFor(relativePath);
            return Optional.of(relativePath);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private static String extractFirstUrl(Pattern pattern, String json) {
        Matcher m = pattern.matcher(json);
        while (m.find()) {
            String raw = m.group(1).replace("\\/", "/");
            if (!raw.toLowerCase().endsWith(".svg") && !raw.toLowerCase().endsWith(".tif")) {
                return raw;
            }
        }
        return null;
    }

    public static void clearCacheFor(String pathPrefix) {
        if (pathPrefix == null || pathPrefix.isBlank()) {
            return;
        }
        ICON_CACHE.keySet().removeIf(k -> k.startsWith(pathPrefix));
    }

    private static String sanitizeFilename(String raw) {
        return raw.toLowerCase().replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
    }

    private static BufferedImage scaleCover(BufferedImage src, int targetW, int targetH) {
        BufferedImage dest = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = dest.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double scaleX = (double) targetW / src.getWidth();
        double scaleY = (double) targetH / src.getHeight();
        double scale = Math.max(scaleX, scaleY);

        int drawW = (int) Math.round(src.getWidth() * scale);
        int drawH = (int) Math.round(src.getHeight() * scale);
        int x = (targetW - drawW) / 2;
        int y = (targetH - drawH) / 2;

        g2.setClip(new RoundRectangle2D.Double(0, 0, targetW, targetH, 14, 14));
        g2.drawImage(src, x, y, drawW, drawH, null);
        g2.dispose();
        return dest;
    }

    public static BufferedImage createCategoryFallbackImage(Vehicle vehicle, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint bg = new GradientPaint(0, 0, new Color(15, 23, 42), w, h, new Color(30, 41, 59));
        g2.setPaint(bg);
        g2.fillRect(0, 0, w, h);

        // Subtle gold spotlight arc
        g2.setColor(new Color(212, 175, 55, 32));
        g2.fillOval(w / 6, h / 6, (w * 2) / 3, (h * 2) / 3);

        // Draw stylized vector automotive silhouette
        int cx = w / 2;
        int cy = h / 2 - 6;
        g2.setColor(new Color(212, 175, 55, 190));
        g2.setStroke(new BasicStroke(2.2f));

        String cat = vehicle != null ? vehicle.getCategory() : "Economy";
        if ("Bike".equalsIgnoreCase(cat)) {
            g2.drawOval(cx - 48, cy + 4, 26, 26);
            g2.drawOval(cx + 22, cy + 4, 26, 26);
            g2.drawLine(cx - 35, cy + 17, cx - 8, cy - 10);
            g2.drawLine(cx - 8, cy - 10, cx + 20, cy - 10);
            g2.drawLine(cx + 20, cy - 10, cx + 35, cy + 17);
        } else if ("Bus".equalsIgnoreCase(cat)) {
            g2.drawRoundRect(cx - 72, cy - 24, 144, 48, 12, 12);
            g2.fillOval(cx - 52, cy + 16, 20, 20);
            g2.fillOval(cx + 32, cy + 16, 20, 20);
        } else if ("Truck".equalsIgnoreCase(cat)) {
            g2.drawRect(cx - 72, cy - 22, 92, 44);
            g2.drawRoundRect(cx + 22, cy - 10, 48, 32, 8, 8);
            g2.fillOval(cx - 50, cy + 14, 20, 20);
            g2.fillOval(cx + 38, cy + 14, 20, 20);
        } else {
            // Sedan / SUV / Luxury silhouette
            int roofH = "Family SUV".equalsIgnoreCase(cat) ? 24 : 18;
            g2.drawRoundRect(cx - 74, cy - 4, 148, 26, 14, 14);
            g2.drawArc(cx - 44, cy - roofH - 4, 88, roofH * 2, 0, 180);
            g2.fillOval(cx - 50, cy + 14, 22, 22);
            g2.fillOval(cx + 28, cy + 14, 22, 22);
        }

        // Brand & Model label
        String title = vehicle != null ? (vehicle.getBrand() + " " + vehicle.getModel()) : "AutoWorld Showcase";
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.setColor(new Color(248, 250, 252));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, Math.max(12, (w - fm.stringWidth(title)) / 2), h - 28);

        String sub = "Click 'Photo' to assign or auto-fetch image";
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.setColor(new Color(212, 175, 55));
        FontMetrics fm2 = g2.getFontMetrics();
        g2.drawString(sub, Math.max(12, (w - fm2.stringWidth(sub)) / 2), h - 12);

        g2.dispose();
        return img;
    }
}
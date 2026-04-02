package main.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;

public class AssetLoader {

    private static final Map<String, BufferedImage> imageCache = new ConcurrentHashMap<>();
    private static Font pixelFont = null;
    private static final String ASSET_BASE = "src/main/assets/";

    public static BufferedImage loadImage(String relativePath) {
        if (imageCache.containsKey(relativePath)) {
            return imageCache.get(relativePath);
        }
        try {
            File file = new File(ASSET_BASE + relativePath);
            BufferedImage img = ImageIO.read(file);
            imageCache.put(relativePath, img);
            return img;
        } catch (Exception e) {
            System.err.println("Failed to load image: " + relativePath + " - " + e.getMessage());
            return null;
        }
    }

    public static Font getPixelFont(float size) {
        if (pixelFont == null) {
            try {
                File fontFile = new File(ASSET_BASE + "font/Jersey10-Regular.ttf");
                pixelFont = Font.createFont(Font.TRUETYPE_FONT, fontFile);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(pixelFont);
            } catch (Exception e) {
                System.err.println("Failed to load pixel font: " + e.getMessage());
                pixelFont = new Font("Monospaced", Font.BOLD, 12);
            }
        }
        return pixelFont.deriveFont(size);
    }

    public static BufferedImage scaleImage(BufferedImage img, int width, int height) {
        if (img == null) return null;
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(img, 0, 0, width, height, null);
        g2.dispose();
        return scaled;
    }
}

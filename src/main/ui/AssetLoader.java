package main.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;

/**
 * Static utility class for loading and caching image and font assets used
 * throughout the KeyHunter UI.
 *
 * <p>All loaded {@link BufferedImage} objects are stored in a thread-safe
 * {@link ConcurrentHashMap} keyed by their relative path, so each asset file
 * is read from disk only once per JVM session regardless of how many screens
 * request it.</p>
 *
 * <p>Used by virtually every UI screen and component in the
 * {@code main.ui.screens} package to load background images, button graphics,
 * and the {@code BirdSpriteSheet} sprite atlas.  Also used by
 * {@link BirdSpriteSheet} directly.</p>
 *
 * @author
 */
public class AssetLoader {

    /**
     * Thread-safe cache mapping asset relative paths to their decoded images.
     * An image is inserted on first load and returned on all subsequent calls.
     */
    private static final Map<String, BufferedImage> imageCache = new ConcurrentHashMap<>();

    /**
     * Lazily initialised instance of the Jersey10-Regular pixel font.
     * {@code null} until the first call to {@link #getPixelFont(float)}.
     */
    private static Font pixelFont = null;

    /**
     * Root directory for all asset files, relative to the project working
     * directory.  Images and fonts are located in subdirectories beneath this
     * path.
     */
    private static final String ASSET_BASE = "src/main/assets/";

    /**
     * Loads a {@link BufferedImage} from the assets folder, returning a cached
     * copy on subsequent calls for the same path.
     *
     * <p>The full file path is resolved as {@code ASSET_BASE + relativePath}.
     * If the file cannot be read (missing file, unsupported format, I/O error)
     * a message is printed to {@code System.err} and {@code null} is
     * returned.</p>
     *
     * @param relativePath path to the image file relative to
     *                     {@code src/main/assets/} (e.g.
     *                     {@code "sprites/duckhunt_various_sprites_sheet.png"})
     * @return the decoded {@link BufferedImage}, or {@code null} if loading
     *         failed
     */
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

    /**
     * Returns the Jersey10-Regular pixel font derived at the requested point
     * size.
     *
     * <p>The underlying {@link Font} is loaded from
     * {@code src/main/assets/font/Jersey10-Regular.ttf} and registered with
     * the local {@link java.awt.GraphicsEnvironment} on first call.  If the
     * font file is unavailable, a plain {@code Monospaced BOLD 12pt} system
     * font is used as a fallback.  Subsequent calls reuse the cached base font
     * and only call {@link Font#deriveFont(float)} to apply the requested
     * size.</p>
     *
     * <p>Consumed by all screen classes that render styled text, including
     * {@code MainMenuScreen}, {@code GameScreen}, and {@code GameOverScreen}.</p>
     *
     * @param size the desired font size in points
     * @return a {@link Font} instance at the requested size using the
     *         Jersey10-Regular typeface (or a system fallback)
     */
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

    /**
     * Creates a new {@link BufferedImage} that is a bilinear-scaled copy of
     * {@code img} at the given pixel dimensions.
     *
     * <p>The result always uses {@link BufferedImage#TYPE_INT_ARGB} so that
     * transparency is preserved.  If {@code img} is {@code null}, {@code null}
     * is returned immediately without throwing.</p>
     *
     * <p>Commonly called by screen classes and {@link BirdSpriteSheet} when a
     * raw asset needs to be resized to fit a specific UI slot.</p>
     *
     * @param img    the source image to scale; may be {@code null}
     * @param width  the desired width in pixels (must be &gt; 0)
     * @param height the desired height in pixels (must be &gt; 0)
     * @return a new {@link BufferedImage} at the requested dimensions, or
     *         {@code null} if {@code img} was {@code null}
     */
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

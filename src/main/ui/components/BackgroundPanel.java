package main.ui.components;

import main.ui.AssetLoader;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * A {@link JPanel} that renders a full-bleed background image scaled to fill the panel's
 * current dimensions at paint time.
 *
 * <p>The image is loaded via {@link main.ui.AssetLoader#loadImage(String)} and drawn with
 * bilinear interpolation so it scales smoothly at any window size. The panel is set
 * non-opaque so child components can paint over it without clearing the background.</p>
 *
 * <p>Used as the root content-pane container in virtually every screen of the application,
 * including {@code MainMenuScreen}, {@code PlayerScreen}, {@code GameModeSelectScreen},
 * {@code LoginScreen}, {@code GameScreen}, and {@code GameOverScreen}.</p>
 *
 * @author
 */
public class BackgroundPanel extends JPanel {

    /**
     * The background image drawn to fill the panel.
     * Loaded once in the constructor and reused on every repaint.
     */
    private BufferedImage backgroundImage;

    /**
     * Constructs a {@code BackgroundPanel} that displays the image located at the given
     * resource path.
     *
     * <p>The path is forwarded to {@link main.ui.AssetLoader#loadImage(String)}, which
     * resolves it relative to the application's resource root. If the image cannot be
     * loaded, the panel will simply render as transparent.</p>
     *
     * @param imagePath the resource-relative path to the background image
     *                  (e.g. {@code "ui/background.png"})
     */
    public BackgroundPanel(String imagePath) {
        this.backgroundImage = AssetLoader.loadImage(imagePath);
        setOpaque(false);
    }

    /**
     * Paints the background image scaled to the panel's current width and height.
     *
     * <p>Bilinear interpolation is applied via
     * {@link RenderingHints#VALUE_INTERPOLATION_BILINEAR} to reduce pixellation when the
     * window is resized. If {@code backgroundImage} is {@code null} (e.g. the resource was
     * not found), this method delegates to the super implementation and returns without
     * drawing anything.</p>
     *
     * @param g the {@link Graphics} context supplied by the Swing paint system
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
        }
    }

}

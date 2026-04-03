package main.ui.components;

import main.ui.AssetLoader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * A {@link JButton} that renders itself using pre-loaded PNG images rather than the
 * standard Swing button look-and-feel.
 *
 * <p>Two images are maintained: a normal-state image and a hover-state image. The hover
 * image is also displayed when the button owns keyboard focus, giving consistent visual
 * feedback for both mouse and keyboard navigation. A gold rounded-rectangle focus
 * indicator is drawn on top when the button has focus, matching the focus style used
 * by {@link StyledButton}.</p>
 *
 * <p>Images are loaded from the {@code ui/} resource directory via
 * {@link main.ui.AssetLoader#loadImage(String)}. The naming convention expected is:
 * {@code ui/<baseName>.png} for the normal state and
 * {@code ui/<baseName>-hover.png} for the hover state.</p>
 *
 * <p>Preferred size is fixed at 250 x 55 pixels. Used in {@code MainMenuScreen} and
 * {@code PlayerScreen} for the primary navigation buttons (e.g. Play, Settings, Quit).</p>
 *
 * @author
 */
public class ImageButton extends JButton {

    /**
     * The image rendered in the button's default (non-hovered, non-focused) state.
     */
    private BufferedImage normalImg;

    /**
     * The image rendered when the cursor is over the button or the button owns keyboard focus.
     */
    private BufferedImage hoverImg;

    /**
     * Tracks whether the mouse cursor is currently inside the button bounds.
     * Updated by the internal {@link MouseAdapter}.
     */
    private boolean hovered = false;

    /**
     * Constructs an {@code ImageButton} by loading normal and hover images derived from
     * {@code baseName}.
     *
     * <p>The constructor loads:
     * <ul>
     *   <li>{@code ui/<baseName>.png} — normal state</li>
     *   <li>{@code ui/<baseName>-hover.png} — hover / focused state</li>
     * </ul>
     * Standard Swing button chrome (border, content fill, focus paint) is disabled so
     * only the custom images are visible. A hand cursor is set to signal interactivity.</p>
     *
     * @param baseName the base filename (without path prefix or extension) used to derive
     *                 both image resource paths (e.g. {@code "btn-play"})
     */
    public ImageButton(String baseName) {
        super("");
        normalImg = AssetLoader.loadImage("ui/" + baseName + ".png");
        hoverImg = AssetLoader.loadImage("ui/" + baseName + "-hover.png");
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(250, 55));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
        });
    }

    /**
     * Paints the button by drawing the appropriate image scaled to the component bounds,
     * followed by an optional gold focus ring.
     *
     * <p>If the button is hovered or focused, {@code hoverImg} is used; otherwise
     * {@code normalImg} is used. If {@code hoverImg} is {@code null}, the method falls
     * back to {@code normalImg}. When the button owns keyboard focus a gold
     * rounded-rectangle outline (3 px stroke, arc 8) is drawn over the image to make
     * the focused state visible during keyboard navigation.</p>
     *
     * @param g the {@link Graphics} context supplied by the Swing paint system
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        BufferedImage img = (hovered || isFocusOwner()) ? hoverImg : normalImg;
        if (img == null) img = normalImg;
        if (img != null) {
            g2.drawImage(img, 0, 0, getWidth(), getHeight(), null);
        }
        if (isFocusOwner()) {
            g2.setColor(new Color(255, 215, 0));
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
        }
    }
}

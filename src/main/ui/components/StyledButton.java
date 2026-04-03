package main.ui.components;

import main.ui.AssetLoader;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * A {@link JButton} with a custom dark-theme appearance that replaces the default Swing
 * look-and-feel with fully hand-painted graphics.
 *
 * <p>The button supports four visual states driven by instance flags and focus ownership:
 * <ul>
 *   <li><b>Normal</b> — dark grey background ({@code rgb(42,42,42)}), white label text.</li>
 *   <li><b>Hover / Focused</b> — slightly lighter background ({@code rgb(58,58,58)}),
 *       gold label text ({@code rgb(255,215,0)}).</li>
 *   <li><b>Pressed</b> — darkest background ({@code rgb(26,26,26)}).</li>
 *   <li><b>Disabled</b> — label text dimmed to {@code rgb(100,100,100)}.</li>
 * </ul>
 * A grey border and, when focused, a gold rounded-rectangle focus ring are always drawn
 * on top of the background fill. Anti-aliasing is enabled for smooth rounded corners.</p>
 *
 * <p>The pixel font is loaded via {@link main.ui.AssetLoader#getPixelFont(float)} at
 * 24 pt. The default preferred size is 250 x 55 pixels; an overloaded constructor allows
 * specifying an arbitrary size.</p>
 *
 * <p>Used throughout all non-menu screens including {@code LoginScreen},
 * {@code ParentalControlScreen}, {@code GameOverScreen}, {@code CreateChildAccountScreen},
 * and {@code ResetPasswordParentalScreen}.</p>
 *
 * @author
 */
public class StyledButton extends JButton {

    /**
     * {@code true} while the mouse cursor is inside the button's bounds.
     * Toggled by the internal {@link MouseAdapter}.
     */
    private boolean hovered = false;

    /**
     * {@code true} while the primary mouse button is held down over the button.
     * Toggled by the internal {@link MouseAdapter}.
     */
    private boolean pressed = false;

    /** Background colour used in the normal (non-hovered, non-pressed) state. */
    private static final Color BG_NORMAL = new Color(42, 42, 42);

    /** Background colour used when the button is hovered or focused. */
    private static final Color BG_HOVER = new Color(58, 58, 58);

    /** Background colour used while the button is being pressed. */
    private static final Color BG_PRESSED = new Color(26, 26, 26);

    /** Colour of the 1-pixel border that outlines the button at all times. */
    private static final Color BORDER_COLOR = new Color(80, 80, 80);

    /** Label text colour in the normal state. */
    private static final Color TEXT_NORMAL = Color.WHITE;

    /** Label text colour in the hover and focused states. */
    private static final Color TEXT_HOVER = new Color(255, 215, 0);

    /** Colour of the focus ring drawn when the button owns keyboard focus. */
    private static final Color FOCUS_COLOR = new Color(255, 215, 0);

    /**
     * Constructs a {@code StyledButton} with the default preferred size of 250 x 55 pixels.
     *
     * <p>Delegates to {@link #StyledButton(String, int, int)} with {@code width=250} and
     * {@code height=55}.</p>
     *
     * @param text the button label displayed in the centre of the component
     */
    public StyledButton(String text) {
        this(text, 250, 55);
    }

    /**
     * Constructs a {@code StyledButton} with an explicit preferred size.
     *
     * <p>Standard Swing button chrome is disabled. A hand cursor is set, the pixel font
     * is loaded at 24 pt, and mouse listeners are registered to track hover and press
     * states so that {@link #paintComponent(Graphics)} can select the correct colours.</p>
     *
     * @param text   the button label displayed in the centre of the component
     * @param width  the preferred width in pixels
     * @param height the preferred height in pixels
     */
    public StyledButton(String text, int width, int height) {
        super(text);
        setFont(AssetLoader.getPixelFont(24f));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(width, height));
        setForeground(TEXT_NORMAL);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
            @Override
            public void mouseExited(MouseEvent e) { hovered = false; pressed = false; repaint(); }
            @Override
            public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
            @Override
            public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
        });
    }

    /**
     * Paints the button background, border, optional focus ring, and centred label text.
     *
     * <p>The painting order is:
     * <ol>
     *   <li>Filled rounded rectangle in the state-appropriate background colour.</li>
     *   <li>Grey border rounded rectangle (2 px stroke).</li>
     *   <li>Gold focus ring rounded rectangle (3 px stroke), only when focused.</li>
     *   <li>Centred label text in the state-appropriate foreground colour; dimmed grey
     *       when the button is disabled.</li>
     * </ol>
     * Anti-aliasing is enabled for all drawing operations.</p>
     *
     * @param g the {@link Graphics} context supplied by the Swing paint system
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color bg = pressed ? BG_PRESSED : (hovered || isFocusOwner()) ? BG_HOVER : BG_NORMAL;
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

        g2.setColor(BORDER_COLOR);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);

        if (isFocusOwner()) {
            g2.setColor(FOCUS_COLOR);
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
        }

        g2.setFont(getFont());
        Color textColor = (hovered || isFocusOwner()) ? TEXT_HOVER : TEXT_NORMAL;
        if (!isEnabled()) {
            textColor = new Color(100, 100, 100);
        }
        g2.setColor(textColor);
        FontMetrics fm = g2.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(getText())) / 2;
        int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(getText(), textX, textY);
    }
}

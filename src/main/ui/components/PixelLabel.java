package main.ui.components;

import main.ui.AssetLoader;

import javax.swing.*;
import java.awt.*;

/**
 * A {@link JLabel} that renders its text using the Jersey10-Regular pixel (bitmap-style)
 * font loaded via {@link main.ui.AssetLoader#getPixelFont(float)}.
 *
 * <p>All instances are horizontally centred. Two constructor overloads are provided: one
 * that uses white as the default foreground colour, and one that accepts an explicit
 * {@link Color}. This makes the label suitable for both light-on-dark title text and
 * coloured status or score displays.</p>
 *
 * <p>Used throughout virtually every screen in the application for titles, section headers,
 * and display text — including {@code MainMenuScreen}, {@code GameScreen},
 * {@code GameOverScreen}, {@code LoginScreen}, {@code PlayerScreen}, and
 * {@code ParentalControlScreen}.</p>
 *
 * @author
 */
public class PixelLabel extends JLabel {

    /**
     * Constructs a {@code PixelLabel} with white foreground text at the specified font size.
     *
     * <p>The label text is centred horizontally via
     * {@link SwingConstants#CENTER}.</p>
     *
     * @param text     the text to display on the label
     * @param fontSize the point size passed to {@link main.ui.AssetLoader#getPixelFont(float)}
     *                 to derive the Jersey10-Regular font instance
     */
    public PixelLabel(String text, float fontSize) {
        super(text);
        setFont(AssetLoader.getPixelFont(fontSize));
        setForeground(Color.WHITE);
        setHorizontalAlignment(SwingConstants.CENTER);
    }

    /**
     * Constructs a {@code PixelLabel} with an explicit foreground colour at the specified
     * font size.
     *
     * <p>The label text is centred horizontally via
     * {@link SwingConstants#CENTER}.</p>
     *
     * @param text     the text to display on the label
     * @param fontSize the point size passed to {@link main.ui.AssetLoader#getPixelFont(float)}
     *                 to derive the Jersey10-Regular font instance
     * @param color    the foreground colour for the label text
     */
    public PixelLabel(String text, float fontSize, Color color) {
        super(text);
        setFont(AssetLoader.getPixelFont(fontSize));
        setForeground(color);
        setHorizontalAlignment(SwingConstants.CENTER);
    }

}

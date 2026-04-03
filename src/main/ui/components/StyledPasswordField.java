package main.ui.components;

import main.ui.AssetLoader;

import javax.swing.*;
import java.awt.*;

/**
 * A {@link JPasswordField} pre-configured with the KeyHunter dark-theme styling for
 * password input fields.
 *
 * <p>Visual characteristics and dimensions are identical to {@link StyledTextField}:
 * <ul>
 *   <li>Background: {@code rgb(30,30,30)} (near-black).</li>
 *   <li>Foreground and caret: white.</li>
 *   <li>Border: 2 px grey ({@code rgb(100,100,100)}) line border with 8/10 px inner padding.</li>
 *   <li>Font: Jersey10-Regular pixel font at 18 pt, loaded via
 *       {@link main.ui.AssetLoader#getPixelFont(float)}.</li>
 *   <li>Preferred size: 300 x 45 pixels.</li>
 *   <li>Echo character: {@code '*'} — typed characters are masked.</li>
 * </ul>
 *
 * <p>Used in {@code LoginScreen} for the password input, and in
 * {@code CreateChildAccountScreen} and {@code ResetPasswordParentalScreen} for all
 * password form fields. For plain-text input, see {@link StyledTextField}.</p>
 *
 * @author
 */
public class StyledPasswordField extends JPasswordField {

    /**
     * Constructs a {@code StyledPasswordField} with the given column hint and applies the
     * KeyHunter dark-theme styling, including masking typed characters with {@code '*'}.
     *
     * <p>The {@code columns} value is forwarded to {@link JPasswordField#JPasswordField(int)}
     * and influences the component's preferred width calculation, though the explicit
     * {@link java.awt.Dimension} of 300 x 45 px takes precedence during layout.</p>
     *
     * @param columns the number of columns used as a layout sizing hint
     */
    public StyledPasswordField(int columns) {
        super(columns);
        setFont(AssetLoader.getPixelFont(18f));
        setBackground(new Color(30, 30, 30));
        setForeground(Color.WHITE);
        setCaretColor(Color.WHITE);
        setEchoChar('*');
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 100), 2),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        setPreferredSize(new Dimension(300, 45));
    }
}

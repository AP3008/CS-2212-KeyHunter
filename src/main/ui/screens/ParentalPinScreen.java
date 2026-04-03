package main.ui.screens;

import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.ImageButton;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;
import main.ui.components.StyledButton;
import main.ui.components.StyledPasswordField;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.Arrays;

/**
 * PIN entry screen that guards access to the parental controls area.
 *
 * <p>Presents a password field that masks input as asterisks. When the user
 * submits the PIN, it is verified via
 * {@link main.services.ParentalControlService#verifyPin(String)}. The default
 * PIN is {@code "1234"}. On a successful match the screen transitions to
 * {@link ParentalControlScreen}; on failure an inline error message is shown
 * and the field is cleared.
 *
 * <p>This screen is registered in {@link main.ui.ScreenManager} under the key
 * {@code ScreenManager.PARENTAL_PIN} and is navigated to from
 * {@link MainMenuScreen} when the player chooses the Parental Controls option.
 *
 * @author
 */
public class ParentalPinScreen extends BackgroundPanel implements Refreshable {

    /** Keyboard navigation handler that cycles focus between the PIN field and buttons. */
    private MenuKeyHandler keyHandler;

    /** Password field used to collect the PIN; input is masked as asterisks. */
    private StyledPasswordField pinField;

    /** Label used to display inline error messages (e.g. "Incorrect PIN"). */
    private PixelLabel errorLabel;

    /**
     * Constructs the PIN entry screen and wires all UI components and action listeners.
     *
     * <p>The submit action (triggered by the button or by pressing Enter inside
     * {@code pinField}) calls
     * {@link main.services.ParentalControlService#verifyPin(String)} via the
     * supplied {@code screenManager}. On success, the screen navigates to
     * {@link ParentalControlScreen}; on failure it shows an error and clears the
     * field. The back button and the Escape key both return to
     * {@link MainMenuScreen}.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to
     *                      switch screens and access the
     *                      {@code ParentalControlService}
     */
    public ParentalPinScreen(ScreenManager screenManager) {
        super("bg/generic-menu-bg.png");
        setLayout(new GridBagLayout());

        JPanel contentPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(0, 0, 0, 180));
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80), 2),
            BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));
        contentPanel.setOpaque(false);

        PixelLabel titleLabel = new PixelLabel("Parental Controls", 42f, new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        PixelLabel pinLabel = new PixelLabel("Enter PIN", 24f);
        pinLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        pinField = new StyledPasswordField(10);
        pinField.setMaximumSize(new Dimension(250, 45));
        pinField.setAlignmentX(Component.CENTER_ALIGNMENT);

        errorLabel = new PixelLabel(" ", 18f, new Color(255, 80, 80));
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton submitBtn = new StyledButton("Submit");
        submitBtn.setMaximumSize(new Dimension(250, 55));
        submitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageButton backBtn = new ImageButton("back-button");
        backBtn.setMaximumSize(new Dimension(250, 55));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(25));
        contentPanel.add(pinLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(pinField);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(errorLabel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(submitBtn);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(backBtn);

        add(contentPanel);

        ActionListener submitAction = e -> {
            String pin = new String(pinField.getPassword()).trim();
            if (screenManager.getParentalControlService().verifyPin(pin)) {
                pinField.setText("");
                errorLabel.setText(" ");
                screenManager.showScreen(ScreenManager.PARENTAL_CONTROL);
            } else {
                errorLabel.setText("Incorrect PIN");
                pinField.setText("");
            }
        };

        submitBtn.addActionListener(submitAction);
        pinField.addActionListener(submitAction);

        backBtn.addActionListener(e -> {
            pinField.setText("");
            errorLabel.setText(" ");
            screenManager.showScreen(ScreenManager.MAIN_MENU);
        });

        keyHandler = new MenuKeyHandler(Arrays.asList(pinField, submitBtn, backBtn));
        keyHandler.install(this);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBack");
        getActionMap().put("goBack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                pinField.setText("");
                errorLabel.setText(" ");
                screenManager.showScreen(ScreenManager.MAIN_MENU);
            }
        });
    }

    /**
     * Called by {@link ScreenManager} each time this screen is made visible.
     *
     * <p>Resets the PIN field and clears any lingering error message so that
     * each visit to this screen starts from a clean state. Also resets keyboard
     * focus to the first focusable component via {@link MenuKeyHandler#resetFocus()}.
     */
    @Override
    public void onScreenShown() {
        pinField.setText("");
        errorLabel.setText(" ");
        keyHandler.resetFocus();
    }
}

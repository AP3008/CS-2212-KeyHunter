package main.ui.screens;

import main.account.AccountManager;
import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.Arrays;

/**
 * A screen that presents a username and password form for player authentication.
 * <p>
 * On a successful login attempt the screen delegates to
 * {@link main.account.AccountManager#login(String, String)} via {@link ScreenManager}. If
 * credentials are valid it applies the player's audio settings through
 * {@link main.ui.SoundManager} and navigates to {@link PlayerScreen}
 * ({@code ScreenManager.PLAYER}). On failure an inline error message is displayed and the
 * password field is cleared. The Back button and the Escape key both navigate back to
 * {@link MainMenuScreen}.
 * </p>
 * <p>
 * This screen is displayed by {@link ScreenManager} from {@link MainMenuScreen} when the
 * Login button is pressed. Keyboard navigation among form elements and buttons is handled by
 * {@link MenuKeyHandler}.
 * </p>
 *
 * @author
 */
public class LoginScreen extends BackgroundPanel implements Refreshable {

    /** Reference to the application-wide screen manager used to navigate and access subsystems. */
    private ScreenManager screenManager;

    /** Text field for entering the player's username. */
    private StyledTextField usernameField;

    /** Password field for entering the player's password (characters are masked). */
    private StyledPasswordField passwordField;

    /** Label used to display validation or authentication error messages to the user. */
    private PixelLabel errorLabel;

    /** Handles keyboard (arrow-key / Enter) navigation among the form elements and buttons. */
    private MenuKeyHandler keyHandler;

    /**
     * Constructs the login screen. Builds the semi-transparent form panel containing
     * username/password fields, a login button, a back button, and an error label. Attaches
     * action listeners for form submission, navigation, and the Escape key shortcut.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to switch screens
     *                      and access the account and sound subsystems
     */
    public LoginScreen(ScreenManager screenManager) {
        super("bg/generic-menu-bg.png");
        this.screenManager = screenManager;
        setLayout(new GridBagLayout());

        JPanel formPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(new Color(0, 0, 0, 180));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80), 2),
            BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));
        formPanel.setOpaque(false);

        PixelLabel titleLabel = new PixelLabel("Login", 48f);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        PixelLabel userLabel = new PixelLabel("Username", 22f);
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField = new StyledTextField(15);
        usernameField.setMaximumSize(new Dimension(300, 45));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);

        PixelLabel passLabel = new PixelLabel("Password", 22f);
        passLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        passwordField = new StyledPasswordField(15);
        passwordField.setMaximumSize(new Dimension(300, 45));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        errorLabel = new PixelLabel(" ", 18f, new Color(255, 80, 80));
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton loginBtn = new StyledButton("Login");
        loginBtn.setMaximumSize(new Dimension(250, 55));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageButton backBtn = new ImageButton("back-button");
        backBtn.setMaximumSize(new Dimension(250, 55));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        formPanel.add(titleLabel);
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(userLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(usernameField);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(passLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(errorLabel);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(loginBtn);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(backBtn);

        add(formPanel);

        ActionListener loginAction = e -> attemptLogin();
        loginBtn.addActionListener(loginAction);
        passwordField.addActionListener(loginAction);

        backBtn.addActionListener(e -> {
            clearFields();
            screenManager.showScreen(ScreenManager.MAIN_MENU);
        });

        keyHandler = new MenuKeyHandler(Arrays.asList(usernameField, passwordField, loginBtn, backBtn));
        keyHandler.install(this);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBack");
        getActionMap().put("goBack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                clearFields();
                screenManager.showScreen(ScreenManager.MAIN_MENU);
            }
        });
    }

    /**
     * Called by {@link ScreenManager} each time this screen becomes visible. Resets keyboard
     * focus to the first navigable component via {@link MenuKeyHandler#resetFocus()}.
     */
    @Override
    public void onScreenShown() {
        keyHandler.resetFocus();
    }

    /**
     * Reads the current values from the username and password fields, then attempts
     * authentication via {@link main.account.AccountManager#login(String, String)}.
     * <ul>
     *   <li>If either field is empty, displays a prompt in {@code errorLabel}.</li>
     *   <li>On success: applies the player's saved audio settings, clears the form, and
     *       navigates to {@link PlayerScreen} ({@code ScreenManager.PLAYER}).</li>
     *   <li>On failure: displays an error in {@code errorLabel} and clears the password field.</li>
     * </ul>
     */
    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password");
            return;
        }

        AccountManager am = screenManager.getAccountManager();
        boolean success = am.login(username, password);

        if (success) {
            screenManager.getSoundManager().applySettings(am.getCurrentPlayer().getSettings());
            clearFields();
            screenManager.showScreen(ScreenManager.PLAYER);
        } else {
            errorLabel.setText("Invalid username or password");
            passwordField.setText("");
        }
    }

    /**
     * Resets the username field, password field, and error label to their default empty/blank
     * states. Called before navigating away from this screen so that stale input is not
     * visible if the user returns.
     */
    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        errorLabel.setText(" ");
    }
}

package main.ui.screens;

import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;
import main.ui.components.ImageButton;
import main.ui.components.StyledButton;
import main.ui.components.StyledPasswordField;
import main.ui.components.StyledTextField;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.Arrays;

/**
 * Account-creation form that allows a parent to register a new child account.
 *
 * <p>Provides three input fields (username, password, confirm password) and
 * validates them before delegating to
 * {@link main.account.AccountManager#createAccount(String, String)}.
 * Validation rules enforced:
 * <ul>
 *   <li>All fields must be non-empty.</li>
 *   <li>The password and confirm-password fields must match.</li>
 *   <li>The username must not already exist (duplicate detection is handled
 *       by {@code AccountManager}).</li>
 * </ul>
 *
 * <p>On successful account creation a confirmation dialog is shown and the form
 * is cleared. On failure an inline status message is displayed in red.
 *
 * <p>This screen is registered in {@link main.ui.ScreenManager} under the key
 * {@code ScreenManager.CREATE_CHILD_ACCOUNT}. It is opened from
 * {@link ParentalControlScreen} and returns there on success or cancellation.
 *
 * @author
 */
public class CreateChildAccountScreen extends BackgroundPanel implements Refreshable {

    /** The application-wide screen manager used to switch screens and access account services. */
    private ScreenManager screenManager;

    /** Keyboard navigation handler that cycles focus between form fields and buttons. */
    private MenuKeyHandler keyHandler;

    /** Text field for entering the new account's username. */
    private StyledTextField usernameField;

    /** Password field for entering the new account's password (input masked). */
    private StyledPasswordField passwordField;

    /** Password field for confirming the new account's password (input masked). */
    private StyledPasswordField confirmPasswordField;

    /** Label used to display inline validation or error messages. */
    private PixelLabel statusLabel;

    /**
     * Constructs the create-child-account screen and wires all UI components.
     *
     * <p>The "Done" button and pressing Enter in any field trigger
     * {@link #createAccount()}. The back button and Escape key clear the form
     * and navigate back to {@link ParentalControlScreen}.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to
     *                      switch screens and access
     *                      {@link main.account.AccountManager}
     */
    public CreateChildAccountScreen(ScreenManager screenManager) {
        super("bg/generic-menu-bg.png");
        this.screenManager = screenManager;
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

        PixelLabel titleLabel = new PixelLabel("Create Account", 48f, new Color(255, 215, 0));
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

        PixelLabel confirmLabel = new PixelLabel("Confirm Password", 22f);
        confirmLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        confirmPasswordField = new StyledPasswordField(15);
        confirmPasswordField.setMaximumSize(new Dimension(300, 45));
        confirmPasswordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new PixelLabel(" ", 18f, new Color(255, 80, 80));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageButton backBtn = new ImageButton("back-button");
        backBtn.setMaximumSize(new Dimension(250, 55));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton doneBtn = new StyledButton("Done");
        doneBtn.setMaximumSize(new Dimension(250, 55));
        doneBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(backBtn);
        buttonRow.add(doneBtn);

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(userLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(usernameField);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(passLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(passwordField);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(confirmLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(confirmPasswordField);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(statusLabel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(buttonRow);

        add(contentPanel);

        doneBtn.addActionListener(e -> createAccount());

        backBtn.addActionListener(e -> {
            clearFields();
            screenManager.showScreen(ScreenManager.PARENTAL_CONTROL);
        });

        keyHandler = new MenuKeyHandler(Arrays.asList(usernameField, passwordField, confirmPasswordField, doneBtn, backBtn));
        keyHandler.install(this);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBack");
        getActionMap().put("goBack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                clearFields();
                screenManager.showScreen(ScreenManager.PARENTAL_CONTROL);
            }
        });
    }

    /**
     * Reads the form fields, validates their contents, and attempts to create
     * the new account via {@link main.account.AccountManager#createAccount(String, String)}.
     *
     * <p>Validation sequence:
     * <ol>
     *   <li>Checks that no field is blank; shows an error and returns early if so.</li>
     *   <li>Checks that the password and confirm-password values match; shows an
     *       error and returns early if they differ.</li>
     *   <li>Delegates to {@code AccountManager.createAccount()}; if it returns
     *       {@code false} (duplicate username) an error is shown.</li>
     * </ol>
     *
     * On success the form is cleared via {@link #clearFields()} and a
     * {@link JOptionPane} confirmation dialog is presented to the parent.
     */
    private void createAccount() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirm = new String(confirmPasswordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            setStatus("Please fill in all fields", false);
            return;
        }
        if (!password.equals(confirm)) {
            setStatus("Passwords do not match", false);
            return;
        }

        boolean created = screenManager.getAccountManager().createAccount(username, password);
        if (created) {
            clearFields();
            JOptionPane.showMessageDialog(this,
                "Account \"" + username + "\" has been created successfully!",
                "Account Created",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            setStatus("Username already exists", false);
        }
    }

    /**
     * Updates the inline status label with the given message.
     *
     * @param msg     the message text to display
     * @param success {@code true} to render the message in green (success),
     *                {@code false} to render it in red (error)
     */
    private void setStatus(String msg, boolean success) {
        statusLabel.setForeground(success ? new Color(0, 220, 0) : new Color(255, 80, 80));
        statusLabel.setText(msg);
    }

    /**
     * Clears all three input fields and resets the status label to a blank
     * placeholder, leaving the form ready for the next entry.
     */
    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        statusLabel.setText(" ");
    }

    /**
     * Called by {@link ScreenManager} each time this screen is made visible.
     *
     * <p>Clears all form fields via {@link #clearFields()} and resets keyboard
     * focus to the first focusable component via
     * {@link MenuKeyHandler#resetFocus()}, ensuring a fresh state on every visit.
     */
    @Override
    public void onScreenShown() {
        clearFields();
        keyHandler.resetFocus();
    }
}

package main.ui.screens;

import main.account.PlayerProfile;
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
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Two-card screen that allows a parent to reset any player's password.
 *
 * <p>Uses a {@link CardLayout} to present two sequential views:
 * <ol>
 *   <li><b>LIST card</b> — a scrollable list of all player accounts (from
 *       {@link main.account.AccountManager#getAllAccounts()}). Clicking a player
 *       records the selection and flips to the FORM card.</li>
 *   <li><b>FORM card</b> — two password fields (new password and confirm). On
 *       submission, validates the fields and calls
 *       {@link main.services.ParentalControlService#resetPassword(String, String)}
 *       to apply the change.</li>
 * </ol>
 *
 * <p>The Escape key navigates from the FORM card back to the LIST card, and
 * from the LIST card back to {@link ResetMenuScreen}.
 *
 * <p>This screen is registered in {@link main.ui.ScreenManager} under the key
 * {@code ScreenManager.RESET_PASSWORD_PARENTAL}. It is opened from
 * {@link ResetMenuScreen}.
 *
 * @author
 */
public class ResetPasswordParentalScreen extends BackgroundPanel implements Refreshable {

    /** The application-wide screen manager used to switch screens and access services. */
    private ScreenManager screenManager;

    /** Layout manager responsible for flipping between the player-list and form cards. */
    private CardLayout cardLayout;

    /** Container managed by {@link #cardLayout} holding both the LIST and FORM cards. */
    private JPanel cardPanel;

    // Player list view

    /** Container for the dynamically generated player buttons in the LIST card. */
    private JPanel listPanel;

    // Password form view

    /** Keyboard navigation handler; rebuilt when the player list is refreshed. */
    private MenuKeyHandler keyHandler;

    /** Username of the player selected in the LIST card; used by {@link #resetPassword()}. */
    private String selectedUsername;

    /** Title label on the FORM card, updated to include the selected player's name. */
    private PixelLabel formTitleLabel;

    /** Password field for the new password on the FORM card (input masked). */
    private StyledPasswordField newPasswordField;

    /** Password field for confirming the new password on the FORM card (input masked). */
    private StyledPasswordField confirmPasswordField;

    /** Label used to display inline success or error messages on the FORM card. */
    private PixelLabel statusLabel;

    /**
     * Constructs the reset-password screen, builds both CardLayout views, and
     * wires all action listeners.
     *
     * <p>The LIST card is populated dynamically each time the screen is shown
     * via {@link #rebuildPlayerList()}. The FORM card's "Done" button triggers
     * {@link #resetPassword()}. The back button on the FORM card flips back to
     * the LIST card. The Escape key handler checks which card is currently
     * visible and navigates accordingly.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to
     *                      switch screens and access
     *                      {@link main.account.AccountManager} and
     *                      {@link main.services.ParentalControlService}
     */
    public ResetPasswordParentalScreen(ScreenManager screenManager) {
        super("bg/generic-menu-bg.png");
        this.screenManager = screenManager;
        setLayout(new GridBagLayout());

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);

        // === Player List View ===
        JPanel listView = new JPanel(new GridBagLayout());
        listView.setOpaque(false);

        JPanel listContent = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        listContent.setLayout(new BoxLayout(listContent, BoxLayout.Y_AXIS));
        listContent.setBackground(new Color(0, 0, 0, 180));
        listContent.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80), 2),
            BorderFactory.createEmptyBorder(20, 40, 20, 40)
        ));
        listContent.setOpaque(false);

        PixelLabel listTitle = new PixelLabel("Reset Password", 48f, new Color(255, 215, 0));
        listTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        PixelLabel selectLabel = new PixelLabel("Select a player:", 22f, new Color(200, 200, 200));
        selectLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setMaximumSize(new Dimension(400, 350));
        scrollPane.setPreferredSize(new Dimension(400, 350));
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageButton listBackBtn = new ImageButton("back-button");
        listBackBtn.setMaximumSize(new Dimension(250, 55));
        listBackBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        listBackBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.RESET_MENU));

        listContent.add(listTitle);
        listContent.add(Box.createVerticalStrut(10));
        listContent.add(selectLabel);
        listContent.add(Box.createVerticalStrut(10));
        listContent.add(scrollPane);
        listContent.add(Box.createVerticalStrut(15));
        listContent.add(listBackBtn);

        listView.add(listContent);

        // === Password Form View ===
        JPanel formView = new JPanel(new GridBagLayout());
        formView.setOpaque(false);

        JPanel formContent = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        formContent.setLayout(new BoxLayout(formContent, BoxLayout.Y_AXIS));
        formContent.setBackground(new Color(0, 0, 0, 180));
        formContent.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80), 2),
            BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));
        formContent.setOpaque(false);

        formTitleLabel = new PixelLabel("Reset Password", 48f, new Color(255, 215, 0));
        formTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        PixelLabel newPassLabel = new PixelLabel("New Password", 22f);
        newPassLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        newPasswordField = new StyledPasswordField(15);
        newPasswordField.setMaximumSize(new Dimension(300, 45));
        newPasswordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        PixelLabel confirmLabel = new PixelLabel("Confirm Password", 22f);
        confirmLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        confirmPasswordField = new StyledPasswordField(15);
        confirmPasswordField.setMaximumSize(new Dimension(300, 45));
        confirmPasswordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new PixelLabel(" ", 18f, new Color(255, 80, 80));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageButton formBackBtn = new ImageButton("back-button");
        formBackBtn.setMaximumSize(new Dimension(250, 55));
        formBackBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton doneBtn = new StyledButton("Done");
        doneBtn.setMaximumSize(new Dimension(250, 55));
        doneBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(formBackBtn);
        buttonRow.add(doneBtn);

        formContent.add(formTitleLabel);
        formContent.add(Box.createVerticalStrut(20));
        formContent.add(newPassLabel);
        formContent.add(Box.createVerticalStrut(5));
        formContent.add(newPasswordField);
        formContent.add(Box.createVerticalStrut(15));
        formContent.add(confirmLabel);
        formContent.add(Box.createVerticalStrut(5));
        formContent.add(confirmPasswordField);
        formContent.add(Box.createVerticalStrut(10));
        formContent.add(statusLabel);
        formContent.add(Box.createVerticalStrut(15));
        formContent.add(buttonRow);

        formView.add(formContent);

        cardPanel.add(listView, "LIST");
        cardPanel.add(formView, "FORM");

        add(cardPanel);

        doneBtn.addActionListener(e -> resetPassword());
        formBackBtn.addActionListener(e -> cardLayout.show(cardPanel, "LIST"));

        // Escape goes back from form to list, or from list to reset menu
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBack");
        getActionMap().put("goBack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (formView.isShowing()) {
                    cardLayout.show(cardPanel, "LIST");
                } else {
                    screenManager.showScreen(ScreenManager.RESET_MENU);
                }
            }
        });

        keyHandler = new MenuKeyHandler(Arrays.asList(newPasswordField, confirmPasswordField, doneBtn, formBackBtn));
        keyHandler.install(this);
    }

    /**
     * Validates the password fields on the FORM card and, if valid, resets the
     * selected player's password.
     *
     * <p>Validation sequence:
     * <ol>
     *   <li>Both fields must be non-empty; otherwise an error message is shown.</li>
     *   <li>The two field values must match; otherwise an error message is shown.</li>
     * </ol>
     *
     * On success, calls
     * {@link main.services.ParentalControlService#resetPassword(String, String)}
     * with {@link #selectedUsername} and the new password, displays a green
     * confirmation message, and clears both fields.
     */
    private void resetPassword() {
        String newPass = new String(newPasswordField.getPassword()).trim();
        String confirm = new String(confirmPasswordField.getPassword()).trim();

        if (newPass.isEmpty() || confirm.isEmpty()) {
            setStatus("Please fill in all fields", false);
            return;
        }
        if (!newPass.equals(confirm)) {
            setStatus("Passwords do not match", false);
            return;
        }

        screenManager.getParentalControlService().resetPassword(selectedUsername, newPass);
        setStatus("Password reset for: " + selectedUsername, true);
        newPasswordField.setText("");
        confirmPasswordField.setText("");
    }

    /**
     * Updates the inline status label on the FORM card with the given message.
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
     * Called by {@link ScreenManager} each time this screen is made visible.
     *
     * <p>Shows the LIST card, clears the password fields and status label, and
     * calls {@link #rebuildPlayerList()} to refresh the player roster from the
     * current account data.
     */
    @Override
    public void onScreenShown() {
        cardLayout.show(cardPanel, "LIST");
        newPasswordField.setText("");
        confirmPasswordField.setText("");
        statusLabel.setText(" ");
        rebuildPlayerList();
    }

    /**
     * Clears and repopulates {@code listPanel} with one {@link StyledButton}
     * per account returned by
     * {@link main.account.AccountManager#getAllAccounts()}.
     *
     * <p>Each button's action listener stores the clicked username in
     * {@link #selectedUsername}, updates {@link #formTitleLabel}, clears the
     * password fields, and flips to the FORM card. After building the list the
     * {@link MenuKeyHandler} is reinstalled with the new button set.
     */
    private void rebuildPlayerList() {
        listPanel.removeAll();
        List<JComponent> navItems = new ArrayList<>();

        Map<String, PlayerProfile> accounts = screenManager.getAccountManager().getAllAccounts();
        for (String username : accounts.keySet()) {
            StyledButton playerBtn = new StyledButton(username, 350, 45);
            playerBtn.setMaximumSize(new Dimension(350, 45));
            playerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            playerBtn.addActionListener(e -> {
                selectedUsername = username;
                formTitleLabel.setText("Reset Password: " + username);
                statusLabel.setText(" ");
                newPasswordField.setText("");
                confirmPasswordField.setText("");
                cardLayout.show(cardPanel, "FORM");
                newPasswordField.requestFocusInWindow();
            });
            listPanel.add(playerBtn);
            listPanel.add(Box.createVerticalStrut(5));
            navItems.add(playerBtn);
        }

        listPanel.revalidate();
        listPanel.repaint();

        if (keyHandler != null) keyHandler.uninstall();
        keyHandler = new MenuKeyHandler(navItems);
        keyHandler.install(this);
    }
}

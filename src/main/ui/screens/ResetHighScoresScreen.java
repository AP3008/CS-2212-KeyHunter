package main.ui.screens;

import main.account.PlayerProfile;
import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.ImageButton;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;
import main.ui.components.StyledButton;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Parental controls screen that allows a parent to reset high scores for
 * individual players or for all players at once.
 *
 * <p>The screen has two reset mechanisms:
 * <ul>
 *   <li><b>Per-player reset</b> — a scrollable list of all accounts (from
 *       {@link main.account.AccountManager#getAllAccounts()}). Clicking a player
 *       shows a confirmation dialog and, on confirmation, calls
 *       {@link main.model.HighScoreTable#resetForPlayer(String)} followed by
 *       {@link main.services.PersistenceService#saveHighScores} to persist the
 *       change.</li>
 *   <li><b>Reset ALL button</b> — calls
 *       {@link main.services.ParentalControlService#resetHighScores()} to wipe
 *       the entire high-score table, then iterates over every account and calls
 *       {@link main.services.ParentalControlService#resetPlayerStats(String)} to
 *       also zero all player statistics. Results are persisted immediately.</li>
 * </ul>
 *
 * <p>This screen is registered in {@link main.ui.ScreenManager} under the key
 * {@code ScreenManager.RESET_HIGH_SCORES}. It is opened from
 * {@link ResetMenuScreen} and returns there via the back button or Escape.
 *
 * @author
 */
public class ResetHighScoresScreen extends BackgroundPanel implements Refreshable {

    /** The application-wide screen manager used to switch screens and access services. */
    private ScreenManager screenManager;

    /** Container for the dynamically generated per-player reset buttons. */
    private JPanel listPanel;

    /** Label used to display a success message after a reset operation. */
    private PixelLabel statusLabel;

    /** Keyboard navigation handler; rebuilt each time the player list is refreshed. */
    private MenuKeyHandler keyHandler;

    /**
     * Constructs the reset-high-scores screen, laying out the scrollable player
     * list, "Reset ALL" button, status label, and back button.
     *
     * <p>The player list is populated lazily when the screen becomes visible via
     * {@link #onScreenShown()}. The "Reset ALL" button triggers {@link #resetAll()}.
     * The back button and Escape key both navigate to {@link ResetMenuScreen}.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to
     *                      switch screens and access
     *                      {@link main.account.AccountManager},
     *                      {@link main.services.ParentalControlService},
     *                      {@link main.services.PersistenceService}, and
     *                      {@link main.model.HighScoreTable}
     */
    public ResetHighScoresScreen(ScreenManager screenManager) {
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
            BorderFactory.createEmptyBorder(20, 40, 20, 40)
        ));
        contentPanel.setOpaque(false);

        PixelLabel titleLabel = new PixelLabel("Reset High Scores", 48f, new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new PixelLabel(" ", 16f, new Color(0, 220, 0));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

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

        StyledButton resetAllBtn = new StyledButton("Reset ALL High Scores + Stats", 350, 50);
        resetAllBtn.setMaximumSize(new Dimension(350, 50));
        resetAllBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetAllBtn.addActionListener(e -> resetAll());

        ImageButton backBtn = new ImageButton("back-button");
        backBtn.setMaximumSize(new Dimension(250, 55));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.RESET_MENU));

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(statusLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(scrollPane);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(resetAllBtn);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(backBtn);

        add(contentPanel);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBack");
        getActionMap().put("goBack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                screenManager.showScreen(ScreenManager.RESET_MENU);
            }
        });
    }

    /**
     * Called by {@link ScreenManager} each time this screen is made visible.
     *
     * <p>Clears the status label and calls {@link #rebuildPlayerList()} to
     * regenerate the scrollable player list from the latest account data.
     */
    @Override
    public void onScreenShown() {
        statusLabel.setText(" ");
        rebuildPlayerList();
    }

    /**
     * Resets the high-score table and all player statistics for every account
     * after presenting a WARNING-level {@link JOptionPane} confirmation dialog.
     *
     * <p>If the parent confirms:
     * <ol>
     *   <li>Calls {@link main.services.ParentalControlService#resetHighScores()}
     *       to wipe the global high-score table.</li>
     *   <li>Persists the cleared table via
     *       {@link main.services.PersistenceService#saveHighScores}.</li>
     *   <li>Iterates over every account and calls
     *       {@link main.services.ParentalControlService#resetPlayerStats(String)}
     *       for each username.</li>
     * </ol>
     *
     * On completion, {@link #statusLabel} is updated with a green success message.
     */
    private void resetAll() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Reset ALL high scores AND all player stats? This cannot be undone.",
            "Confirm Reset All", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        // Reset entire high score table
        screenManager.getParentalControlService().resetHighScores();
        screenManager.getPersistence().saveHighScores(screenManager.getHighScoreTable());

        // Wipe every player's stats
        for (String username : screenManager.getAccountManager().getAllAccounts().keySet()) {
            screenManager.getParentalControlService().resetPlayerStats(username);
        }

        statusLabel.setForeground(new Color(0, 220, 0));
        statusLabel.setText("All high scores and stats have been reset.");
    }

    /**
     * Clears and repopulates {@code listPanel} with one {@link StyledButton}
     * per account returned by
     * {@link main.account.AccountManager#getAllAccounts()}.
     *
     * <p>Each button's action listener displays a {@link JOptionPane} YES/NO
     * confirmation dialog. If confirmed, it calls
     * {@link main.model.HighScoreTable#resetForPlayer(String)} for that username,
     * persists the change via {@link main.services.PersistenceService#saveHighScores},
     * and updates {@link #statusLabel} with a success message. After building the
     * list the {@link MenuKeyHandler} is reinstalled with the new button set.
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
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Reset high scores for " + username + "?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    screenManager.getHighScoreTable().resetForPlayer(username);
                    screenManager.getPersistence().saveHighScores(screenManager.getHighScoreTable());
                    statusLabel.setForeground(new Color(0, 220, 0));
                    statusLabel.setText("High scores reset for: " + username);
                }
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

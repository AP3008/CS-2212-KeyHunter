package main.ui.screens;

import main.account.PlayerProfile;
import main.account.PlayerStats;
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
 * Two-part parental stats viewer that lets a parent browse and inspect per-player
 * statistics for all registered accounts.
 *
 * <p>The screen is divided into two vertically stacked sections:
 * <ol>
 *   <li><b>Player list</b> — a scrollable set of buttons, one per account
 *       returned by {@link main.account.AccountManager#getAllAccounts()}.
 *       Clicking a button loads that player's stats into the stats section.</li>
 *   <li><b>Stats panel</b> — dynamically populated with the selected player's
 *       statistics retrieved via
 *       {@link main.services.ParentalControlService#viewPlayerStats(String)},
 *       mirroring the layout of {@link PlayerStatsScreen}.</li>
 * </ol>
 *
 * <p>Implements {@link main.ui.Refreshable} so that the player list is always
 * rebuilt from the current account data each time the screen is shown.
 *
 * <p>This screen is registered in {@link main.ui.ScreenManager} under the key
 * {@code ScreenManager.VIEW_PLAYER_STATS_PARENTAL}. It is opened from
 * {@link ParentalControlScreen} and returns there via the back button or Escape.
 *
 * @author
 */
public class ViewPlayerStatsParentalScreen extends BackgroundPanel implements Refreshable {

    /** The application-wide screen manager used to switch screens and access services. */
    private ScreenManager screenManager;

    /** Container for the dynamically generated per-player buttons in the scrollable list. */
    private JPanel listPanel;

    /** Container for the stat lines of the currently selected player. */
    private JPanel statsPanel;

    /** Keyboard navigation handler; rebuilt each time the player list is refreshed. */
    private MenuKeyHandler keyHandler;

    /**
     * Constructs the player stats viewer and lays out the scroll pane, stats
     * panel, and back button.
     *
     * <p>The player list and stats panel are populated lazily when the screen
     * becomes visible via {@link #onScreenShown()}. The back button and Escape
     * key both navigate to {@link ParentalControlScreen}.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to
     *                      switch screens and access
     *                      {@link main.account.AccountManager} and
     *                      {@link main.services.ParentalControlService}
     */
    public ViewPlayerStatsParentalScreen(ScreenManager screenManager) {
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

        PixelLabel titleLabel = new PixelLabel("Player Stats", 48f, new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setMaximumSize(new Dimension(400, 200));
        scrollPane.setPreferredSize(new Dimension(400, 200));
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);

        statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setOpaque(false);
        statsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageButton backBtn = new ImageButton("back-button");
        backBtn.setMaximumSize(new Dimension(250, 55));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.PARENTAL_CONTROL));

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(scrollPane);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(statsPanel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(backBtn);

        add(contentPanel);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBack");
        getActionMap().put("goBack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                screenManager.showScreen(ScreenManager.PARENTAL_CONTROL);
            }
        });
    }

    /**
     * Called by {@link ScreenManager} each time this screen is made visible.
     *
     * <p>Clears any previously displayed stats from {@code statsPanel} and
     * calls {@link #rebuildPlayerList()} to regenerate the scrollable player
     * list from the latest account data.
     */
    @Override
    public void onScreenShown() {
        statsPanel.removeAll();
        statsPanel.revalidate();
        statsPanel.repaint();
        rebuildPlayerList();
    }

    /**
     * Clears and repopulates {@code listPanel} with one {@link StyledButton}
     * per account returned by
     * {@link main.account.AccountManager#getAllAccounts()}.
     *
     * <p>Each button's action listener calls {@link #showStatsFor(String)} with
     * the corresponding username. After building the list, the
     * {@link MenuKeyHandler} is reinstalled with the new set of focusable
     * buttons so that keyboard navigation remains functional.
     */
    private void rebuildPlayerList() {
        listPanel.removeAll();
        List<JComponent> navItems = new ArrayList<>();

        Map<String, PlayerProfile> accounts = screenManager.getAccountManager().getAllAccounts();
        for (String username : accounts.keySet()) {
            StyledButton playerBtn = new StyledButton(username, 350, 45);
            playerBtn.setMaximumSize(new Dimension(350, 45));
            playerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            playerBtn.addActionListener(e -> showStatsFor(username));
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

    /**
     * Populates {@code statsPanel} with the statistics for the given player.
     *
     * <p>Retrieves a {@link main.account.PlayerStats} object via
     * {@link main.services.ParentalControlService#viewPlayerStats(String)}. If
     * the player is not found, a red error label is displayed. Otherwise,
     * individual stat lines are appended using {@link #addStatLine(String, float, Color)},
     * covering average/peak WPM, accuracy, word counts, session count, errors,
     * time played, and all high-score variants.
     *
     * @param username the username of the player whose stats should be displayed;
     *                 must correspond to an existing account
     */
    private void showStatsFor(String username) {
        statsPanel.removeAll();

        PlayerStats stats = screenManager.getParentalControlService().viewPlayerStats(username);
        if (stats == null) {
            PixelLabel notFound = new PixelLabel("Player not found", 18f, new Color(255, 80, 80));
            notFound.setAlignmentX(Component.CENTER_ALIGNMENT);
            statsPanel.add(notFound);
        } else {
            addStatLine("Player: " + username, 22f, new Color(255, 215, 0));
            addStatLine(String.format("Average WPM: %.1f", stats.getAverageWPM()), 18f, Color.WHITE);
            addStatLine(String.format("Peak WPM: %.1f", stats.getPeakWPM()), 18f, Color.WHITE);
            addStatLine(String.format("Accuracy: %.1f%%", stats.getOverallAccuracy()), 18f, Color.WHITE);
            addStatLine("Words Correct: " + stats.getTotalWordsCorrect(), 18f, Color.WHITE);
            addStatLine("Sessions: " + stats.getTotalSessions(), 18f, Color.WHITE);
            addStatLine("Total Errors: " + stats.getTotalErrors(), 18f, Color.WHITE);
            long totalMs = stats.getTotalTimePlayed();
            long totalSec = totalMs / 1000;
            long hours = totalSec / 3600;
            long mins = (totalSec % 3600) / 60;
            long secs = totalSec % 60;
            addStatLine(String.format("Time Played: %dh %dm %ds", hours, mins, secs), 18f, Color.WHITE);
            addStatLine("High Score: " + stats.getHighScore(), 18f, Color.WHITE);
            addStatLine("Normal High Score: " + stats.getHighScoreNormal(), 18f, Color.WHITE);
            addStatLine("Timed High Score: " + stats.getHighScoreTimed(), 18f, Color.WHITE);
            addStatLine("Endless High Score: " + stats.getHighScoreEndless(), 18f, Color.WHITE);
            addStatLine("Highest Level: " + stats.getHighestLevel(), 18f, Color.WHITE);
        }

        statsPanel.revalidate();
        statsPanel.repaint();
    }

    /**
     * Creates a {@link PixelLabel} with the given text, font size, and colour,
     * appends it to {@code statsPanel}, and adds a small vertical spacer beneath it.
     *
     * @param text  the stat text to display
     * @param size  the font size in points
     * @param color the foreground colour for the label
     */
    private void addStatLine(String text, float size, Color color) {
        PixelLabel label = new PixelLabel(text, size, color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsPanel.add(label);
        statsPanel.add(Box.createVerticalStrut(4));
    }
}

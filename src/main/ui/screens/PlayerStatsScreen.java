package main.ui.screens;

import main.account.PlayerProfile;
import main.account.PlayerStats;
import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.ImageButton;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.Arrays;

/**
 * A screen that presents a comprehensive statistical summary for the currently logged-in player.
 * <p>
 * All values are read from the player's {@link main.account.PlayerStats} object (obtained via
 * {@link main.account.PlayerProfile#getStats()}) each time the screen is shown. The following
 * metrics are displayed:
 * <ul>
 *   <li>Username</li>
 *   <li>Average WPM and Peak WPM</li>
 *   <li>Overall accuracy (percentage)</li>
 *   <li>Total words correct and total sessions</li>
 *   <li>Total errors</li>
 *   <li>Total time played (formatted as hours, minutes, seconds)</li>
 *   <li>Overall high score and per-mode high scores (Normal, Timed, Endless)</li>
 *   <li>Highest level reached in Normal mode</li>
 * </ul>
 * </p>
 * <p>
 * The Back button and the Escape key return to {@link PlayerScreen} ({@code ScreenManager.PLAYER}).
 * This screen is shown by {@link ScreenManager} from {@link PlayerScreen} when the Player Stats
 * button is pressed. It implements {@link main.ui.Refreshable} so stats are always up to date.
 * </p>
 *
 * @author
 */
public class PlayerStatsScreen extends BackgroundPanel implements Refreshable {

    /** Reference to the application-wide screen manager used to navigate and access account data. */
    private ScreenManager screenManager;

    /** Label displaying the logged-in player's username. */
    private PixelLabel usernameLabel;

    /** Label displaying the player's average words-per-minute across all sessions. */
    private PixelLabel avgWpmLabel;

    /** Label displaying the player's highest recorded words-per-minute in a single session. */
    private PixelLabel peakWpmLabel;

    /** Label displaying the player's overall typing accuracy as a percentage. */
    private PixelLabel accuracyLabel;

    /** Label displaying the cumulative number of words the player has typed correctly. */
    private PixelLabel wordsLabel;

    /** Label displaying the total number of game sessions the player has played. */
    private PixelLabel sessionsLabel;

    /** Label displaying the cumulative number of typing errors the player has made. */
    private PixelLabel errorsLabel;

    /** Label displaying the total time the player has spent playing, formatted as h m s. */
    private PixelLabel timePlayedLabel;

    /** Label displaying the player's overall (all-mode) high score. */
    private PixelLabel highScoreLabel;

    /** Label displaying the player's highest level reached in Normal mode. */
    private PixelLabel highestLevelLabel;

    /** Label displaying the player's highest score in Normal mode. */
    private PixelLabel highScoreNormalLabel;

    /** Label displaying the player's highest score in Timed mode. */
    private PixelLabel highScoreTimedLabel;

    /** Label displaying the player's highest score in Endless mode. */
    private PixelLabel highScoreEndlessLabel;

    /** Handles keyboard (arrow-key / Enter) navigation; only the Back button is navigable here. */
    private MenuKeyHandler keyHandler;

    /**
     * Constructs the player-stats screen. Creates all stat {@link main.ui.components.PixelLabel}
     * instances with placeholder text ("---"), lays them out in a vertically scrolling
     * semi-transparent content panel, and adds a Back button. Registers the Escape key to
     * return to {@link PlayerScreen}.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to switch screens
     *                      and to retrieve the current player's profile and stats
     */
    public PlayerStatsScreen(ScreenManager screenManager) {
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
            BorderFactory.createEmptyBorder(25, 50, 25, 50)
        ));
        contentPanel.setOpaque(false);

        PixelLabel titleLabel = new PixelLabel("Player Stats", 48f, new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameLabel = new PixelLabel("Player: ---", 28f);
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        avgWpmLabel = new PixelLabel("Average WPM: ---", 24f);
        avgWpmLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        peakWpmLabel = new PixelLabel("Peak WPM: ---", 24f);
        peakWpmLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        accuracyLabel = new PixelLabel("Accuracy: ---", 24f);
        accuracyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        wordsLabel = new PixelLabel("Words Correct: ---", 24f);
        wordsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        sessionsLabel = new PixelLabel("Sessions: ---", 24f);
        sessionsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        errorsLabel = new PixelLabel("Total Errors: ---", 24f);
        errorsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        timePlayedLabel = new PixelLabel("Time Played: ---", 24f);
        timePlayedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        highScoreLabel = new PixelLabel("High Score: ---", 24f);
        highScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        highScoreNormalLabel = new PixelLabel("Normal High Score: ---", 24f);
        highScoreNormalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        highScoreTimedLabel = new PixelLabel("Timed High Score: ---", 24f);
        highScoreTimedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        highScoreEndlessLabel = new PixelLabel("Endless High Score: ---", 24f);
        highScoreEndlessLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        highestLevelLabel = new PixelLabel("Highest Level: ---", 24f);
        highestLevelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageButton backBtn = new ImageButton("back-button");
        backBtn.setMaximumSize(new Dimension(250, 55));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.PLAYER));

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(25));
        contentPanel.add(usernameLabel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(avgWpmLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(peakWpmLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(accuracyLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(wordsLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(sessionsLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(errorsLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(timePlayedLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(highScoreLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(highScoreNormalLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(highScoreTimedLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(highScoreEndlessLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(highestLevelLabel);
        contentPanel.add(Box.createVerticalStrut(25));
        contentPanel.add(backBtn);

        add(contentPanel);

        keyHandler = new MenuKeyHandler(Arrays.asList(backBtn));
        keyHandler.install(this);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBack");
        getActionMap().put("goBack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                screenManager.showScreen(ScreenManager.PLAYER);
            }
        });
    }

    /**
     * Called by {@link ScreenManager} each time this screen becomes visible. Retrieves the
     * current {@link main.account.PlayerProfile} from {@link main.account.AccountManager} and
     * populates every stat label with the latest values from
     * {@link main.account.PlayerStats}. Total time played is converted from milliseconds to a
     * human-readable hours/minutes/seconds string. Resets keyboard focus via
     * {@link MenuKeyHandler#resetFocus()}.
     */
    @Override
    public void onScreenShown() {
        PlayerProfile player = screenManager.getAccountManager().getCurrentPlayer();
        if (player != null) {
            PlayerStats stats = player.getStats();
            usernameLabel.setText("Player: " + player.getUsername());
            avgWpmLabel.setText(String.format("Average WPM: %.1f", stats.getAverageWPM()));
            peakWpmLabel.setText(String.format("Peak WPM: %.1f", stats.getPeakWPM()));
            accuracyLabel.setText(String.format("Accuracy: %.1f%%", stats.getOverallAccuracy()));
            wordsLabel.setText("Words Correct: " + stats.getTotalWordsCorrect());
            sessionsLabel.setText("Sessions: " + stats.getTotalSessions());
            errorsLabel.setText("Total Errors: " + stats.getTotalErrors());
            long totalMs = stats.getTotalTimePlayed();
            long totalSec = totalMs / 1000;
            long hours = totalSec / 3600;
            long mins = (totalSec % 3600) / 60;
            long secs = totalSec % 60;
            timePlayedLabel.setText(String.format("Time Played: %dh %dm %ds", hours, mins, secs));
            highScoreLabel.setText("High Score: " + stats.getHighScore());
            highScoreNormalLabel.setText("Normal High Score: " + stats.getHighScoreNormal());
            highScoreTimedLabel.setText("Timed High Score: " + stats.getHighScoreTimed());
            highScoreEndlessLabel.setText("Endless High Score: " + stats.getHighScoreEndless());
            highestLevelLabel.setText("Highest Level: " + stats.getHighestLevel());
        }
        keyHandler.resetFocus();
    }
}

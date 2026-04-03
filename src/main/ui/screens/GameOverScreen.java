package main.ui.screens;

import main.engine.RunResult;
import main.modes.ModeType;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;
import main.ui.components.StyledButton;

import javax.swing.*;
import java.awt.*;

/**
 * Full-screen result panel shown after a game session ends due to the player running out
 * of lives or the session timer expiring in Normal or Endless mode.
 *
 * <p>GameOverScreen extends {@link main.ui.components.BackgroundPanel} and is navigated
 * to by {@link main.ui.ScreenManager#showGameOver(RunResult)}. It receives a
 * {@link main.engine.RunResult} snapshot through {@link #setResult(RunResult)} and
 * renders the following statistics:
 * <ul>
 *   <li>Score (gold)</li>
 *   <li>WPM, Accuracy, Errors, Duration, Level</li>
 * </ul>
 *
 * <p>Two action buttons are provided:
 * <ul>
 *   <li><b>Play Again</b> – restarts the same {@link main.modes.ModeType} via
 *       {@link main.ui.ScreenManager#startGame(ModeType, int)}. For Normal mode the
 *       level reached is used; for other modes level 1 is used.</li>
 *   <li><b>Back to Menu</b> – returns to the player selection screen via
 *       {@link main.ui.ScreenManager#showScreen(String)} with
 *       {@link main.ui.ScreenManager#PLAYER}.</li>
 * </ul>
 *
 * <p>Keyboard navigation between buttons is managed by a {@link main.ui.components.MenuKeyHandler}
 * that is rebuilt each time {@link #setResult(RunResult)} is called.
 *
 * <p>This screen is <em>not</em> shown for Timed mode sessions; those route to
 * {@link LevelCompleteScreen} instead.
 *
 * @author
 */
public class GameOverScreen extends BackgroundPanel {

    /** Screen coordinator; used to restart the game or return to the player screen. */
    private ScreenManager screenManager;

    /** Pixel-font label displaying the final score. */
    private PixelLabel scoreLabel;

    /** Pixel-font label displaying words per minute. */
    private PixelLabel wpmLabel;

    /** Pixel-font label displaying typing accuracy as a percentage. */
    private PixelLabel accuracyLabel;

    /** Pixel-font label displaying the total number of typing errors. */
    private PixelLabel errorsLabel;

    /** Pixel-font label displaying the session duration in seconds. */
    private PixelLabel durationLabel;

    /** Pixel-font label displaying the level reached during the session. */
    private PixelLabel levelLabel;

    /** Button that restarts the same mode and level. */
    private StyledButton playAgainBtn;

    /** Button that returns the player to the player/menu screen. */
    private StyledButton menuBtn;

    /** The most recently set run result; used by Play Again to determine mode and level. */
    private RunResult result;

    /** Keyboard navigator rebuilt each time a new result is set. */
    private MenuKeyHandler keyHandler;

    /**
     * Constructs a GameOverScreen with static layout.
     *
     * <p>Builds the content panel (centred via {@link GridBagLayout}) containing the
     * "GAME OVER" title, all six statistic labels, and the two action buttons. Button
     * listeners are registered once; the statistic labels are updated later via
     * {@link #setResult(RunResult)}.
     *
     * @param screenManager the application's {@link main.ui.ScreenManager}, used to
     *                      restart a game or navigate to another screen
     */
    public GameOverScreen(ScreenManager screenManager) {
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

        PixelLabel titleLabel = new PixelLabel("GAME OVER", 52f, new Color(255, 60, 60));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        scoreLabel = new PixelLabel("Score: 0", 30f, new Color(255, 215, 0));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        wpmLabel = new PixelLabel("WPM: 0", 24f);
        wpmLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        accuracyLabel = new PixelLabel("Accuracy: 0%", 24f);
        accuracyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        errorsLabel = new PixelLabel("Errors: 0", 24f);
        errorsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        durationLabel = new PixelLabel("Duration: 0s", 24f);
        durationLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        levelLabel = new PixelLabel("Level: 1", 24f);
        levelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        playAgainBtn = new StyledButton("Play Again");
        playAgainBtn.setMaximumSize(new Dimension(250, 55));
        playAgainBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        menuBtn = new StyledButton("Back to Menu");
        menuBtn.setMaximumSize(new Dimension(250, 55));
        menuBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(scoreLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(wpmLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(accuracyLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(errorsLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(durationLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(levelLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(playAgainBtn);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(menuBtn);

        add(contentPanel);

        playAgainBtn.addActionListener(e -> {
            if (result != null) {
                ModeType mode = result.getMode();
                int level = (mode == ModeType.NORMAL) ? result.getLevelReached() : 1;
                screenManager.startGame(mode, level);
            }
        });

        menuBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.PLAYER));
    }

    /**
     * Populates all statistic labels with data from the completed session.
     *
     * <p>Updates score, WPM, accuracy, errors, duration, and level labels from the
     * supplied {@link RunResult}. Also rebuilds the {@link main.ui.components.MenuKeyHandler}
     * so keyboard navigation works correctly if this screen is reused across multiple sessions.
     *
     * <p>Called by {@link main.ui.ScreenManager#showGameOver(RunResult)} immediately
     * before making this screen visible.
     *
     * @param result the {@link RunResult} produced by {@link main.engine.GameEngine#endSession()}
     *               containing score, WPM, accuracy, error count, duration, and level reached
     */
    public void setResult(RunResult result) {
        this.result = result;
        scoreLabel.setText("Score: " + result.getScore());
        wpmLabel.setText(String.format("WPM: %.1f", result.getWpm()));
        accuracyLabel.setText(String.format("Accuracy: %.1f%%", result.getAccuracyPercent()));
        errorsLabel.setText("Errors: " + result.getErrors());

        int seconds = result.getDurationInSeconds();
        durationLabel.setText(String.format("Duration: %ds", seconds));
        levelLabel.setText("Level: " + result.getLevelReached());

        // Rebuild key handler for visible buttons
        java.util.List<JComponent> navs = new java.util.ArrayList<>();
        navs.add(playAgainBtn);
        navs.add(menuBtn);
        if (keyHandler != null) keyHandler.uninstall();
        keyHandler = new MenuKeyHandler(navs);
        keyHandler.install(this);
    }
}

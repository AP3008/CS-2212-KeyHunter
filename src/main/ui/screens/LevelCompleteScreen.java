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
import java.util.Arrays;

/**
 * Full-screen result panel shown after a Timed-mode session ends.
 *
 * <p>LevelCompleteScreen extends {@link main.ui.components.BackgroundPanel} and is
 * navigated to by {@link main.ui.ScreenManager#showLevelComplete(RunResult)}.
 * It receives a {@link main.engine.RunResult} through {@link #setResult(RunResult)} and
 * displays the following statistics:
 * <ul>
 *   <li>Score (gold)</li>
 *   <li>WPM, Accuracy, Errors, Duration</li>
 * </ul>
 *
 * <p>Two action buttons are provided:
 * <ul>
 *   <li><b>Restart Level</b> – starts a new {@link main.modes.ModeType#TIMED} session
 *       at level 1 via {@link main.ui.ScreenManager#startGame(ModeType, int)}.</li>
 *   <li><b>Quit</b> – returns to the player selection screen via
 *       {@link main.ui.ScreenManager#showScreen(String)} with
 *       {@link main.ui.ScreenManager#PLAYER}.</li>
 * </ul>
 *
 * <p>Keyboard navigation between buttons is managed by a
 * {@link main.ui.components.MenuKeyHandler} installed at construction time.
 *
 * <p>This screen is shown only for {@link main.modes.ModeType#TIMED} sessions.
 * Normal-mode session endings route to {@link GameOverScreen} or
 * {@link CongratulationsScreen}.
 *
 * @author
 */
public class LevelCompleteScreen extends BackgroundPanel {

    /** Screen coordinator; used to restart the timed level or return to the player screen. */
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

    /** Keyboard navigator between the Restart Level and Quit buttons. */
    private MenuKeyHandler keyHandler;

    /**
     * Constructs a LevelCompleteScreen with a static layout.
     *
     * <p>Builds the centred content panel containing the "LEVEL COMPLETE!" title,
     * the five statistic labels, and the two action buttons. Button listeners are
     * registered once; statistic labels are populated later via {@link #setResult(RunResult)}.
     *
     * @param screenManager the application's {@link main.ui.ScreenManager}, used to
     *                      restart the timed mode or navigate to another screen
     */
    public LevelCompleteScreen(ScreenManager screenManager) {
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

        PixelLabel titleLabel = new PixelLabel("LEVEL COMPLETE!", 52f, new Color(0, 220, 0));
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

        StyledButton restartBtn = new StyledButton("Restart Level");
        restartBtn.setMaximumSize(new Dimension(250, 55));
        restartBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton quitBtn = new StyledButton("Quit");
        quitBtn.setMaximumSize(new Dimension(250, 55));
        quitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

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
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(restartBtn);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(quitBtn);

        add(contentPanel);

        restartBtn.addActionListener(e -> screenManager.startGame(ModeType.TIMED, 1));
        quitBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.PLAYER));

        keyHandler = new MenuKeyHandler(Arrays.asList(restartBtn, quitBtn));
        keyHandler.install(this);
    }

    /**
     * Populates all statistic labels with data from the completed timed session.
     *
     * <p>Updates score, WPM, accuracy, errors, and duration labels from the supplied
     * {@link RunResult}.
     *
     * <p>Called by {@link main.ui.ScreenManager#showLevelComplete(RunResult)} immediately
     * before making this screen visible.
     *
     * @param result the {@link RunResult} produced by {@link main.engine.GameEngine#endSession()}
     *               containing score, WPM, accuracy, error count, and session duration
     */
    public void setResult(RunResult result) {
        scoreLabel.setText("Score: " + result.getScore());
        wpmLabel.setText(String.format("WPM: %.1f", result.getWpm()));
        accuracyLabel.setText(String.format("Accuracy: %.1f%%", result.getAccuracyPercent()));
        errorsLabel.setText("Errors: " + result.getErrors());
        int seconds = result.getDurationInSeconds();
        durationLabel.setText(String.format("Duration: %ds", seconds));
    }
}

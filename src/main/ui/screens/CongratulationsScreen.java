package main.ui.screens;

import main.engine.RunResult;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;
import main.ui.components.StyledButton;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

/**
 * Full-screen congratulations panel shown after the player completes all 10 Normal-mode levels.
 *
 * <p>CongratulationsScreen extends {@link main.ui.components.BackgroundPanel} and is
 * navigated to by {@link main.ui.ScreenManager#showCongratulations(RunResult)}. It receives
 * a final {@link main.engine.RunResult} through {@link #setResult(RunResult)} and displays:
 * <ul>
 *   <li>A gold "CONGRATULATIONS!" title.</li>
 *   <li>Score (gold), WPM, Accuracy, Errors, Duration, Level.</li>
 * </ul>
 *
 * <p>A single action button is provided:
 * <ul>
 *   <li><b>Quit</b> – returns to the player selection screen via
 *       {@link main.ui.ScreenManager#showScreen(String)} with
 *       {@link main.ui.ScreenManager#PLAYER}.</li>
 * </ul>
 *
 * <p>Keyboard navigation for the single button is managed by a
 * {@link main.ui.components.MenuKeyHandler} installed at construction time.
 *
 * <p>This screen is shown only when {@link GameScreen} detects that Normal-mode level 10
 * has been cleared (i.e., {@link main.engine.GameSession#getLevel()} advances past 10).
 * All other end-of-session states route to {@link GameOverScreen} or
 * {@link LevelCompleteScreen}.
 *
 * @author
 */
public class CongratulationsScreen extends BackgroundPanel {

    /** Pixel-font label displaying the final score in gold. */
    private PixelLabel scoreLabel;

    /** Pixel-font label displaying words per minute. */
    private PixelLabel wpmLabel;

    /** Pixel-font label displaying typing accuracy as a percentage. */
    private PixelLabel accuracyLabel;

    /** Pixel-font label displaying the total number of typing errors. */
    private PixelLabel errorsLabel;

    /** Pixel-font label displaying the total session duration in seconds. */
    private PixelLabel durationLabel;

    /** Pixel-font label displaying the level reached (always 10 for this screen). */
    private PixelLabel levelLabel;

    /** Keyboard navigator for the single Quit button. */
    private MenuKeyHandler keyHandler;

    /**
     * Constructs a CongratulationsScreen with a static layout.
     *
     * <p>Builds the centred content panel containing the gold "CONGRATULATIONS!" title,
     * all six statistic labels, and the Quit button. The Quit button listener navigates
     * to the player screen via {@code screenManager}. Statistic labels are populated later
     * via {@link #setResult(RunResult)}.
     *
     * @param screenManager the application's {@link main.ui.ScreenManager}, used to
     *                      navigate back to the player selection screen when Quit is pressed
     */
    public CongratulationsScreen(ScreenManager screenManager) {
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
            BorderFactory.createEmptyBorder(25, 50, 25, 50)
        ));
        contentPanel.setOpaque(false);

        PixelLabel titleLabel = new PixelLabel("CONGRATULATIONS!", 52f, new Color(255, 215, 0));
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

        levelLabel = new PixelLabel("Level: 10", 24f);
        levelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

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
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(levelLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(quitBtn);

        add(contentPanel);

        quitBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.PLAYER));

        keyHandler = new MenuKeyHandler(Arrays.asList(quitBtn));
        keyHandler.install(this);
    }

    /**
     * Populates all statistic labels with data from the completed Normal-mode run.
     *
     * <p>Updates score, WPM, accuracy, errors, duration, and level-reached labels from
     * the supplied {@link RunResult}.
     *
     * <p>Called by {@link main.ui.ScreenManager#showCongratulations(RunResult)} immediately
     * before making this screen visible.
     *
     * @param result the {@link RunResult} produced by {@link main.engine.GameEngine#endSession()}
     *               after level 10 is completed, containing final score, WPM, accuracy,
     *               error count, duration, and level reached
     */
    public void setResult(RunResult result) {
        scoreLabel.setText("Score: " + result.getScore());
        wpmLabel.setText(String.format("WPM: %.1f", result.getWpm()));
        accuracyLabel.setText(String.format("Accuracy: %.1f%%", result.getAccuracyPercent()));
        errorsLabel.setText("Errors: " + result.getErrors());
        int seconds = result.getDurationInSeconds();
        durationLabel.setText(String.format("Duration: %ds", seconds));
        levelLabel.setText("Level: " + result.getLevelReached());
    }
}

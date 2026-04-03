package main.ui.screens;

import main.ui.ScreenManager;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;
import main.ui.components.StyledButton;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

/**
 * Overlay displayed within {@link GameScreen} when the player completes a Normal-mode level.
 *
 * <p>LevelPassedOverlay is a non-opaque {@link JPanel} that floats centred over the gameplay
 * panel (positioned by {@link GameScreen}'s resize listener). It is made visible by
 * {@link GameScreen#showLevelPassed()} and hidden by {@link GameScreen#resumeFromLevelPassed()}.
 *
 * <p>The overlay contains:
 * <ul>
 *   <li>A "Level Passed!" pixel-font title in green.</li>
 *   <li><b>Next Level</b> – calls {@link GameScreen#resumeFromLevelPassed()} to reset
 *       per-level counters and continue to the next Normal-mode level.</li>
 *   <li><b>Save</b> – calls {@link main.account.AccountManager#saveAll()} to persist
 *       progress without leaving the screen.</li>
 *   <li><b>Quit</b> – saves all accounts and then calls {@link GameScreen#exitToMenu()}.</li>
 * </ul>
 *
 * <p>This overlay is shown only for Normal-mode levels 1–9; level 10 completion routes
 * directly to {@link CongratulationsScreen} via {@link main.ui.ScreenManager}.
 * Keyboard navigation between buttons is managed by a {@link main.ui.components.MenuKeyHandler}.
 *
 * @author
 */
public class LevelPassedOverlay extends JPanel {

    /** Keyboard navigator that moves focus between Next Level, Save, and Quit buttons. */
    private MenuKeyHandler keyHandler;

    /**
     * Constructs a LevelPassedOverlay bound to the given {@link GameScreen}.
     *
     * <p>Lays out the title label and three action buttons in a vertical {@link BoxLayout}.
     * Attaches action listeners that delegate to {@code gameScreen} or the account manager
     * as appropriate. Installs a {@link main.ui.components.MenuKeyHandler} for
     * keyboard navigation.
     *
     * @param gameScreen the parent {@link GameScreen} that owns and displays this overlay;
     *                   used to call {@link GameScreen#resumeFromLevelPassed()},
     *                   {@link GameScreen#exitToMenu()}, and
     *                   {@link GameScreen#getScreenManager()}
     */
    public LevelPassedOverlay(GameScreen gameScreen) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        ScreenManager sm = gameScreen.getScreenManager();

        PixelLabel titleLabel = new PixelLabel("Level Passed!", 48f, new Color(0, 220, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton nextLevelBtn = new StyledButton("Next Level", 200, 50);
        nextLevelBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        nextLevelBtn.setMaximumSize(new Dimension(200, 50));

        StyledButton saveBtn = new StyledButton("Save", 200, 50);
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveBtn.setMaximumSize(new Dimension(200, 50));

        StyledButton quitBtn = new StyledButton("Quit", 200, 50);
        quitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        quitBtn.setMaximumSize(new Dimension(200, 50));

        add(Box.createVerticalStrut(10));
        add(titleLabel);
        add(Box.createVerticalStrut(15));
        add(nextLevelBtn);
        add(Box.createVerticalStrut(8));
        add(saveBtn);
        add(Box.createVerticalStrut(8));
        add(quitBtn);

        nextLevelBtn.addActionListener(e -> gameScreen.resumeFromLevelPassed());

        saveBtn.addActionListener(e -> sm.getAccountManager().saveAll());

        quitBtn.addActionListener(e -> {
            sm.getAccountManager().saveAll();
            gameScreen.exitToMenu();
        });

        keyHandler = new MenuKeyHandler(Arrays.asList(nextLevelBtn, saveBtn, quitBtn));
        keyHandler.install(this);
    }

    /**
     * Paints the semi-transparent rounded background of the overlay.
     *
     * <p>Fills the component bounds with a semi-opaque black rounded rectangle, then
     * draws a 2 px grey border around it before delegating to {@code super.paintComponent}
     * so that child components (title label and buttons) render on top.
     *
     * @param g the {@link Graphics} context provided by Swing
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        g2.setColor(new Color(80, 80, 80));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 20, 20);
        super.paintComponent(g);
    }
}

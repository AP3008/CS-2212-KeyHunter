package main.ui.screens;

import main.account.PlayerProfile;
import main.ui.ScreenManager;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;
import main.ui.components.StyledButton;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

/**
 * Semi-transparent overlay displayed inside {@link GameScreen} when the game is paused.
 *
 * <p>PauseOverlay is a non-opaque {@link JPanel} positioned and sized by
 * {@link GameScreen}'s {@link java.awt.event.ComponentAdapter} so it floats centred over
 * the gameplay panel. It is shown/hidden via {@link GameScreen#togglePause()} and
 * {@link GameScreen#resumeGame()}.
 *
 * <p>The overlay contains:
 * <ul>
 *   <li>A "PAUSED" pixel-font title.</li>
 *   <li><b>Resume</b> – calls {@link GameScreen#resumeGame()} to continue play.</li>
 *   <li><b>Save</b> – calls {@link main.engine.GameEngine#saveProgress()} to persist
 *       the current session state.</li>
 *   <li><b>Quit</b> – calls {@link GameScreen#exitToMenu()} to end the session and
 *       return to the player screen.</li>
 *   <li>An embedded {@link SettingsPanel} for live volume/music/SFX adjustment.</li>
 * </ul>
 *
 * <p>Keyboard navigation between buttons is managed by a {@link main.ui.components.MenuKeyHandler}.
 * The overlay paints a rounded, semi-transparent dark background with a grey border.
 *
 * @author
 */
public class PauseOverlay extends JPanel {

    /** Keyboard navigator that moves focus between Resume, Save, and Quit buttons. */
    private MenuKeyHandler keyHandler;

    /** Embedded audio-settings panel; refreshed with the current player on each pause. */
    private SettingsPanel settingsPanel;

    /** Reference to the application's screen coordinator, used to reach engine and managers. */
    private ScreenManager sm;

    /**
     * Constructs a PauseOverlay bound to the given {@link GameScreen}.
     *
     * <p>Lays out the title label, the three action buttons, and the embedded
     * {@link SettingsPanel} in a vertical {@link BoxLayout}. Attaches action listeners
     * so each button delegates to the appropriate method on {@code gameScreen} or the
     * engine/account manager. Installs a {@link main.ui.components.MenuKeyHandler} for
     * keyboard navigation.
     *
     * @param gameScreen the parent {@link GameScreen} that owns and displays this overlay;
     *                   used to call {@link GameScreen#resumeGame()},
     *                   {@link GameScreen#exitToMenu()}, and
     *                   {@link GameScreen#getScreenManager()}
     */
    public PauseOverlay(GameScreen gameScreen) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        sm = gameScreen.getScreenManager();

        PixelLabel pauseLabel = new PixelLabel("PAUSED", 48f, new Color(255, 215, 0));
        pauseLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton resumeBtn = new StyledButton("Resume", 200, 50);
        resumeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        resumeBtn.setMaximumSize(new Dimension(200, 50));

        StyledButton saveBtn = new StyledButton("Save", 200, 50);
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveBtn.setMaximumSize(new Dimension(200, 50));

        StyledButton quitBtn = new StyledButton("Quit", 200, 50);
        quitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        quitBtn.setMaximumSize(new Dimension(200, 50));

        PlayerProfile player = sm.getAccountManager().getCurrentPlayer();
        settingsPanel = new SettingsPanel(sm.getSoundManager(), player,
                () -> sm.getAccountManager().saveAll());
        settingsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        settingsPanel.setMaximumSize(new Dimension(250, 180));

        add(Box.createVerticalStrut(10));
        add(pauseLabel);
        add(Box.createVerticalStrut(15));
        add(resumeBtn);
        add(Box.createVerticalStrut(8));
        add(saveBtn);
        add(Box.createVerticalStrut(8));
        add(quitBtn);
        add(Box.createVerticalStrut(15));
        add(settingsPanel);

        resumeBtn.addActionListener(e -> gameScreen.resumeGame());
        saveBtn.addActionListener(e -> sm.getGameEngine().saveProgress());
        quitBtn.addActionListener(e -> gameScreen.exitToMenu());

        keyHandler = new MenuKeyHandler(Arrays.asList(resumeBtn, saveBtn, quitBtn));
        keyHandler.install(this);
    }

    /**
     * Synchronises the embedded {@link SettingsPanel} with the currently logged-in player.
     *
     * <p>Delegates to {@link SettingsPanel#refresh(main.account.PlayerProfile)}, passing
     * the player returned by {@link main.account.AccountManager#getCurrentPlayer()}.
     * Should be called each time the overlay becomes visible so the controls reflect the
     * most recent saved settings.
     *
     * <p>Called by {@link GameScreen#togglePause()} just before making the overlay visible.
     */
    public void refresh() {
        settingsPanel.refresh(sm.getAccountManager().getCurrentPlayer());
    }

    /**
     * Paints the semi-transparent rounded background of the overlay.
     *
     * <p>Fills the component bounds with a semi-opaque black rounded rectangle, then
     * draws a 2 px grey border around it before delegating to {@code super.paintComponent}
     * so that child components (buttons, labels, settings panel) are rendered on top.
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

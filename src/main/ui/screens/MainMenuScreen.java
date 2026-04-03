package main.ui.screens;

import main.account.PlayerProfile;
import main.ui.AssetLoader;
import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.ImageButton;
import main.ui.components.MenuKeyHandler;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.swing.*;

/**
 * The main menu screen shown when the application first launches and after a player logs out.
 * <p>
 * Displays five navigation buttons (Login, Tutorial, High Scores, Parental Controls, Exit)
 * and a music-toggle icon in the bottom-right corner. Button positions are computed as ratios
 * of the panel's current width and height so they scale correctly on resize. Keyboard
 * navigation is provided by {@link MenuKeyHandler}. This screen is managed and displayed
 * by {@link ScreenManager}, which also returns to it after {@code ScreenManager.logout()}.
 * </p>
 * <p>
 * Navigation targets:
 * <ul>
 *   <li>Login button -&gt; {@link LoginScreen} ({@code ScreenManager.LOGIN})</li>
 *   <li>Tutorial button -&gt; {@link TutorialScreen} ({@code ScreenManager.TUTORIAL})</li>
 *   <li>High Scores button -&gt; {@link HighScoreScreen} ({@code ScreenManager.HIGH_SCORES})</li>
 *   <li>Parental Controls button -&gt; {@code ParentalPinScreen} ({@code ScreenManager.PARENTAL_PIN})</li>
 *   <li>Exit button -&gt; {@code System.exit(0)}</li>
 * </ul>
 * </p>
 *
 * @author
 */
public class MainMenuScreen extends BackgroundPanel implements Refreshable {

    /** Reference to the application-wide screen manager used to navigate between screens. */
    private ScreenManager screenManager;

    /** Handles keyboard (arrow-key / Enter) navigation among the menu buttons. */
    private MenuKeyHandler keyHandler;

    /** Horizontal position of the button column expressed as a fraction of the panel width. */
    private static final double BTN_X_RATIO = 700.0 / 1024;

    /** Vertical position of the first button expressed as a fraction of the panel height. */
    private static final double BTN_Y_START_RATIO = 280.0 / 768;

    /** Button width expressed as a fraction of the panel width. */
    private static final double BTN_W_RATIO = 250.0 / 1024;

    /** Button height expressed as a fraction of the panel height. */
    private static final double BTN_H_RATIO = 55.0 / 768;

    /** Vertical gap between consecutive buttons expressed as a fraction of the panel height. */
    private static final double BTN_GAP_RATIO = 70.0 / 768;

    /** Horizontal position of the music-toggle icon expressed as a fraction of the panel width. */
    private static final double ICON_X_RATIO = 935.0 / 1024;

    /** Vertical position of the music-toggle icon expressed as a fraction of the panel height. */
    private static final double ICON_Y_RATIO = 700.0 / 768;

    /** Pixel size (width and height) used when scaling the music-toggle icon. */
    private static final int ICON_SIZE = 50;

    /** Ordered array of all navigation buttons, used for layout iteration. */
    private JComponent[] buttons;

    /** Clickable label that displays the current music on/off icon. */
    private JLabel musicToggle;

    /** Icon displayed on the music toggle when music is enabled. */
    private ImageIcon iconOn;

    /** Icon displayed on the music toggle when music is disabled. */
    private ImageIcon iconOff;

    /** Tracks whether background music is currently enabled. */
    private boolean musicOn = true;

    /**
     * Constructs the main menu screen, initialises all navigation buttons, attaches action
     * listeners, sets up keyboard navigation via {@link MenuKeyHandler}, loads music-toggle
     * icons, and registers a {@link java.awt.event.ComponentListener} to reposition elements
     * whenever the panel is resized.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to switch screens
     *                      and access the sound and account subsystems
     */
    public MainMenuScreen(ScreenManager screenManager) {
        super("bg/home-screen-bg.png");
        this.screenManager = screenManager;
        setLayout(null);

        ImageButton loginBtn = new ImageButton("login-button");
        ImageButton tutorialBtn = new ImageButton("tutorial-button");
        ImageButton highScoresBtn = new ImageButton("high-scores-button");
        ImageButton parentalBtn = new ImageButton("parental-control-button");
        ImageButton exitBtn = new ImageButton("exit-button");

        buttons = new JComponent[]{loginBtn, tutorialBtn, highScoresBtn, parentalBtn, exitBtn};

        add(loginBtn);
        add(tutorialBtn);
        add(highScoresBtn);
        add(parentalBtn);
        add(exitBtn);

        loginBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.LOGIN));
        tutorialBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.TUTORIAL));
        highScoresBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.HIGH_SCORES));
        parentalBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.PARENTAL_PIN));
        exitBtn.addActionListener(e -> System.exit(0));

        keyHandler = new MenuKeyHandler(Arrays.asList(loginBtn, tutorialBtn, highScoresBtn, parentalBtn, exitBtn));
        keyHandler.install(this);

        BufferedImage imgOn = AssetLoader.loadImage("ui/music-on-icon.png");
        BufferedImage imgOff = AssetLoader.loadImage("ui/music-off-icon.png");
        if (imgOn != null) iconOn = new ImageIcon(AssetLoader.scaleImage(imgOn, ICON_SIZE, ICON_SIZE));
        if (imgOff != null) iconOff = new ImageIcon(AssetLoader.scaleImage(imgOff, ICON_SIZE, ICON_SIZE));

        musicToggle = new JLabel(iconOn);
        musicToggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        musicToggle.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleMusic();
            }
        });
        add(musicToggle);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutButtons();
            }
        });
    }

    /**
     * Repositions all navigation buttons and the music-toggle icon using the panel's current
     * pixel dimensions and the pre-defined ratio constants. Called each time the panel fires
     * a {@link java.awt.event.ComponentEvent#COMPONENT_RESIZED} event. Has no effect when
     * the panel has not yet been given a non-zero size.
     */
    private void layoutButtons() {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;

        int btnW = (int)(w * BTN_W_RATIO);
        int btnH = (int)(h * BTN_H_RATIO);
        int startX = (int)(w * BTN_X_RATIO);
        int startY = (int)(h * BTN_Y_START_RATIO);
        int gap = (int)(h * BTN_GAP_RATIO);

        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setBounds(startX, startY + gap * i, btnW, btnH);
        }

        musicToggle.setBounds(
            (int)(w * ICON_X_RATIO),
            (int)(h * ICON_Y_RATIO),
            ICON_SIZE, ICON_SIZE
        );
    }

    /**
     * Toggles background music on or off. When toggled:
     * <ul>
     *   <li>Inverts the {@code musicOn} flag.</li>
     *   <li>Updates the {@link main.ui.SoundManager} via {@code ScreenManager.getSoundManager()}.</li>
     *   <li>Persists the preference to the currently logged-in {@link main.account.PlayerProfile}'s
     *       settings and saves all accounts via {@link main.account.AccountManager#saveAll()}.</li>
     *   <li>Updates the toggle icon and, if music was re-enabled, resumes the title track.</li>
     * </ul>
     */
    private void toggleMusic() {
        musicOn = !musicOn;
        screenManager.getSoundManager().setMusicEnabled(musicOn);
        PlayerProfile player = screenManager.getAccountManager().getCurrentPlayer();
        if (player != null) {
            player.getSettings().setMusicEnabled(musicOn);
            screenManager.getAccountManager().saveAll();
        }
        if (musicOn) {
            musicToggle.setIcon(iconOn);
            screenManager.getSoundManager().playMusic("01. Title BGM.wav");
        } else {
            musicToggle.setIcon(iconOff);
        }
    }

    /**
     * Called by {@link ScreenManager} each time this screen becomes visible. Synchronises the
     * music-toggle icon with the current sound-manager state and resets keyboard focus to the
     * first navigable button via {@link MenuKeyHandler#resetFocus()}.
     */
    @Override
    public void onScreenShown() {
        musicOn = screenManager.getSoundManager().isMusicEnabled();
        musicToggle.setIcon(musicOn ? iconOn : iconOff);
        keyHandler.resetFocus();
    }

}

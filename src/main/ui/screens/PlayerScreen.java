package main.ui.screens;

import main.account.PlayerProfile;
import main.ui.AssetLoader;
import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.ImageButton;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import javax.swing.*;

/**
 * The post-login hub screen shown to a player immediately after a successful login.
 * <p>
 * Displays a personalised "Welcome, [username]!" greeting and four action buttons: Play Game,
 * Player Stats, Logout, and Exit. A music-toggle icon is positioned in the bottom-right
 * corner. All component positions are computed as proportional ratios of the panel's current
 * dimensions so that the layout scales correctly on window resize. Keyboard navigation is
 * provided by {@link MenuKeyHandler}.
 * </p>
 * <p>
 * Navigation targets:
 * <ul>
 *   <li>Play Game button -&gt; {@link GameModeSelectScreen} ({@code ScreenManager.MODE_SELECT})</li>
 *   <li>Player Stats button -&gt; {@link PlayerStatsScreen} ({@code ScreenManager.PLAYER_STATS})</li>
 *   <li>Logout button -&gt; {@code ScreenManager.logout()} which returns to {@link MainMenuScreen}</li>
 *   <li>Exit button -&gt; {@code System.exit(0)}</li>
 * </ul>
 * </p>
 * <p>
 * Implements {@link main.ui.Refreshable} so that {@link ScreenManager} can update the
 * displayed username and music icon state each time this screen is made visible.
 * </p>
 *
 * @author
 */
public class PlayerScreen extends BackgroundPanel implements Refreshable {

    /** Reference to the application-wide screen manager used to navigate and access subsystems. */
    private ScreenManager screenManager;

    /** Label that greets the logged-in player by username, e.g. "Welcome, Alice!". */
    private PixelLabel welcomeLabel;

    /** Handles keyboard (arrow-key / Enter) navigation among the menu buttons. */
    private MenuKeyHandler keyHandler;

    /** Horizontal position of the welcome label expressed as a fraction of the panel width. */
    private static final double LABEL_X_RATIO = 600.0 / 1024;

    /** Vertical position of the welcome label expressed as a fraction of the panel height. */
    private static final double LABEL_Y_RATIO = 200.0 / 768;

    /** Width of the welcome label expressed as a fraction of the panel width. */
    private static final double LABEL_W_RATIO = 350.0 / 1024;

    /** Height of the welcome label expressed as a fraction of the panel height. */
    private static final double LABEL_H_RATIO = 50.0 / 768;

    /** Horizontal position of the button column expressed as a fraction of the panel width. */
    private static final double BTN_X_RATIO = 650.0 / 1024;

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
     * Constructs the player screen. Creates the welcome label and all navigation buttons,
     * attaches action listeners, sets up keyboard navigation via {@link MenuKeyHandler}, loads
     * music-toggle icons, and registers a {@link java.awt.event.ComponentListener} to
     * reposition all components whenever the panel is resized.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to switch screens
     *                      and access the sound and account subsystems
     */
    public PlayerScreen(ScreenManager screenManager) {
        super("bg/player-screen-bg.png");
        this.screenManager = screenManager;
        setLayout(null);

        welcomeLabel = new PixelLabel("Welcome, Player!", 36f, new Color(255, 215, 0));

        ImageButton playBtn = new ImageButton("play-game-button");
        ImageButton statsBtn = new ImageButton("player-stats");
        ImageButton logoutBtn = new ImageButton("logout-button");
        ImageButton exitBtn = new ImageButton("exit-button");

        buttons = new JComponent[]{playBtn, statsBtn, logoutBtn, exitBtn};

        add(welcomeLabel);
        add(playBtn);
        add(statsBtn);
        add(logoutBtn);
        add(exitBtn);

        playBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.MODE_SELECT));
        statsBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.PLAYER_STATS));
        logoutBtn.addActionListener(e -> screenManager.logout());
        exitBtn.addActionListener(e -> System.exit(0));

        keyHandler = new MenuKeyHandler(Arrays.asList(playBtn, statsBtn, logoutBtn, exitBtn));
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
                layoutComponents();
            }
        });
    }

    /**
     * Repositions the welcome label, all navigation buttons, and the music-toggle icon using
     * the panel's current pixel dimensions and the pre-defined ratio constants. Called each
     * time the panel fires a {@link java.awt.event.ComponentEvent#COMPONENT_RESIZED} event.
     * Has no effect when the panel has not yet been given a non-zero size.
     */
    private void layoutComponents() {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;

        welcomeLabel.setBounds(
            (int)(w * LABEL_X_RATIO), (int)(h * LABEL_Y_RATIO),
            (int)(w * LABEL_W_RATIO), (int)(h * LABEL_H_RATIO)
        );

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
     *   <li>Persists the preference to the currently logged-in {@link PlayerProfile}'s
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
     * Called by {@link ScreenManager} each time this screen becomes visible. Updates the
     * welcome label with the current player's username, synchronises the music-toggle icon
     * with the sound-manager state, and resets keyboard focus to the first navigable button
     * via {@link MenuKeyHandler#resetFocus()}.
     */
    @Override
    public void onScreenShown() {
        if (screenManager.getAccountManager().getCurrentPlayer() != null) {
            String name = screenManager.getAccountManager().getCurrentPlayer().getUsername();
            welcomeLabel.setText("Welcome, " + name + "!");
        }
        musicOn = screenManager.getSoundManager().isMusicEnabled();
        musicToggle.setIcon(musicOn ? iconOn : iconOff);
        keyHandler.resetFocus();
    }
}

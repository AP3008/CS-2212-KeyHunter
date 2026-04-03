package main.ui.screens;

import main.modes.ModeType;
import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.ImageButton;
import main.ui.components.MenuKeyHandler;

import javax.swing.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.util.Arrays;

/**
 * A screen that lets the logged-in player choose between the three available game modes:
 * Normal, Timed, and Endless.
 * <p>
 * Selecting Normal navigates to {@link LevelSelectScreen} ({@code ScreenManager.LEVEL_SELECT})
 * so the player can pick a specific level. Selecting Timed or Endless starts the game
 * immediately at level 1 via {@code ScreenManager.startGame(ModeType, int)}. The Escape key
 * returns to {@link PlayerScreen} ({@code ScreenManager.PLAYER}). Button positions scale
 * proportionally with the panel size; keyboard navigation is handled by {@link MenuKeyHandler}.
 * </p>
 * <p>
 * This screen is shown by {@link ScreenManager} from {@link PlayerScreen} when the Play Game
 * button is pressed.
 * </p>
 *
 * @author
 */
public class GameModeSelectScreen extends BackgroundPanel implements Refreshable {

    /** Handles keyboard (arrow-key / Enter) navigation among the three mode buttons. */
    private MenuKeyHandler keyHandler;

    /**
     * Horizontal centre of the button column expressed as a fraction of the panel width
     * (0.5 = horizontally centred).
     */
    private static final double BTN_X_RATIO = 0.5;

    /** Button width expressed as a fraction of the panel width. */
    private static final double BTN_W_RATIO = 300.0 / 1024;

    /** Button height expressed as a fraction of the panel height. */
    private static final double BTN_H_RATIO = 65.0 / 768;

    /** Vertical position of the first button expressed as a fraction of the panel height. */
    private static final double BTN_Y_START_RATIO = 350.0 / 768;

    /** Vertical gap between consecutive buttons expressed as a fraction of the panel height. */
    private static final double BTN_GAP_RATIO = 85.0 / 768;

    /** Ordered array of all mode buttons, used for layout iteration. */
    private JComponent[] buttons;

    /**
     * Constructs the game-mode select screen. Creates Normal, Timed, and Endless buttons,
     * attaches action listeners for each mode, sets up keyboard navigation and the Escape-key
     * shortcut, and registers a {@link java.awt.event.ComponentListener} to reposition buttons
     * whenever the panel is resized.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to switch screens
     *                      and to launch game sessions
     */
    public GameModeSelectScreen(ScreenManager screenManager) {
        super("bg/game-mode-select-bg.png");
        setLayout(null);

        ImageButton normalBtn = new ImageButton("normal-button");
        ImageButton timedBtn = new ImageButton("timed-button");
        ImageButton endlessBtn = new ImageButton("endless-button");

        buttons = new JComponent[]{normalBtn, timedBtn, endlessBtn};

        add(normalBtn);
        add(timedBtn);
        add(endlessBtn);

        normalBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.LEVEL_SELECT));
        timedBtn.addActionListener(e -> screenManager.startGame(ModeType.TIMED, 1));
        endlessBtn.addActionListener(e -> screenManager.startGame(ModeType.ENDLESS, 1));

        keyHandler = new MenuKeyHandler(Arrays.asList(normalBtn, timedBtn, endlessBtn));
        keyHandler.install(this);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBack");
        getActionMap().put("goBack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                screenManager.showScreen(ScreenManager.PLAYER);
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutButtons();
            }
        });
    }

    /**
     * Called by {@link ScreenManager} each time this screen becomes visible. Resets keyboard
     * focus to the first mode button via {@link MenuKeyHandler#resetFocus()}.
     */
    @Override
    public void onScreenShown() {
        keyHandler.resetFocus();
    }

    /**
     * Repositions all mode buttons using the panel's current pixel dimensions and the
     * pre-defined ratio constants. Buttons are centred horizontally. Called each time the
     * panel fires a {@link java.awt.event.ComponentEvent#COMPONENT_RESIZED} event. Has no
     * effect when the panel has not yet been given a non-zero size.
     */
    private void layoutButtons() {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;

        int btnW = (int)(w * BTN_W_RATIO);
        int btnH = (int)(h * BTN_H_RATIO);
        int startX = (int)(w * BTN_X_RATIO) - btnW / 2;
        int startY = (int)(h * BTN_Y_START_RATIO);
        int gap = (int)(h * BTN_GAP_RATIO);

        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setBounds(startX, startY + gap * i, btnW, btnH);
        }
    }
}

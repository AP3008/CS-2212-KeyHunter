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

public class GameModeSelectScreen extends BackgroundPanel implements Refreshable {

    private MenuKeyHandler keyHandler;

    private static final double BTN_X_RATIO = 0.5;
    private static final double BTN_W_RATIO = 300.0 / 1024;
    private static final double BTN_H_RATIO = 65.0 / 768;
    private static final double BTN_Y_START_RATIO = 350.0 / 768;
    private static final double BTN_GAP_RATIO = 85.0 / 768;

    private JComponent[] buttons;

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

    @Override
    public void onScreenShown() {
        keyHandler.resetFocus();
    }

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

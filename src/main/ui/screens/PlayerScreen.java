package main.ui.screens;

import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;
import main.ui.components.StyledButton;

import java.awt.*;
import java.util.Arrays;

public class PlayerScreen extends BackgroundPanel implements Refreshable {

    private ScreenManager screenManager;
    private PixelLabel welcomeLabel;
    private MenuKeyHandler keyHandler;

    public PlayerScreen(ScreenManager screenManager) {
        super("bg/player-screen-bg.png");
        this.screenManager = screenManager;
        setLayout(null);

        welcomeLabel = new PixelLabel("Welcome, Player!", 36f, new Color(255, 215, 0));
        welcomeLabel.setBounds(600, 200, 350, 50);

        StyledButton playBtn = new StyledButton("Play Game");
        StyledButton statsBtn = new StyledButton("Player Stats");
        StyledButton logoutBtn = new StyledButton("Logout");
        StyledButton exitBtn = new StyledButton("Exit");

        int btnW = 250;
        int btnH = 55;
        int startX = 650;
        int startY = 280;
        int gap = 70;

        playBtn.setBounds(startX, startY, btnW, btnH);
        statsBtn.setBounds(startX, startY + gap, btnW, btnH);
        logoutBtn.setBounds(startX, startY + gap * 2, btnW, btnH);
        exitBtn.setBounds(startX, startY + gap * 3, btnW, btnH);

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
    }

    @Override
    public void onScreenShown() {
        if (screenManager.getAccountManager().getCurrentPlayer() != null) {
            String name = screenManager.getAccountManager().getCurrentPlayer().getUsername();
            welcomeLabel.setText("Welcome, " + name + "!");
        }
        keyHandler.resetFocus();
    }
}

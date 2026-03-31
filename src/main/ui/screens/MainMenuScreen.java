package main.ui.screens;

import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.ImageButton;
import main.ui.components.MenuKeyHandler;

import java.util.Arrays;

public class MainMenuScreen extends BackgroundPanel {

    private ScreenManager screenManager;
    private MenuKeyHandler keyHandler;

    public MainMenuScreen(ScreenManager screenManager) {
        super("bg/home-screen-bg.png");
        this.screenManager = screenManager;
        setLayout(null);

        ImageButton loginBtn = new ImageButton("login-button");
        ImageButton tutorialBtn = new ImageButton("tutorial-button");
        ImageButton highScoresBtn = new ImageButton("high-scores-button");
        ImageButton parentalBtn = new ImageButton("parental-control-button");
        ImageButton exitBtn = new ImageButton("exit-button");

        int btnW = 250;
        int btnH = 55;
        int startX = 700;
        int startY = 280;
        int gap = 70;

        loginBtn.setBounds(startX, startY, btnW, btnH);
        tutorialBtn.setBounds(startX, startY + gap, btnW, btnH);
        highScoresBtn.setBounds(startX, startY + gap * 2, btnW, btnH);
        parentalBtn.setBounds(startX, startY + gap * 3, btnW, btnH);
        exitBtn.setBounds(startX, startY + gap * 4, btnW, btnH);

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
    }

    public void playTitleMusic() {
        screenManager.getSoundManager().playMusic("01. Title BGM.wav");
    }
}

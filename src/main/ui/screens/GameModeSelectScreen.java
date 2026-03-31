package main.ui.screens;

import main.modes.ModeType;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;
import main.ui.components.StyledButton;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class GameModeSelectScreen extends BackgroundPanel {

    private MenuKeyHandler keyHandler;

    public GameModeSelectScreen(ScreenManager screenManager) {
        super("bg/generic-menu-bg.png");
        setLayout(new GridBagLayout());

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(0, 0, 0, 180));
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80), 2),
            BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));
        contentPanel.setOpaque(true);

        PixelLabel titleLabel = new PixelLabel("Select Game Mode", 48f, new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton normalBtn = new StyledButton("Normal", 300, 65);
        normalBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        normalBtn.setMaximumSize(new Dimension(300, 65));

        StyledButton timedBtn = new StyledButton("Timed", 300, 65);
        timedBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        timedBtn.setMaximumSize(new Dimension(300, 65));

        StyledButton endlessBtn = new StyledButton("Endless", 300, 65);
        endlessBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        endlessBtn.setMaximumSize(new Dimension(300, 65));

        PixelLabel normalDesc = new PixelLabel("Progress through 10 levels", 18f, new Color(180, 180, 180));
        normalDesc.setAlignmentX(Component.CENTER_ALIGNMENT);

        PixelLabel timedDesc = new PixelLabel("Score as much as you can in 60 seconds", 18f, new Color(180, 180, 180));
        timedDesc.setAlignmentX(Component.CENTER_ALIGNMENT);

        PixelLabel endlessDesc = new PixelLabel("Play until you run out of lives", 18f, new Color(180, 180, 180));
        endlessDesc.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton backBtn = new StyledButton("Back");
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.setMaximumSize(new Dimension(250, 55));

        normalBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.LEVEL_SELECT));
        timedBtn.addActionListener(e -> screenManager.startGame(ModeType.TIMED, 1));
        endlessBtn.addActionListener(e -> screenManager.startGame(ModeType.ENDLESS, 1));
        backBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.PLAYER));

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(30));
        contentPanel.add(normalBtn);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(normalDesc);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(timedBtn);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(timedDesc);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(endlessBtn);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(endlessDesc);
        contentPanel.add(Box.createVerticalStrut(25));
        contentPanel.add(backBtn);

        add(contentPanel);

        keyHandler = new MenuKeyHandler(Arrays.asList(normalBtn, timedBtn, endlessBtn, backBtn));
        keyHandler.install(this);
    }
}

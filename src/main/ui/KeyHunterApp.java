package main.ui;

import main.account.AccountManager;
import main.account.ParentalControlService;
import main.engine.GameEngine;
import main.gameplay.WordRepository;
import main.persistence.HighScoreTable;
import main.persistence.PersistenceService;

import javax.swing.*;

public class KeyHunterApp {

    private static final int WINDOW_WIDTH = 1024;
    private static final int WINDOW_HEIGHT = 768;
    private static final String TITLE = "KeyHunter";

    public static void main(String[] args) {
        PersistenceService persistence = new PersistenceService("data/players.json", "data/highscores.json");
        HighScoreTable highScoreTable = persistence.loadHighScores();
        AccountManager accountManager = new AccountManager(persistence);
        WordRepository wordRepository = new WordRepository();
        GameEngine gameEngine = new GameEngine(wordRepository, persistence, highScoreTable);
        ParentalControlService parentalControl = new ParentalControlService("1234", accountManager, highScoreTable);
        SoundManager soundManager = new SoundManager();

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(TITLE);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
            frame.setResizable(true);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

            ScreenManager screenManager = new ScreenManager(
                frame, accountManager, gameEngine, highScoreTable,
                parentalControl, persistence, soundManager
            );

            frame.setContentPane(screenManager);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

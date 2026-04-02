package main.ui;

import main.account.AccountManager;
import main.account.ParentalControlService;
import main.engine.GameEngine;
import main.engine.RunResult;
import main.modes.ModeType;
import main.persistence.HighScoreTable;
import main.persistence.PersistenceService;
import main.ui.screens.*;

import javax.swing.*;
import java.awt.*;

public class ScreenManager extends JPanel {

    private CardLayout cardLayout;
    private JFrame frame;
    private AccountManager accountManager;
    private GameEngine gameEngine;
    private HighScoreTable highScoreTable;
    private ParentalControlService parentalControlService;
    private PersistenceService persistence;
    private SoundManager soundManager;

    private MainMenuScreen mainMenuScreen;
    private LoginScreen loginScreen;
    private PlayerScreen playerScreen;
    private GameModeSelectScreen gameModeSelectScreen;
    private LevelSelectScreen levelSelectScreen;
    private GameScreen gameScreen;
    private GameOverScreen gameOverScreen;
    private HighScoreScreen highScoreScreen;
    private TutorialScreen tutorialScreen;
    private PlayerStatsScreen playerStatsScreen;
    private ParentalPinScreen parentalPinScreen;
    private ParentalControlScreen parentalControlScreen;
    private ResetMenuScreen resetMenuScreen;
    private CreateChildAccountScreen createChildAccountScreen;
    private ResetPasswordParentalScreen resetPasswordParentalScreen;
    private ResetHighScoresScreen resetHighScoresScreen;
    private ResetStatsScreen resetStatsScreen;
    private ViewPlayerStatsParentalScreen viewPlayerStatsParentalScreen;
    private LevelCompleteScreen levelCompleteScreen;
    private CongratulationsScreen congratulationsScreen;

    public static final String MAIN_MENU = "MAIN_MENU";
    public static final String LOGIN = "LOGIN";
    public static final String PLAYER = "PLAYER";
    public static final String MODE_SELECT = "MODE_SELECT";
    public static final String LEVEL_SELECT = "LEVEL_SELECT";
    public static final String GAME = "GAME";
    public static final String GAME_OVER = "GAME_OVER";
    public static final String HIGH_SCORES = "HIGH_SCORES";
    public static final String TUTORIAL = "TUTORIAL";
    public static final String PLAYER_STATS = "PLAYER_STATS";
    public static final String PARENTAL_PIN = "PARENTAL_PIN";
    public static final String PARENTAL_CONTROL = "PARENTAL_CONTROL";
    public static final String RESET_MENU = "RESET_MENU";
    public static final String CREATE_CHILD_ACCOUNT = "CREATE_CHILD_ACCOUNT";
    public static final String RESET_PASSWORD_PARENTAL = "RESET_PASSWORD_PARENTAL";
    public static final String RESET_HIGH_SCORES = "RESET_HIGH_SCORES";
    public static final String RESET_STATS = "RESET_STATS";
    public static final String VIEW_PLAYER_STATS_PARENTAL = "VIEW_PLAYER_STATS_PARENTAL";
    public static final String LEVEL_COMPLETE = "LEVEL_COMPLETE";
    public static final String CONGRATULATIONS = "CONGRATULATIONS";

    public ScreenManager(JFrame frame, AccountManager accountManager, GameEngine gameEngine,
                         HighScoreTable highScoreTable, ParentalControlService parentalControlService,
                         PersistenceService persistence, SoundManager soundManager) {
        this.frame = frame;
        this.accountManager = accountManager;
        this.gameEngine = gameEngine;
        this.highScoreTable = highScoreTable;
        this.parentalControlService = parentalControlService;
        this.persistence = persistence;
        this.soundManager = soundManager;

        cardLayout = new CardLayout();
        setLayout(cardLayout);

        mainMenuScreen = new MainMenuScreen(this);
        loginScreen = new LoginScreen(this);
        playerScreen = new PlayerScreen(this);
        gameModeSelectScreen = new GameModeSelectScreen(this);
        levelSelectScreen = new LevelSelectScreen(this);
        gameScreen = new GameScreen(this);
        gameOverScreen = new GameOverScreen(this);
        highScoreScreen = new HighScoreScreen(this);
        tutorialScreen = new TutorialScreen(this);
        playerStatsScreen = new PlayerStatsScreen(this);
        parentalPinScreen = new ParentalPinScreen(this);
        parentalControlScreen = new ParentalControlScreen(this);
        resetMenuScreen = new ResetMenuScreen(this);
        createChildAccountScreen = new CreateChildAccountScreen(this);
        resetPasswordParentalScreen = new ResetPasswordParentalScreen(this);
        resetHighScoresScreen = new ResetHighScoresScreen(this);
        resetStatsScreen = new ResetStatsScreen(this);
        viewPlayerStatsParentalScreen = new ViewPlayerStatsParentalScreen(this);
        levelCompleteScreen = new LevelCompleteScreen(this);
        congratulationsScreen = new CongratulationsScreen(this);

        add(mainMenuScreen, MAIN_MENU);
        add(loginScreen, LOGIN);
        add(playerScreen, PLAYER);
        add(gameModeSelectScreen, MODE_SELECT);
        add(levelSelectScreen, LEVEL_SELECT);
        add(gameScreen, GAME);
        add(gameOverScreen, GAME_OVER);
        add(highScoreScreen, HIGH_SCORES);
        add(tutorialScreen, TUTORIAL);
        add(playerStatsScreen, PLAYER_STATS);
        add(parentalPinScreen, PARENTAL_PIN);
        add(parentalControlScreen, PARENTAL_CONTROL);
        add(resetMenuScreen, RESET_MENU);
        add(createChildAccountScreen, CREATE_CHILD_ACCOUNT);
        add(resetPasswordParentalScreen, RESET_PASSWORD_PARENTAL);
        add(resetHighScoresScreen, RESET_HIGH_SCORES);
        add(resetStatsScreen, RESET_STATS);
        add(viewPlayerStatsParentalScreen, VIEW_PLAYER_STATS_PARENTAL);
        add(levelCompleteScreen, LEVEL_COMPLETE);
        add(congratulationsScreen, CONGRATULATIONS);

        showScreen(MAIN_MENU);
        soundManager.playMusic("01. Title BGM.wav");
    }

    public void showScreen(String screenName) {
        cardLayout.show(this, screenName);

        Component[] comps = getComponents();
        for (Component c : comps) {
            if (c.isVisible() && c instanceof Refreshable) {
                ((Refreshable) c).onScreenShown();
            }
        }

        if (GAME.equals(screenName)) {
            SwingUtilities.invokeLater(() -> gameScreen.requestFocusInWindow());
        }

        // Resume menu music when returning to menu screens from the game
        if (PLAYER.equals(screenName) || MAIN_MENU.equals(screenName)) {
            if (!soundManager.isMusicEnabled()) return;
            soundManager.playMusic("01. Title BGM.wav");
        }
    }

    public void startGame(ModeType modeType, int startingLevel) {
        gameEngine.startNewSession(accountManager.getCurrentPlayer(), modeType, startingLevel);
        gameScreen.startGameLoop();
        showScreen(GAME);
    }

    public void showGameOver(RunResult result) {
        gameOverScreen.setResult(result);
        showScreen(GAME_OVER);
    }

    public void showLevelComplete(RunResult result) {
        levelCompleteScreen.setResult(result);
        showScreen(LEVEL_COMPLETE);
    }

    public void showCongratulations(RunResult result) {
        congratulationsScreen.setResult(result);
        showScreen(CONGRATULATIONS);
    }

    public void logout() {
        accountManager.saveAll();
        accountManager.logout();
        soundManager.stopMusic();
        showScreen(MAIN_MENU);
        soundManager.playMusic("01. Title BGM.wav");
    }

    public AccountManager getAccountManager() { return accountManager; }
    public GameEngine getGameEngine() { return gameEngine; }
    public HighScoreTable getHighScoreTable() { return highScoreTable; }
    public ParentalControlService getParentalControlService() { return parentalControlService; }
    public PersistenceService getPersistence() { return persistence; }
    public SoundManager getSoundManager() { return soundManager; }
    public JFrame getFrame() { return frame; }
}

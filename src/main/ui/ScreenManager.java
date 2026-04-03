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

/**
 * Central UI controller for the KeyHunter application.
 *
 * <p>{@code ScreenManager} extends {@link JPanel} and uses a
 * {@link CardLayout} to manage the full collection of game screens.  It owns
 * all major service objects — {@link GameEngine}, {@link AccountManager},
 * {@link PersistenceService}, {@link HighScoreTable}, and
 * {@link SoundManager} — and exposes them to individual screens through
 * getter methods, keeping the screens themselves free of direct dependencies
 * on one another.</p>
 *
 * <p>All 20+ screen instances are created in the constructor and registered
 * with the card layout.  Navigation is performed via {@link #showScreen(String)}
 * using the screen-name constants defined in this class.  Screens that
 * implement {@link Refreshable} are notified whenever they become visible.</p>
 *
 * <p>Created and configured by {@link KeyHunterApp}, which sets this panel as
 * the content pane of the application {@link JFrame}.</p>
 *
 * @author
 */
public class ScreenManager extends JPanel {

    /** The layout manager used to switch between registered screens. */
    private CardLayout cardLayout;

    /** The top-level application window that contains this panel. */
    private JFrame frame;

    /**
     * Manages player accounts, login state, and profile persistence.
     * Exposed to screens via {@link #getAccountManager()}.
     */
    private AccountManager accountManager;

    /**
     * Drives game sessions — word generation, scoring, and level progression.
     * Exposed to screens via {@link #getGameEngine()}.
     */
    private GameEngine gameEngine;

    /**
     * In-memory table of high scores loaded from disk at startup.
     * Exposed to screens via {@link #getHighScoreTable()}.
     */
    private HighScoreTable highScoreTable;

    /**
     * Handles parental-control PIN verification and child-account management.
     * Exposed to screens via {@link #getParentalControlService()}.
     */
    private ParentalControlService parentalControlService;

    /**
     * Reads and writes player and score data to JSON files on disk.
     * Exposed to screens via {@link #getPersistence()}.
     */
    private PersistenceService persistence;

    /**
     * Controls all background-music and sound-effect playback.
     * Exposed to screens via {@link #getSoundManager()}.
     */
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

    /** Card-layout key for {@code MainMenuScreen}. */
    public static final String MAIN_MENU = "MAIN_MENU";
    /** Card-layout key for {@code LoginScreen}. */
    public static final String LOGIN = "LOGIN";
    /** Card-layout key for {@code PlayerScreen}. */
    public static final String PLAYER = "PLAYER";
    /** Card-layout key for {@code GameModeSelectScreen}. */
    public static final String MODE_SELECT = "MODE_SELECT";
    /** Card-layout key for {@code LevelSelectScreen}. */
    public static final String LEVEL_SELECT = "LEVEL_SELECT";
    /** Card-layout key for {@code GameScreen}. */
    public static final String GAME = "GAME";
    /** Card-layout key for {@code GameOverScreen}. */
    public static final String GAME_OVER = "GAME_OVER";
    /** Card-layout key for {@code HighScoreScreen}. */
    public static final String HIGH_SCORES = "HIGH_SCORES";
    /** Card-layout key for {@code TutorialScreen}. */
    public static final String TUTORIAL = "TUTORIAL";
    /** Card-layout key for {@code PlayerStatsScreen}. */
    public static final String PLAYER_STATS = "PLAYER_STATS";
    /** Card-layout key for {@code ParentalPinScreen}. */
    public static final String PARENTAL_PIN = "PARENTAL_PIN";
    /** Card-layout key for {@code ParentalControlScreen}. */
    public static final String PARENTAL_CONTROL = "PARENTAL_CONTROL";
    /** Card-layout key for {@code ResetMenuScreen}. */
    public static final String RESET_MENU = "RESET_MENU";
    /** Card-layout key for {@code CreateChildAccountScreen}. */
    public static final String CREATE_CHILD_ACCOUNT = "CREATE_CHILD_ACCOUNT";
    /** Card-layout key for {@code ResetPasswordParentalScreen}. */
    public static final String RESET_PASSWORD_PARENTAL = "RESET_PASSWORD_PARENTAL";
    /** Card-layout key for {@code ResetHighScoresScreen}. */
    public static final String RESET_HIGH_SCORES = "RESET_HIGH_SCORES";
    /** Card-layout key for {@code ResetStatsScreen}. */
    public static final String RESET_STATS = "RESET_STATS";
    /** Card-layout key for {@code ViewPlayerStatsParentalScreen}. */
    public static final String VIEW_PLAYER_STATS_PARENTAL = "VIEW_PLAYER_STATS_PARENTAL";
    /** Card-layout key for {@code LevelCompleteScreen}. */
    public static final String LEVEL_COMPLETE = "LEVEL_COMPLETE";
    /** Card-layout key for {@code CongratulationsScreen}. */
    public static final String CONGRATULATIONS = "CONGRATULATIONS";

    /**
     * Constructs the {@code ScreenManager}, instantiates every screen, and
     * registers them with the {@link CardLayout}.
     *
     * <p>All screen objects receive a reference to this {@code ScreenManager}
     * so they can navigate to other screens and access shared services without
     * coupling directly to each other.  After registration the card layout is
     * directed to {@link #MAIN_MENU} and the title music is started.</p>
     *
     * <p>Called once by {@link KeyHunterApp} on the Swing event-dispatch
     * thread.</p>
     *
     * @param frame                  the application's top-level {@link JFrame}
     * @param accountManager         the shared {@link AccountManager} instance
     * @param gameEngine             the shared {@link GameEngine} instance
     * @param highScoreTable         the shared {@link HighScoreTable} instance
     * @param parentalControlService the shared {@link ParentalControlService}
     *                               instance
     * @param persistence            the shared {@link PersistenceService}
     *                               instance used for saving data to disk
     * @param soundManager           the shared {@link SoundManager} instance
     */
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

    /**
     * Transitions the card layout to the named screen and triggers any
     * necessary side effects.
     *
     * <p>After the layout switch this method iterates the panel's children and
     * calls {@link Refreshable#onScreenShown()} on whichever component is now
     * visible, ensuring stale data is never displayed.  When switching to
     * {@link #GAME} the game screen is also given keyboard focus via
     * {@link SwingUtilities#invokeLater}.  When switching to {@link #PLAYER}
     * or {@link #MAIN_MENU} the title music is restarted if music is
     * enabled.</p>
     *
     * <p>This is the primary navigation method; it is called by every screen
     * that needs to transition to another view.</p>
     *
     * @param screenName one of the screen-name constants defined in this class
     *                   (e.g. {@link #GAME}, {@link #MAIN_MENU})
     */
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

    /**
     * Starts a new game session and navigates to the game screen.
     *
     * <p>Delegates to {@link GameEngine#startNewSession} to initialise the
     * session for the currently logged-in player, then starts the game loop
     * on {@code GameScreen} before calling {@link #showScreen(String)} with
     * {@link #GAME}.</p>
     *
     * <p>Called by {@code LevelSelectScreen} when the player confirms their
     * chosen level and game mode.</p>
     *
     * @param modeType      the selected {@link ModeType} (e.g. classic, timed)
     * @param startingLevel the level number at which the session should begin
     *                      (1-based)
     */
    public void startGame(ModeType modeType, int startingLevel) {
        gameEngine.startNewSession(accountManager.getCurrentPlayer(), modeType, startingLevel);
        gameScreen.startGameLoop();
        showScreen(GAME);
    }

    /**
     * Delivers the final run result to {@code GameOverScreen} and navigates
     * to it.
     *
     * <p>Called by {@link GameEngine} (via {@code GameScreen}) when the player
     * fails a level or exhausts all lives.</p>
     *
     * @param result the {@link RunResult} describing the completed (failed)
     *               game session; passed to
     *               {@code GameOverScreen#setResult(RunResult)}
     */
    public void showGameOver(RunResult result) {
        gameOverScreen.setResult(result);
        showScreen(GAME_OVER);
    }

    /**
     * Delivers the run result to {@code LevelCompleteScreen} and navigates
     * to it.
     *
     * <p>Called by {@code GameScreen} when the player successfully clears a
     * level but has not yet completed all levels.</p>
     *
     * @param result the {@link RunResult} for the completed level; passed to
     *               {@code LevelCompleteScreen#setResult(RunResult)}
     */
    public void showLevelComplete(RunResult result) {
        levelCompleteScreen.setResult(result);
        showScreen(LEVEL_COMPLETE);
    }

    /**
     * Delivers the run result to {@code CongratulationsScreen} and navigates
     * to it.
     *
     * <p>Called by {@code GameScreen} when the player finishes the final level,
     * completing the game.</p>
     *
     * @param result the {@link RunResult} for the winning session; passed to
     *               {@code CongratulationsScreen#setResult(RunResult)}
     */
    public void showCongratulations(RunResult result) {
        congratulationsScreen.setResult(result);
        showScreen(CONGRATULATIONS);
    }

    /**
     * Saves all player data, logs out the current player, and returns to the
     * main menu.
     *
     * <p>Calls {@link AccountManager#saveAll()} to flush in-memory changes to
     * disk before clearing the current player via {@link AccountManager#logout()}.
     * Music is stopped and then restarted with the title track to reset the
     * audio state cleanly.</p>
     *
     * <p>Called by the logout button present on {@code PlayerScreen} and other
     * player-facing screens.</p>
     */
    public void logout() {
        accountManager.saveAll();
        accountManager.logout();
        soundManager.stopMusic();
        showScreen(MAIN_MENU);
        soundManager.playMusic("01. Title BGM.wav");
    }

    /**
     * Returns the shared {@link AccountManager} used by screens that need to
     * read or modify player profiles and login state.
     *
     * @return the application-wide {@link AccountManager}
     */
    public AccountManager getAccountManager() { return accountManager; }

    /**
     * Returns the shared {@link GameEngine} used by {@code GameScreen} to
     * drive the active game session.
     *
     * @return the application-wide {@link GameEngine}
     */
    public GameEngine getGameEngine() { return gameEngine; }

    /**
     * Returns the shared {@link HighScoreTable} used by score-related screens
     * to read and update high-score entries.
     *
     * @return the application-wide {@link HighScoreTable}
     */
    public HighScoreTable getHighScoreTable() { return highScoreTable; }

    /**
     * Returns the shared {@link ParentalControlService} used by parental
     * screens to verify PINs and manage child accounts.
     *
     * @return the application-wide {@link ParentalControlService}
     */
    public ParentalControlService getParentalControlService() { return parentalControlService; }

    /**
     * Returns the shared {@link PersistenceService} used by screens that need
     * to save or load data directly (e.g., after resetting stats).
     *
     * @return the application-wide {@link PersistenceService}
     */
    public PersistenceService getPersistence() { return persistence; }

    /**
     * Returns the shared {@link SoundManager} used by screens that need to
     * trigger sound effects or adjust audio settings.
     *
     * @return the application-wide {@link SoundManager}
     */
    public SoundManager getSoundManager() { return soundManager; }
}

package main.ui;

import main.account.AccountManager;
import main.account.ParentalControlService;
import main.engine.GameEngine;
import main.gameplay.WordRepository;
import main.persistence.HighScoreTable;
import main.persistence.PersistenceService;

import javax.swing.*;

/**
 * Application entry point for the KeyHunter typing game.
 *
 * <p>This class is responsible for bootstrapping every top-level service
 * object ({@link main.persistence.PersistenceService}, {@link main.account.AccountManager},
 * {@link main.engine.GameEngine}, {@link SoundManager}, etc.) and wiring them
 * together through a {@link ScreenManager} before making the application window
 * visible.</p>
 *
 * <p>The {@link JFrame} is created on the Swing event-dispatch thread via
 * {@link SwingUtilities#invokeLater} to comply with Swing's threading rules.
 * The window is set to {@code 1024 x 768} and immediately maximised using
 * {@link JFrame#MAXIMIZED_BOTH}.</p>
 *
 * <p>This class has no runtime dependencies on other UI classes beyond
 * {@link ScreenManager}; all screen-to-screen navigation is handled inside
 * that class.</p>
 *
 * @author
 */
public class KeyHunterApp {

    /** Default window width in pixels before the frame is maximised. */
    private static final int WINDOW_WIDTH = 1024;

    /** Default window height in pixels before the frame is maximised. */
    private static final int WINDOW_HEIGHT = 768;

    /** Title string displayed in the application window's title bar. */
    private static final String TITLE = "KeyHunter";

    /**
     * Application entry point.
     *
     * <p>Constructs and wires all service objects in the following order:</p>
     * <ol>
     *   <li>{@link main.persistence.PersistenceService} — loads player and
     *       high-score JSON files from the {@code data/} directory.</li>
     *   <li>{@link main.persistence.HighScoreTable} — populated from
     *       persistence on startup.</li>
     *   <li>{@link main.account.AccountManager} — manages login state and
     *       player profiles.</li>
     *   <li>{@link main.gameplay.WordRepository} — provides the word list used
     *       by the game engine.</li>
     *   <li>{@link main.engine.GameEngine} — drives game sessions.</li>
     *   <li>{@link main.account.ParentalControlService} — enforces parental
     *       controls with a hardcoded default PIN of {@code "1234"}.</li>
     *   <li>{@link SoundManager} — handles audio playback.</li>
     * </ol>
     *
     * <p>A {@link JFrame} is then created on the event-dispatch thread, a
     * {@link ScreenManager} is set as its content pane, and the window is
     * made visible.</p>
     *
     * @param args command-line arguments (not used)
     */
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

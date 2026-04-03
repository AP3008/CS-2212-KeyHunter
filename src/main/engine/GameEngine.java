package main.engine;

import main.account.PlayerProfile;
import main.gameplay.TargetManager;
import main.gameplay.Word;
import main.gameplay.WordRepository;
import main.gameplay.WordTarget;
import main.modes.Difficulty;
import main.modes.EndlessMode;
import main.modes.GameMode;
import main.modes.ModeType;
import main.modes.NormalMode;
import main.modes.TimedMode;
import main.persistence.HighScoreEntry;
import main.persistence.HighScoreTable;
import main.persistence.PersistenceService;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Central game-logic controller for KeyHunter.
 *
 * <p>{@code GameEngine} coordinates all subsystems required to run a game session:
 * target spawning and movement (via {@link TargetManager}), scoring and power-ups
 * (via {@link ScoreManager}), keystroke accuracy tracking (via {@link AccuracyTracker}),
 * and mode-specific rules (via {@link GameMode} implementations such as
 * {@link main.modes.NormalMode}, {@link main.modes.EndlessMode}, and
 * {@link main.modes.TimedMode}).</p>
 *
 * <p>The engine is driven entirely by {@code GameScreen}, which calls
 * {@link #handleKeystroke(char)} on every key event and {@link #update(double)} on
 * every timer tick. At the end of a session {@link #endSession()} packages results
 * into a {@link RunResult}, updates the player's {@link main.account.PlayerProfile},
 * and persists high scores through {@link PersistenceService}.</p>
 *
 * <p>Power-up spawn probabilities are controlled by the constants
 * {@link #SLOWDOWN_CHANCE} and {@link #EXTRA_LIFE_CHANCE}, and extra-life power-ups
 * are only awarded when the player's current lives are below
 * {@link #MAX_LIVES_FOR_EXTRA_LIFE}.</p>
 *
 * @author
 */
public class GameEngine {

    /** The current game session holding player, level, score, and state. */
    private GameSession session;

    /** The active mode implementation that defines rules for the current session. */
    private GameMode mode;

    /** Manages the pool of active {@link main.gameplay.WordTarget} objects on screen. */
    private TargetManager targetManager;

    /** Handles score calculation, streaks, double-points, and slowdown power-ups. */
    private ScoreManager scoreManager;

    /** Tracks per-keystroke and per-word accuracy for the current session. */
    private AccuracyTracker accuracyTracker;

    /** Source of randomised words, queried each time a new target is spawned. */
    private WordRepository wordRepository;

    /** Stores and retrieves the per-mode high-score leaderboard. */
    private HighScoreTable highScoreTable;

    /** Saves the high-score table to disk at the end of each session. */
    private PersistenceService persistence;

    /** Random number generator used for power-up probability rolls. */
    private Random random;

    /**
     * Probability (7.5%) that a newly spawned target carries a slowdown power-up.
     * Checked each spawn cycle in {@link #update(double)}.
     */
    private static final double SLOWDOWN_CHANCE = 0.075;

    /**
     * Probability (5%) that a newly spawned target carries an extra-life power-up.
     * Only applied in NORMAL and ENDLESS modes and when current lives are below
     * {@link #MAX_LIVES_FOR_EXTRA_LIFE}.
     */
    private static final double EXTRA_LIFE_CHANCE = 0.05;

    /**
     * Maximum number of lives a player may hold before extra-life power-ups stop
     * spawning. Currently set to 4.
     */
    private static final int MAX_LIVES_FOR_EXTRA_LIFE = 4;

    /**
     * Constructs a new {@code GameEngine} with the given infrastructure dependencies.
     *
     * <p>Initialises a {@link ScoreManager} (10 points per character, -5 penalty,
     * double-points off), a fresh {@link AccuracyTracker}, an empty
     * {@link TargetManager}, and a {@link Random} instance. A session is not started
     * until {@link #startNewSession(PlayerProfile, ModeType, int)} is called.</p>
     *
     * @param wordRepository  the word source used to pull random words for targets
     * @param persistence     the service used to save high scores at session end
     * @param highScoreTable  the in-memory high-score table to update and persist
     */
    public GameEngine(WordRepository wordRepository, PersistenceService persistence, HighScoreTable highScoreTable) {
        this.wordRepository = wordRepository;
        this.persistence = persistence;
        this.highScoreTable = highScoreTable;
        this.scoreManager = new ScoreManager(10, -5, false);
        this.accuracyTracker = new AccuracyTracker();
        this.targetManager = new TargetManager();
        this.random = new Random();
    }

    /**
     * Initialises and starts a new game session.
     *
     * <p>Creates the appropriate {@link GameMode} for {@code modeType}, constructs
     * a {@link GameSession}, applies the mode's initial life count, and resets
     * {@link TargetManager}, {@link AccuracyTracker}, and {@link ScoreManager} to a
     * clean state. Called by {@code GameScreen} when the player begins a new game.</p>
     *
     * @param player        the player whose profile will be updated at session end
     * @param modeType      the game mode to use (NORMAL, ENDLESS, or TIMED)
     * @param startingLevel the level at which the session begins (usually 1)
     */
    public void startNewSession(PlayerProfile player, ModeType modeType, int startingLevel) {
        this.mode = createMode(modeType);
        this.session = new GameSession(player, modeType, startingLevel);
        session.setLives(mode.getInitialLives());
        session.setState(GameState.RUNNING);
        targetManager.reset();
        accuracyTracker.reset();
        scoreManager.reset();
    }

    /**
     * Factory method that creates the appropriate {@link GameMode} implementation
     * for the given {@link ModeType}.
     *
     * <p>NORMAL maps to {@link main.modes.NormalMode} (10 words to advance, 2-word
     * increase per level); ENDLESS maps to {@link main.modes.EndlessMode};
     * TIMED maps to {@link main.modes.TimedMode} (60-second countdown). Defaults to
     * {@link main.modes.NormalMode} for unrecognised types.</p>
     *
     * @param modeType the requested mode
     * @return a configured {@link GameMode} instance
     */
    private GameMode createMode(ModeType modeType) {
        switch (modeType) {
            case NORMAL:
                return new NormalMode(10, 2);
            case ENDLESS:
                return new EndlessMode();
            case TIMED:
                return new TimedMode(60);
            default:
                return new NormalMode(10, 2);
        }
    }

    /**
     * Processes a single keystroke from the player.
     *
     * <p>Called by {@code GameScreen} on every key event. The keystroke is compared
     * against the expected next character of every active {@link main.gameplay.WordTarget}.
     * If a match is found the target's progress is advanced; if the target becomes
     * fully completed, the word is scored via {@link ScoreManager#applyCorrectWord},
     * any power-up on the target is activated, and the target is removed. If no
     * target matches, the keystroke is recorded as an error via
     * {@link AccuracyTracker#recordKeystroke(char, char)}. Does nothing if the
     * session is {@code null} or not in {@link GameState#RUNNING}.</p>
     *
     * @param c the character typed by the player
     */
    public void handleKeystroke(char c) {
        if (session == null || session.getState() != GameState.RUNNING) return;

        List<WordTarget> targets = targetManager.getActiveTargets();
        for (WordTarget target : targets) {
            char expected = target.getWord().getText().charAt(target.getProgressIndex());
            if (expected == c) {
                accuracyTracker.recordKeystroke(expected, c);
                target.advanceProgress();
                if (target.isCompleted()) {
                    accuracyTracker.recordWordCorrect();
                    scoreManager.applyCorrectWord(session, target.getWord());
                    scoreManager.recordCorrectWord();
                    if (target.hasSlowdownPowerup()) {
                        scoreManager.activateSlowdown();
                    }
                    if (target.hasExtraLifePowerup()) {
                        session.gainLife();
                    }
                    mode.onWordCorrect(session, target.getWord());
                    targetManager.removeTarget(target);
                }
                return;
            }
        }

        // No target matched this keystroke
        accuracyTracker.recordKeystroke('\0', c);
    }

    /**
     * Advances the game simulation by one timer tick.
     *
     * <p>Called by {@code GameScreen} on every Swing timer event. Responsibilities
     * per tick (in order):
     * <ol>
     *   <li>Accumulate elapsed time (halved in TIMED mode during slowdown).</li>
     *   <li>Advance all active target positions and power-up timers.</li>
     *   <li>Penalise and remove any targets that have escaped the screen.</li>
     *   <li>Spawn a new {@link main.gameplay.WordTarget} when the spawn-rate interval
     *       has elapsed, optionally assigning a power-up based on
     *       {@link #SLOWDOWN_CHANCE} and {@link #EXTRA_LIFE_CHANCE}.</li>
     *   <li>Check whether the mode signals the session is complete; if so, transition
     *       to {@link GameState#GAME_OVER} and clear all targets.</li>
     * </ol>
     * Does nothing if the session is {@code null} or not in {@link GameState#RUNNING}.</p>
     *
     * @param deltaSeconds seconds elapsed since the last tick (typically ~0.016 for 60 Hz)
     */
    public void update(double deltaSeconds) {
        if (session == null || session.getState() != GameState.RUNNING) return;

        // Update elapsed time in milliseconds (slowed in timed mode during slowdown)
        double timeDelta = (scoreManager.isSlowdownActive() && session.getModeType() == ModeType.TIMED)
                ? deltaSeconds * 0.5 : deltaSeconds;
        long elapsed = session.getElapsedTime();
        session.setElapsedTime(elapsed + (long)(timeDelta * 1000));

        double targetDelta = scoreManager.isSlowdownActive() ? deltaSeconds * 0.5 : deltaSeconds;
        targetManager.update(targetDelta);
        scoreManager.update(deltaSeconds);

        // Check for escaped targets
        List<WordTarget> escaped = new ArrayList<>();
        for (WordTarget target : targetManager.getActiveTargets()) {
            if (target.hasEscaped()) {
                escaped.add(target);
            }
        }
        for (WordTarget target : escaped) {
            scoreManager.applyMistake(session);
            scoreManager.resetStreak();
            mode.onWordIncorrect(session, target.getWord());
            targetManager.removeTarget(target);
        }

        // Spawn new target on-demand if enough time has passed
        if (targetManager.getTimeSinceLastSpawn() >= mode.getSpawnRate(session.getLevel())) {
            Difficulty diff = mode.getDifficultyForLevel(session.getLevel());
            Word word = wordRepository.getRandomWord(diff);
            if (word != null) {
                double speed = 1.0;
                double ttl = mode.getTargetTTL(word, session.getLevel());
                WordTarget newTarget = new WordTarget(word, speed, ttl);
                if (random.nextDouble() < SLOWDOWN_CHANCE) {
                    newTarget.setSlowdownPowerup(true);
                } else if (random.nextDouble() < EXTRA_LIFE_CHANCE) {
                    ModeType currentMode = session.getModeType();
                    if ((currentMode == ModeType.NORMAL || currentMode == ModeType.ENDLESS)
                            && session.getLives() < MAX_LIVES_FOR_EXTRA_LIFE) {
                        newTarget.setExtraLifePowerup(true);
                    }
                }
                targetManager.spawnTarget(newTarget);
            } else {
                targetManager.resetSpawnTimer();
            }
        }

        // Check if the mode says the session is over
        if (mode.isSessionComplete(session)) {
            session.setState(GameState.GAME_OVER);
            targetManager.clearAll();
        }
    }

    /**
     * Pauses the current session by transitioning its state to {@link GameState#PAUSED}.
     *
     * <p>Has no effect if the session is {@code null} or is not currently
     * {@link GameState#RUNNING}. Called by {@code GameScreen} when the player
     * triggers the pause action.</p>
     */
    public void pause() {
        if (session != null && session.getState() == GameState.RUNNING) {
            session.setState(GameState.PAUSED);
        }
    }

    /**
     * Resumes a paused session by transitioning its state back to {@link GameState#RUNNING}.
     *
     * <p>Has no effect if the session is {@code null} or is not currently
     * {@link GameState#PAUSED}. Called by {@code GameScreen} when the player
     * dismisses the pause overlay.</p>
     */
    public void resume() {
        if (session != null && session.getState() == GameState.PAUSED) {
            session.setState(GameState.RUNNING);
        }
    }

    /**
     * Ends the current session, computes final statistics, updates the player profile,
     * records a high-score entry, and returns an immutable {@link RunResult}.
     *
     * <p>Steps performed (in order):
     * <ol>
     *   <li>Set session state to {@link GameState#GAME_OVER} and clear all targets.</li>
     *   <li>Calculate WPM from {@link AccuracyTracker#getWordsCorrect()} and elapsed time.</li>
     *   <li>Delegate to {@link GameSession#createRunResult(double, AccuracyTracker)} to
     *       build the {@link RunResult}.</li>
     *   <li>Call {@code PlayerStats#updateStats()} and {@code PlayerStats#updateExtendedStats()}
     *       on the player's profile.</li>
     *   <li>Add a {@link main.persistence.HighScoreEntry} to {@link HighScoreTable} and
     *       persist the table via {@link PersistenceService}.</li>
     * </ol>
     * Returns {@code null} if no session is active.</p>
     *
     * @return the {@link RunResult} for the completed session, or {@code null} if there
     *         is no active session
     */
    public RunResult endSession() {
        if (session == null) return null;
        session.setState(GameState.GAME_OVER);
        targetManager.clearAll();
        double elapsedMinutes = session.getElapsedTime() / 60000.0;
        double wpm = (elapsedMinutes > 0) ? accuracyTracker.getWordsCorrect() / elapsedMinutes : 0;
        RunResult result = session.createRunResult(wpm, accuracyTracker);

        // Update player stats
        PlayerProfile player = session.getPlayer();
        if (player != null) {
            player.getStats().updateStats(
                result.getWpm(),
                result.getAccuracyPercent(),
                accuracyTracker.getWordsCorrect()
            );
            player.getStats().updateExtendedStats(
                accuracyTracker.getErrorCount(),
                session.getElapsedTime(),
                result.getScore(),
                result.getLevelReached(),
                session.getModeType()
            );
        }

        // Record high score
        if (highScoreTable != null && player != null) {
            HighScoreEntry entry = new HighScoreEntry(
                player.getUsername(),
                result.getScore(),
                session.getModeType(),
                System.currentTimeMillis()
            );
            highScoreTable.record(session.getModeType(), entry);
        }

        // Save high scores to disk
        if (persistence != null && highScoreTable != null) {
            persistence.saveHighScores(highScoreTable);
        }

        return result;
    }

    /**
     * Persists the current high-score table to disk without ending the session.
     *
     * <p>Delegates to {@link PersistenceService#saveHighScores(HighScoreTable)}.
     * Does nothing if either {@code persistence} or {@code highScoreTable} is
     * {@code null}. Intended for mid-session or periodic checkpointing.</p>
     */
    public void saveProgress() {
        if (persistence != null && highScoreTable != null) {
            persistence.saveHighScores(highScoreTable);
        }
    }

    /**
     * Returns the active {@link GameSession}, or {@code null} if none has been started.
     *
     * <p>Used by {@code GameScreen} to read HUD data such as score, lives, and level,
     * and to check whether the session has transitioned to {@link GameState#GAME_OVER}.</p>
     *
     * @return the current session, or {@code null}
     */
    public GameSession getSession() {
        return session;
    }

    /**
     * Returns the list of currently active {@link main.gameplay.WordTarget} objects.
     *
     * <p>Delegates to {@link TargetManager#getActiveTargets()}. Called by
     * {@code GameScreen} each repaint cycle to render targets on the game canvas.</p>
     *
     * @return a live list of active word targets; may be empty but never {@code null}
     */
    public List<WordTarget> getActiveTargets() {
        return targetManager.getActiveTargets();
    }

    /**
     * Returns the {@link AccuracyTracker} for the current session.
     *
     * <p>Exposed so that {@code GameScreen} can display live accuracy on the HUD.
     * The tracker is reset at the start of each session via
     * {@link #startNewSession(PlayerProfile, ModeType, int)}.</p>
     *
     * @return the accuracy tracker owned by this engine
     */
    public AccuracyTracker getAccuracyTracker() {
        return accuracyTracker;
    }

    /**
     * Returns the {@link ScoreManager} for the current session.
     *
     * <p>Exposed so that {@code GameScreen} can query power-up states (e.g.,
     * {@link ScoreManager#isDoublePointsActive()}, {@link ScoreManager#isSlowdownActive()})
     * to render visual indicators on the HUD.</p>
     *
     * @return the score manager owned by this engine
     */
    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    /**
     * Returns the active {@link GameMode} implementation for the current session.
     *
     * <p>May be queried by {@code GameScreen} to obtain mode-specific display
     * information or to check mode type without going through the session object.</p>
     *
     * @return the current game mode, or {@code null} if no session has been started
     */
    public GameMode getMode() {
        return mode;
    }
}

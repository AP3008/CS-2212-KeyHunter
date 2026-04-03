package main.modes;

import main.engine.GameSession;
import main.gameplay.Word;

/**
 * Defines the contract that every KeyHunter game mode must fulfil.
 *
 * <p>{@code GameMode} is the central strategy interface of the mode system.  {@code GameEngine}
 * holds a single {@code GameMode} reference obtained from {@code GameEngine.createMode()} and
 * delegates all mode-specific decisions — difficulty selection, spawn timing, word TTL, life
 * management, and session termination — through this interface.  The three concrete
 * implementations are {@link NormalMode}, {@link EndlessMode}, and {@link TimedMode}, each
 * paired with a {@link ModeType} constant that identifies it externally (e.g. in
 * {@code GameSession}, {@code ScoreManager}, and {@code HighScoreTable}).</p>
 *
 * @author
 */
public interface GameMode {

    /**
     * Returns the {@link ModeType} constant that uniquely identifies this mode.
     *
     * <p>Used by {@code GameSession} and {@code ScoreManager} to tag score records and by
     * {@code GameModeSelectScreen} to highlight the currently selected mode.</p>
     *
     * @return the {@link ModeType} for this mode implementation; never {@code null}
     */
    public ModeType getType();

    /**
     * Returns the number of lives the player begins the session with.
     *
     * <p>The returned value is written to {@code GameSession} at session initialisation.
     * {@link NormalMode} and {@link EndlessMode} return {@code 3}; {@link TimedMode} returns
     * {@code 100} because lives are not a meaningful constraint in that mode.</p>
     *
     * @return the initial life count; always a positive integer
     */
    public int getInitialLives();

    /**
     * Selects a {@link Difficulty} tier appropriate for the given level or session progress.
     *
     * <p>Implementations use probabilistic logic based on the current level (or, in
     * {@link EndlessMode}, on cumulative words cleared) to choose among {@link Difficulty#EASY},
     * {@link Difficulty#MEDIUM}, and {@link Difficulty#HARD}.  The returned value is passed to
     * {@code WordRepository.getRandomWord()} to fetch a word of matching complexity, and is also
     * stored on the resulting {@code Word} / {@code WordTarget}.</p>
     *
     * @param level the current session level (1-based); ignored by modes that use word-count
     *              based progression (e.g. {@link EndlessMode})
     * @return the chosen {@link Difficulty}; never {@code null}
     */
    public Difficulty getDifficultyForLevel(int level); // This one should be overrided with int level in signature

    /**
     * Called by {@code GameEngine} each time the player correctly types a word before its TTL
     * expires.
     *
     * <p>Implementations use this hook to advance session state.  {@link NormalMode} increments
     * its per-level word counter and calls {@code GameSession.advanceLevel()} when the threshold
     * is met.  {@link EndlessMode} increments its global word counter to influence spawn rate and
     * TTL.  {@link TimedMode} performs no action here (scoring is delegated to
     * {@code ScoreManager}).</p>
     *
     * @param session the active {@code GameSession}; must not be {@code null}
     * @param word    the {@code Word} that was correctly typed; must not be {@code null}
     */
    public void onWordCorrect(GameSession session, Word word);

    /**
     * Called by {@code GameEngine} each time a word's TTL expires without the player typing it
     * correctly.
     *
     * <p>{@link NormalMode} and {@link EndlessMode} deduct a life via
     * {@code GameSession.loseLife()}.  {@link TimedMode} takes no action because lives are not
     * a constraint in that mode.</p>
     *
     * @param session the active {@code GameSession}; must not be {@code null}
     * @param word    the {@code Word} whose target expired; must not be {@code null}
     */
    public void onWordIncorrect(GameSession session, Word word);

    /**
     * Determines whether the current game session has reached its natural conclusion.
     *
     * <p>Called by {@code GameEngine} on every update tick.  When this method returns
     * {@code true} the engine transitions to the end-of-session flow (score submission,
     * screen transition).  {@link NormalMode} and {@link EndlessMode} complete when
     * {@code session.getLives() <= 0}; {@link TimedMode} completes when
     * {@code session.getElapsedTime()} reaches or exceeds the configured duration.</p>
     *
     * @param session the active {@code GameSession}; must not be {@code null}
     * @return {@code true} if the session is over and {@code GameEngine} should stop the
     *         game loop; {@code false} otherwise
     */
    public boolean isSessionComplete(GameSession session);

    /**
     * Returns the interval, in seconds, between consecutive word spawns for the given level.
     *
     * <p>A smaller value means words appear more frequently.  {@link NormalMode} reduces the
     * interval linearly with level (minimum 1.5 s).  {@link EndlessMode} reduces it with
     * cumulative words cleared (minimum 0.5 s).  {@link TimedMode} returns a fixed 2.5 s
     * regardless of level.  {@code GameEngine} uses this value to schedule its word-spawn
     * timer.</p>
     *
     * @param level the current session level (1-based); may be ignored by some implementations
     * @return spawn interval in seconds; always a positive value
     */
    public double getSpawnRate(int level);

    /**
     * Calculates the time-to-live (TTL), in seconds, for a newly spawned word target.
     *
     * <p>The TTL defines how long a {@code WordTarget} remains on screen before it is
     * considered missed.  Implementations typically base the TTL on the word's character length
     * (longer words get more time) and a multiplier that tightens as the session progresses.
     * {@code GameEngine} starts a countdown for each spawned target using the value returned
     * here.</p>
     *
     * @param word  the {@code Word} that was just spawned; used to derive base time from
     *              {@code word.getText().length()}; must not be {@code null}
     * @param level the current session level (1-based); used by implementations that tighten
     *              TTL with level progression
     * @return TTL in seconds; always a positive value
     */
    public double getTargetTTL(Word word, int level);
}
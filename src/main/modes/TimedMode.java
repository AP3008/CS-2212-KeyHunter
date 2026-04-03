package main.modes;

import main.engine.GameSession;
import main.gameplay.Word;
import java.util.Random;

/**
 * Implements the fixed-duration (60-second) game mode for KeyHunter.
 *
 * <p>In Timed mode the player types as many words as possible within a configurable time limit
 * (defaulted to 60 seconds when instantiated from {@code GameEngine.createMode()}).  Missing a
 * word carries no life penalty — the 100 "lives" returned by {@link #getInitialLives()} are a
 * sentinel value that effectively disables life-based termination.  The session ends exclusively
 * when {@code GameSession.getElapsedTime()} reaches or exceeds the configured duration.</p>
 *
 * <p>Spawn rate is fixed at 2.5 seconds regardless of progress, and difficulty follows a fixed
 * distribution (35 % EASY, 45 % MEDIUM, 20 % HARD).  Scoring is fully delegated to
 * {@code ScoreManager}; neither {@link #onWordCorrect} nor {@link #onWordIncorrect} modify
 * session state directly.</p>
 *
 * <p>This class is instantiated by {@code GameEngine.createMode()} when the session's
 * {@link ModeType} is {@link ModeType#TIMED}.</p>
 *
 * @author
 * @see GameMode
 * @see NormalMode
 * @see EndlessMode
 */
public class TimedMode implements GameMode {

    /**
     * The total session duration in seconds.  When {@code GameSession.getElapsedTime()}
     * (in milliseconds) reaches or exceeds {@code durationSeconds * 1000},
     * {@link #isSessionComplete(GameSession)} returns {@code true}.
     * Typically set to {@code 60} by {@code GameEngine.createMode()}.
     */
    private int durationSeconds;

    /** Shared {@link Random} instance used for probabilistic difficulty selection. */
    private final Random random = new Random();

    /**
     * Constructs a new {@code TimedMode} with the specified session duration.
     *
     * @param durationSeconds the length of the session in seconds (e.g. {@code 60});
     *                        must be a positive value
     */
    public TimedMode(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@link ModeType#TIMED}
     */
    public ModeType getType() {
        return ModeType.TIMED;
    }

    // Lives don't matter in timed mode — player just types until time runs out
    /**
     * {@inheritDoc}
     *
     * <p>Returns {@code 100} as a sentinel value.  Lives are not a meaningful constraint in
     * Timed mode — {@link #onWordIncorrect} takes no action — so this large value ensures the
     * life-exhaustion check in {@link #isSessionComplete} is never triggered.</p>
     *
     * @return {@code 100}
     */
    public int getInitialLives() {
        return 100;
    }

    // Consistent spawn rate stays at 2.5 seconds regardless of level
    /**
     * {@inheritDoc}
     *
     * <p>Returns a fixed spawn interval of {@code 2.5} seconds regardless of the
     * {@code level} argument.  The constant rate keeps gameplay predictable and lets the player
     * focus on accuracy and speed rather than adapting to an escalating challenge.</p>
     *
     * @param level ignored; timed mode uses a fixed spawn interval
     * @return {@code 2.5}
     */
    public double getSpawnRate(int level) {
        return 2.5;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Returns a difficulty drawn from a fixed probability distribution regardless of the
     * {@code level} argument:</p>
     * <ul>
     *   <li>35 % — {@link Difficulty#EASY}</li>
     *   <li>45 % — {@link Difficulty#MEDIUM}</li>
     *   <li>20 % — {@link Difficulty#HARD}</li>
     * </ul>
     *
     * <p>The returned value is passed to {@code WordRepository.getRandomWord()} to fetch a
     * word of matching complexity.</p>
     *
     * @param level ignored; timed mode uses a fixed distribution independent of level
     * @return the randomly chosen {@link Difficulty}; never {@code null}
     */
    // 35% EASY, 45% MEDIUM, 20% HARD — fixed distribution
    public Difficulty getDifficultyForLevel(int level) {
        int roll = random.nextInt(100);
        if (roll < 35) {
            return Difficulty.EASY;
        } else if (roll < 80) {
            return Difficulty.MEDIUM;
        } else {
            return Difficulty.HARD;
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>No action is taken here.  Point tracking for correctly typed words is fully handled
     * by {@code ScoreManager} and does not require any state change within this mode
     * implementation.</p>
     *
     * @param session the active {@code GameSession}; must not be {@code null}
     * @param word    the {@code Word} that was correctly typed; must not be {@code null}
     */
    public void onWordCorrect(GameSession session, Word word) {
        // Nothing — ScoreManager handles points
    }

    /**
     * {@inheritDoc}
     *
     * <p>No action is taken here.  Because lives are not a constraint in Timed mode, a missed
     * word has no mechanical consequence beyond what {@code ScoreManager} may record.
     * {@code GameSession.loseLife()} is intentionally not called.</p>
     *
     * @param session the active {@code GameSession}; must not be {@code null}
     * @param word    the {@code Word} whose target expired; must not be {@code null}
     */
    public void onWordIncorrect(GameSession session, Word word) {
        // Nothing — no lives to lose in timed mode
        // Everything will be handled by scoring manager
    }

    // Generous TTL since there are no life penalties in timed mode
    /**
     * {@inheritDoc}
     *
     * <p>The base TTL is {@code word.getText().length() * 0.8 + 2.0} seconds, multiplied by a
     * generous fixed factor of {@code 1.2}.  No level-based or progress-based tightening is
     * applied because there is no life penalty for missing a word in this mode.</p>
     *
     * @param word  the spawned {@code Word}; its text length drives the base TTL
     * @param level ignored; timed mode uses a fixed TTL multiplier
     * @return TTL in seconds; always positive
     */
    public double getTargetTTL(Word word, int level) {
        double baseTTL = word.getText().length() * 0.8 + 2.0;
        return baseTTL * 1.2;
    }

    /**
     * {@inheritDoc}
     *
     * <p>The session is considered complete when {@code GameSession.getElapsedTime()}
     * (milliseconds since session start) reaches or exceeds
     * {@code durationSeconds * 1000}.  Life count is irrelevant; it is always near its
     * initial value of {@code 100}.</p>
     *
     * @param session the active {@code GameSession}; must not be {@code null}
     * @return {@code true} when elapsed time has reached the configured duration;
     *         {@code false} otherwise
     */
    public boolean isSessionComplete(GameSession session) {
        return session.getElapsedTime() >= durationSeconds * 1000L;
    }

}

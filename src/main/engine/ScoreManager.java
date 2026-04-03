package main.engine;

import main.gameplay.Word;

/**
 * Manages score calculation, consecutive-word streaks, and timed power-ups for a
 * game session in KeyHunter.
 *
 * <p>A single {@code ScoreManager} instance is owned by {@link GameEngine} and is
 * reset at the start of every session via {@link #reset()}. On each successful
 * word completion {@link GameEngine#handleKeystroke(char)} calls
 * {@link #applyCorrectWord(GameSession, Word)} to add points and
 * {@link #recordCorrectWord()} to advance the streak counter. When a word escapes
 * the screen, {@link GameEngine#update(double)} calls {@link #applyMistake(GameSession)}
 * and {@link #resetStreak()}. Power-up timers are ticked by
 * {@link #update(double)}, which is itself called by {@link GameEngine#update(double)}
 * once per frame.</p>
 *
 * <p>Two timed power-ups are supported:
 * <ul>
 *   <li><b>Double points</b> — activated automatically after a streak of
 *       {@link #STREAK_THRESHOLD} consecutive correct words; lasts
 *       {@link #POWER_UP_DURATION} seconds.</li>
 *   <li><b>Slowdown</b> — activated when a target carrying the slowdown power-up is
 *       completed (via {@link #activateSlowdown()}); lasts {@link #SLOWDOWN_DURATION}
 *       seconds and halves target movement speed and (in Timed mode) the clock rate
 *       in {@link GameEngine#update(double)}.</li>
 * </ul></p>
 *
 * @author
 */
public class ScoreManager {

    /** Base points awarded per character of the completed word, before any multiplier. */
    private int pointsPerChar;

    /**
     * Point delta applied to the session score when a word escapes. Stored as a
     * negative value so that {@link GameSession#addScore(int)} subtracts it.
     */
    private int mistakePenalty;

    /** Whether the double-points power-up is currently active. */
    private boolean doublePointsActive;

    /** Seconds remaining on the double-points power-up; 0 when inactive. */
    private double doublePointsRemaining;

    /** Whether the slowdown power-up is currently active. */
    private boolean slowdownActive;

    /** Seconds remaining on the slowdown power-up; 0 when inactive. */
    private double slowdownRemaining;

    /** Number of consecutively completed correct words since the last mistake or streak reset. */
    private int currentStreak;

    /**
     * Number of consecutive correct words required to activate the double-points power-up.
     * Currently set to 10.
     */
    private static final int STREAK_THRESHOLD = 10;

    /**
     * Duration in seconds of the double-points power-up once activated.
     * Currently set to 10.0 seconds.
     */
    private static final double POWER_UP_DURATION = 10.0;

    /**
     * Duration in seconds of the slowdown power-up once activated.
     * Currently set to 5.0 seconds.
     */
    private static final double SLOWDOWN_DURATION = 5.0;

    /**
     * Constructs a new {@code ScoreManager} with the given scoring parameters.
     *
     * <p>Called once by {@link GameEngine} during construction with
     * {@code pointsPerChar = 10}, {@code mistakePenalty = -5}, and
     * {@code doublePointsActive = false}.</p>
     *
     * @param pointsPerChar       base points per character of a correctly typed word
     * @param mistakePenalty      points delta when a word escapes (typically negative)
     * @param doublePointsActive  initial state of the double-points power-up
     */
    public ScoreManager(int pointsPerChar, int mistakePenalty, boolean doublePointsActive){
        this.pointsPerChar = pointsPerChar;
        this.mistakePenalty = mistakePenalty;
        this.doublePointsActive = doublePointsActive;
        this.doublePointsRemaining = 0.0;
        this.slowdownActive = false;
        this.slowdownRemaining = 0.0;
        this.currentStreak = 0;
    }

    /**
     * Awards points to the session for a correctly completed word.
     *
     * <p>Points are calculated as {@code pointsPerChar * word.length()}, doubled
     * when the double-points power-up is active. Delegates to
     * {@link GameSession#addScore(int)}. Called by {@link GameEngine#handleKeystroke(char)}
     * immediately after a {@link main.gameplay.WordTarget} is marked complete.</p>
     *
     * @param session the current game session whose score is updated
     * @param word    the word that was correctly completed; its length determines the base score
     */
    public void applyCorrectWord(GameSession session, Word word){
        int points = this.pointsPerChar * word.getText().length();
        if (doublePointsActive) points *= 2;
        session.addScore(points);
    }

    /**
     * Applies the mistake penalty to the session score when a word escapes the screen.
     *
     * <p>Delegates to {@link GameSession#addScore(int)} with the (negative)
     * {@code mistakePenalty} value. Called by {@link GameEngine#update(double)}
     * for each escaped {@link main.gameplay.WordTarget}.</p>
     *
     * @param session the current game session whose score is penalised
     */
    public void applyMistake(GameSession session){
        session.addScore(mistakePenalty);
    }

    /**
     * Increments the consecutive-correct-word streak and activates double-points
     * when the streak reaches {@link #STREAK_THRESHOLD}.
     *
     * <p>Called by {@link GameEngine#handleKeystroke(char)} after
     * {@link #applyCorrectWord(GameSession, Word)} whenever a target is completed.
     * Once the streak triggers the power-up the streak counter resets to zero.
     * The power-up is not re-triggered while it is already active.</p>
     */
    public void recordCorrectWord() {
        currentStreak++;
        if (currentStreak >= STREAK_THRESHOLD && !doublePointsActive) {
            activateDoublePoints(POWER_UP_DURATION);
            currentStreak = 0;
        }
    }

    /**
     * Resets the consecutive-correct-word streak to zero.
     *
     * <p>Called by {@link GameEngine#update(double)} each time a
     * {@link main.gameplay.WordTarget} escapes the screen, preventing the player from
     * accumulating a streak across mistakes.</p>
     */
    public void resetStreak() {
        currentStreak = 0;
    }

    /**
     * Activates the double-points power-up for the specified duration.
     *
     * <p>Private helper called by {@link #recordCorrectWord()} when the streak
     * threshold is reached. Sets {@code doublePointsActive} to {@code true} and
     * initialises the countdown timer.</p>
     *
     * @param durationSeconds how long (in seconds) the double-points effect lasts
     */
    private void activateDoublePoints(double durationSeconds) {
        doublePointsActive = true;
        doublePointsRemaining = durationSeconds;
    }

    /**
     * Activates the slowdown power-up for {@link #SLOWDOWN_DURATION} seconds.
     *
     * <p>Called by {@link GameEngine#handleKeystroke(char)} when a completed
     * {@link main.gameplay.WordTarget} carries the slowdown power-up flag. While
     * active, {@link GameEngine#update(double)} halves the movement speed of all
     * targets and (in Timed mode) the rate at which the session clock advances.</p>
     */
    public void activateSlowdown() {
        slowdownActive = true;
        slowdownRemaining = SLOWDOWN_DURATION;
    }

    /**
     * Advances the power-up countdown timers by one frame.
     *
     * <p>Called by {@link GameEngine#update(double)} once per game tick. Decrements
     * {@code doublePointsRemaining} and {@code slowdownRemaining} by
     * {@code deltaSeconds}, deactivating each power-up when its timer reaches zero.</p>
     *
     * @param deltaSeconds seconds elapsed since the last tick
     */
    public void update(double deltaSeconds) {
        if (doublePointsActive) {
            doublePointsRemaining -= deltaSeconds;
            if (doublePointsRemaining <= 0) {
                doublePointsActive = false;
                doublePointsRemaining = 0.0;
            }
        }
        if (slowdownActive) {
            slowdownRemaining -= deltaSeconds;
            if (slowdownRemaining <= 0) {
                slowdownActive = false;
                slowdownRemaining = 0.0;
            }
        }
    }

    /**
     * Resets all power-up states and the streak counter to their initial values.
     *
     * <p>Called by {@link GameEngine#startNewSession(main.account.PlayerProfile, main.modes.ModeType, int)}
     * at the beginning of each new session so that power-up and streak state from
     * a previous session does not carry over.</p>
     */
    public void reset() {
        doublePointsActive = false;
        doublePointsRemaining = 0.0;
        slowdownActive = false;
        slowdownRemaining = 0.0;
        currentStreak = 0;
    }

    /**
     * Returns whether the double-points power-up is currently active.
     *
     * <p>Queried by {@link GameEngine} (implicitly through {@code doublePointsActive})
     * inside {@link #applyCorrectWord(GameSession, Word)}, and exposed via
     * {@link GameEngine#getScoreManager()} so {@code GameScreen} can render a
     * double-points indicator on the HUD.</p>
     *
     * @return {@code true} if double points are currently being applied
     */
    public boolean isDoublePointsActive() {
        return doublePointsActive;
    }

    /**
     * Returns whether the slowdown power-up is currently active.
     *
     * <p>Read by {@link GameEngine#update(double)} to decide whether to halve target
     * speed and (in Timed mode) the clock rate. Also exposed via
     * {@link GameEngine#getScoreManager()} so {@code GameScreen} can render a
     * slowdown indicator on the HUD.</p>
     *
     * @return {@code true} if the slowdown effect is currently applied
     */
    public boolean isSlowdownActive() {
        return slowdownActive;
    }

    /**
     * Returns the current consecutive-correct-word streak count.
     *
     * <p>Exposed via {@link GameEngine#getScoreManager()} so {@code GameScreen} can
     * display the live streak counter on the HUD. Resets to zero after reaching
     * {@link #STREAK_THRESHOLD} (triggering double points) or when a word escapes.</p>
     *
     * @return the current streak count (always &ge; 0)
     */
    public int getStreak() {
        return currentStreak;
    }
}

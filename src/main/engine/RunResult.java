package main.engine;

import main.modes.ModeType;

/**
 * Immutable snapshot of the results for a completed game session in KeyHunter.
 *
 * <p>A {@code RunResult} is produced by {@link GameSession#createRunResult(double, AccuracyTracker)}
 * at the end of every session and is returned from {@link GameEngine#endSession()}.
 * The result is then consumed by end-of-session UI screens such as
 * {@code GameOverScreen}, {@code CongratulationsScreen}, and {@code LevelCompleteScreen}
 * to display performance metrics, and by {@code PlayerStats#updateStats()} to persist
 * lifetime statistics to the player's profile.</p>
 *
 * @author
 */
public class RunResult {

    /** The game mode that was played (NORMAL, ENDLESS, or TIMED). */
    private ModeType modeType;

    /** The player's total score for the session. */
    private int score;

    /** Words typed per minute over the session. */
    private double wpm;

    /** Percentage of keystrokes that were correct (0–100). */
    private double accuracyPercent;

    /** Total number of incorrect keystrokes recorded by {@link AccuracyTracker}. */
    private int errors;

    /** Total elapsed play time in seconds. */
    private int durationSeconds;

    /** The highest level reached during the session, capped at 10. */
    private int levelReached;

    /**
     * Constructs a fully populated {@code RunResult}.
     *
     * <p>Instances are normally created only by {@link GameSession#createRunResult(double, AccuracyTracker)};
     * callers should not need to instantiate this class directly.</p>
     *
     * @param modeType        the game mode that was played
     * @param score           the final score
     * @param wpm             words per minute achieved
     * @param accuracyPercent percentage of correct keystrokes (0–100)
     * @param errors          total number of incorrect keystrokes
     * @param durationSeconds total session duration in seconds
     * @param levelReached    highest level reached (capped at 10)
     */
    public RunResult(ModeType modeType, int score, double wpm, double accuracyPercent, int errors, int durationSeconds, int levelReached){
        this.modeType = modeType; 
        this.score = score; 
        this.wpm = wpm; 
        this.accuracyPercent = accuracyPercent; 
        this.errors = errors; 
        this.durationSeconds = durationSeconds; 
        this.levelReached = levelReached; 
    }

    /**
     * Returns the player's total score for this session.
     *
     * <p>Read by {@code GameOverScreen}, {@code CongratulationsScreen},
     * {@code LevelCompleteScreen}, and {@code PlayerStats#updateStats()} to display
     * or persist the score.</p>
     *
     * @return the final score
     */
    public int getScore(){
        return score;
    }

    /**
     * Returns the words-per-minute rate achieved during this session.
     *
     * <p>Calculated in {@link GameEngine#endSession()} as
     * {@code wordsCorrect / elapsedMinutes} and passed to
     * {@link GameSession#createRunResult(double, AccuracyTracker)}.</p>
     *
     * @return words per minute, or {@code 0.0} if no time elapsed
     */
    public double getWpm(){
        return wpm;
    }

    /**
     * Returns the keystroke accuracy percentage for this session.
     *
     * <p>Sourced from {@link AccuracyTracker#getAccuracyPercent()} at session end.
     * Displayed on end-of-session screens and stored via
     * {@code PlayerStats#updateStats()}.</p>
     *
     * @return accuracy as a value between {@code 0.0} and {@code 100.0}
     */
    public double getAccuracyPercent(){
        return accuracyPercent;
    }

    /**
     * Returns the total number of incorrect keystrokes recorded during this session.
     *
     * <p>Sourced from {@link AccuracyTracker#getErrorCount()} at session end.</p>
     *
     * @return the total error count
     */
    public int getErrors(){
        return errors;
    }

    /**
     * Returns the total play duration of this session in seconds.
     *
     * <p>Derived from {@link GameSession#getElapsedTime()} (milliseconds) divided by
     * 1000. In Timed mode, the elapsed time may advance at half-speed during a
     * slowdown power-up.</p>
     *
     * @return session duration in whole seconds
     */
    public int getDurationInSeconds(){
        return durationSeconds;
    }

    /**
     * Returns the highest level reached during this session, capped at 10.
     *
     * <p>The cap is applied inside {@link GameSession#createRunResult(double, AccuracyTracker)}
     * using {@code Math.min(level, 10)}.</p>
     *
     * @return level reached (1–10)
     */
    public int getLevelReached(){
        return levelReached;
    }

    /**
     * Returns the game mode that was active during this session.
     *
     * <p>Used by end-of-session screens to tailor the results display, and by
     * {@code PlayerStats#updateExtendedStats()} to categorise per-mode statistics.</p>
     *
     * @return the {@link ModeType} of this session
     */
    public ModeType getMode(){
        return modeType;
    }
}
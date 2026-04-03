package main.engine;

/**
 * Tracks keystroke and word-completion accuracy for a single game session. 
 *
 * <p>An {@code AccuracyTracker} instance is owned by {@link GameEngine} and is reset
 * at the start of every new session via {@link #reset()}. {@link GameEngine#handleKeystroke(char)}
 * calls {@link #recordKeystroke(char, char)} on every player key event, and
 * {@link #recordWordCorrect()} whenever a {@link main.gameplay.WordTarget} is fully
 * completed. At session end, {@link GameEngine#endSession()} reads
 * {@link #getAccuracyPercent()}, {@link #getErrorCount()}, and {@link #getWordsCorrect()}
 * to build the {@link RunResult} and update the player's
 * {@link main.account.PlayerProfile}.</p>
 *
 * @author Adam Porbanderwalla
 * @see GameEngine
 * @see RunResult
 */
public class AccuracyTracker {

    /** Total number of keystrokes recorded this session (correct + incorrect). */
    private int typedChars;

    /** Number of keystrokes where the typed character matched the expected character. */
    private int correctChars;

    /** Number of keystrokes where the typed character did not match the expected character. */
    private int errorCount;

    /** Number of words fully typed correctly this session; used to compute WPM in {@link GameEngine#endSession()}. */
    private int wordsCorrect;

    /**
     * Constructs a new {@code AccuracyTracker} with all counters initialised to zero.
     *
     * <p>Called once by {@link GameEngine} during construction. Use {@link #reset()}
     * to clear counters between sessions rather than creating a new instance.</p>
     */
    public AccuracyTracker(){
        this.typedChars = 0;
        this.correctChars = 0;
        this.errorCount = 0;
        this.wordsCorrect = 0;
    }

    /**
     * Resets all accuracy counters to zero.
     *
     * <p>Called by {@link GameEngine#startNewSession(main.account.PlayerProfile, main.modes.ModeType, int)}
     * at the beginning of each new game session so that statistics from previous
     * sessions do not bleed into the current one.</p>
     */
    public void reset(){
        this.typedChars = 0;
        this.correctChars = 0;
        this.errorCount = 0;
        this.wordsCorrect = 0;
    }

    /**
     * Records the outcome of a single keystroke.
     *
     * <p>Called by {@link GameEngine#handleKeystroke(char)} for every key event.
     * When a target character matches the player's input, pass the expected character
     * as both arguments. When no target matches (an erroneous keystroke), pass
     * {@code '\0'} as {@code expected} and the actual typed character as
     * {@code actual}.</p>
     *
     * @param expected the character the player was supposed to type; {@code '\0'}
     *                 signals a keystroke that matched no active target
     * @param actual   the character the player actually typed
     */
    public void recordKeystroke(char expected, char actual){
        typedChars += 1;
        if (expected == actual){
            correctChars += 1;
        } else {
            errorCount += 1;
        }
    }

    /**
     * Returns the keystroke accuracy as a percentage.
     *
     * <p>Computed as {@code 100 * correctChars / typedChars}. Returns {@code 0.0}
     * if no keystrokes have been recorded yet. Read by
     * {@link GameSession#createRunResult(double, AccuracyTracker)} and
     * {@code GameScreen} to display live accuracy on the HUD.</p>
     *
     * @return accuracy percentage in the range [0.0, 100.0]
     */
    public double getAccuracyPercent(){
        if (typedChars == 0) return 0.0;
        return 100.0 * correctChars / typedChars;
    }

    /**
     * Returns the total number of incorrect keystrokes recorded this session.
     *
     * <p>Read by {@link GameSession#createRunResult(double, AccuracyTracker)} to
     * populate {@link RunResult#getErrors()} and by {@link GameEngine#endSession()}
     * to update {@code PlayerStats}.</p>
     *
     * @return the error count (always &ge; 0)
     */
    public int getErrorCount(){
        return errorCount;
    }

    /**
     * Increments the count of fully and correctly completed words by one.
     *
     * <p>Called by {@link GameEngine#handleKeystroke(char)} after a
     * {@link main.gameplay.WordTarget} is marked as completed. The running total is
     * used by {@link GameEngine#endSession()} to calculate the WPM figure stored in
     * {@link RunResult}.</p>
     */
    public void recordWordCorrect(){
        wordsCorrect += 1;
    }

    /**
     * Returns the number of words fully and correctly typed this session.
     *
     * <p>Used by {@link GameEngine#endSession()} as the numerator when computing
     * words-per-minute, and forwarded to {@code PlayerStats#updateStats()} for
     * lifetime word-count tracking.</p>
     *
     * @return the count of correctly completed words (always &ge; 0)
     */
    public int getWordsCorrect(){
        return wordsCorrect;
    }
}
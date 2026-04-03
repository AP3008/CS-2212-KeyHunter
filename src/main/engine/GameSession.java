package main.engine;

import main.account.PlayerProfile;
import main.modes.ModeType;

/**
 * Holds all mutable state for a single game session in KeyHunter.
 *
 * <p>A {@code GameSession} is created and owned by {@link GameEngine#startNewSession(PlayerProfile, ModeType, int)}.
 * It tracks the current player, game mode, level, score, remaining lives, elapsed
 * time, and the overall {@link GameState}. The engine and its delegated components
 * ({@link ScoreManager}, {@link AccuracyTracker}) mutate this object throughout the
 * session. At the end of the session {@link #createRunResult(double, AccuracyTracker)}
 * packages the data into an immutable {@link RunResult} for consumption by
 * {@code GameOverScreen}, {@code CongratulationsScreen}, {@code LevelCompleteScreen},
 * and {@code PlayerStats#updateStats()}.</p>
 *
 * @author
 */
public class GameSession {

    /** The player whose profile is updated at the end of the session. */
    private PlayerProfile player;

    /** The game mode being played (NORMAL, ENDLESS, or TIMED). */
    private ModeType modeType;

    /** The current level within the session; starts at {@code startingLevel}. */
    private int level = 1;

    /** The running score; never falls below zero (clamped in {@link #addScore(int)}). */
    private int score = 0;

    /** Remaining lives; default is 3, overridden by {@link GameEngine} per mode. */
    private int lives = 3;

    /**
     * Current lifecycle state of the session.
     * Managed via {@link #setState(GameState)} by {@link GameEngine}.
     */
    private GameState state;

    /** Total elapsed play time in milliseconds; updated each tick by {@link GameEngine#update(double)}. */
    private long elapsedTime = 0;

    /**
     * Constructs a new {@code GameSession} in the {@link GameState#RUNNING} state.
     *
     * <p>Called exclusively by {@link GameEngine#startNewSession(PlayerProfile, ModeType, int)}.
     * Lives are subsequently overridden by {@link GameEngine} to match the mode's
     * initial life count via {@link #setLives(int)}.</p>
     *
     * @param player        the player whose profile will be updated on session end
     * @param modeType      the game mode (NORMAL, ENDLESS, or TIMED)
     * @param startingLevel the level at which the session begins (usually 1)
     */
    public GameSession(PlayerProfile player, ModeType modeType, int startingLevel){
        this.player = player; 
        this.modeType = modeType; 
        level = startingLevel; 
        this.state = GameState.RUNNING; 
    }

    /**
     * Adds the given point value to the current score, clamping to zero if the
     * result would be negative.
     *
     * <p>Called by {@link ScoreManager#applyCorrectWord(GameSession, main.gameplay.Word)}
     * on a successful word completion and by {@link ScoreManager#applyMistake(GameSession)}
     * (with a negative value) when a word escapes.</p>
     *
     * @param points the points to add; may be negative for penalties
     */
    public void addScore(int points){
        this.score += points;
        if (this.score < 0) this.score = 0;
    }

    /**
     * Decrements the remaining life count by one, down to a minimum of zero.
     *
     * <p>Called by {@link GameEngine} (via {@link main.modes.GameMode#onWordIncorrect})
     * when a word escapes the screen in modes that use lives.</p>
     */
    public void loseLife(){
        if (this.lives > 0) this.lives -= 1;
    }

    /**
     * Increments the remaining life count by one.
     *
     * <p>Called by {@link GameEngine#handleKeystroke(char)} when a completed
     * {@link main.gameplay.WordTarget} carries an extra-life power-up.</p>
     */
    public void gainLife(){
        this.lives += 1;
    }

    /**
     * Sets the current {@link GameState} of this session.
     *
     * <p>Used by {@link GameEngine} to transition between {@code RUNNING},
     * {@code PAUSED}, and {@code GAME_OVER}.</p>
     *
     * @param state the new game state
     */
    public void setState(GameState state){
        this.state = state;
    }

    /**
     * Returns the current {@link GameState} of this session.
     *
     * <p>Checked by {@link GameEngine#handleKeystroke(char)} and
     * {@link GameEngine#update(double)} before processing any input or logic.</p>
     *
     * @return the current state
     */
    public GameState getState(){
        return this.state;
    }

    /**
     * Increments the current level by one.
     *
     * <p>Called by {@link main.modes.GameMode} implementations (e.g., {@code NormalMode})
     * when the conditions to advance a level have been met.</p>
     */
    public void advanceLevel(){
        this.level += 1;
    }

    /**
     * Resets the session to its initial in-progress state.
     *
     * <p>Resets score to 0, lives to 3, state to {@link GameState#RUNNING}, and
     * elapsed time to 0. Called by {@link GameEngine#startNewSession(PlayerProfile, ModeType, int)}
     * indirectly through creation of a fresh {@code GameSession}.</p>
     */
    public void reset(){
        this.score = 0;
        this.lives = 3;
        this.state = GameState.RUNNING;
        this.elapsedTime = 0;
    }

    /**
     * Returns the {@link main.account.PlayerProfile} associated with this session.
     *
     * <p>Used by {@link GameEngine#endSession()} to update the player's lifetime
     * statistics and persist a high-score entry.</p>
     *
     * @return the player's profile
     */
    public PlayerProfile getPlayer(){
        return this.player;
    }

    /**
     * Returns the current score accumulated during this session.
     *
     * <p>Displayed on the HUD in {@code GameScreen} and included in the
     * {@link RunResult} produced by {@link #createRunResult(double, AccuracyTracker)}.</p>
     *
     * @return the current score (always &ge; 0)
     */
    public int getScore(){
        return this.score;
    }

    /**
     * Directly sets the number of remaining lives.
     *
     * <p>Called by {@link GameEngine#startNewSession(PlayerProfile, ModeType, int)}
     * immediately after construction to apply the mode's initial life count.</p>
     *
     * @param lives the number of lives to set
     */
    public void setLives(int lives){
        this.lives = lives;
    }

    /**
     * Returns the number of remaining lives.
     *
     * <p>Checked by {@link GameEngine} when deciding whether to grant an extra-life
     * power-up (only if lives are below {@code MAX_LIVES_FOR_EXTRA_LIFE}).</p>
     *
     * @return remaining lives
     */
    public int getLives(){
        return this.lives;
    }

    /**
     * Returns the current level number.
     *
     * <p>Used by {@link GameEngine#update(double)} to determine spawn rate, word
     * difficulty, and target time-to-live via the active {@link main.modes.GameMode}.</p>
     *
     * @return the current level (1-based)
     */
    public int getLevel(){
        return this.level;
    }

    /**
     * Returns the total elapsed play time for this session in milliseconds.
     *
     * <p>Updated every tick by {@link GameEngine#update(double)}. In Timed mode
     * the delta is halved while a slowdown power-up is active, effectively
     * slowing the countdown.</p>
     *
     * @return elapsed time in milliseconds
     */
    public long getElapsedTime(){
        return this.elapsedTime;
    }

    /**
     * Sets the total elapsed play time for this session in milliseconds.
     *
     * <p>Called by {@link GameEngine#update(double)} on every game tick to
     * accumulate time.</p>
     *
     * @param newElapsedTime the new elapsed time in milliseconds
     */
    public void setElapsedTime(long newElapsedTime){
        this.elapsedTime = newElapsedTime;
    }

    /**
     * Returns the {@link ModeType} for this session.
     *
     * <p>Read by {@link GameEngine#update(double)} to apply mode-specific logic
     * (e.g., halving elapsed-time accumulation in Timed mode during a slowdown),
     * and included in the {@link RunResult}.</p>
     *
     * @return the mode type of this session
     */
    public ModeType getModeType(){
        return this.modeType;
    }

    /**
     * Creates and returns an immutable {@link RunResult} snapshot of this session.
     *
     * <p>Called by {@link GameEngine#endSession()} after marking the session as
     * {@link GameState#GAME_OVER}. The level is capped at 10 before being stored.
     * The resulting {@link RunResult} is consumed by {@code GameOverScreen},
     * {@code CongratulationsScreen}, {@code LevelCompleteScreen}, and
     * {@code PlayerStats#updateStats()}.</p>
     *
     * @param wpm      words per minute, pre-calculated by {@link GameEngine#endSession()}
     * @param accuracy the {@link AccuracyTracker} owned by {@link GameEngine}, used
     *                 to retrieve accuracy percentage and error count
     * @return an immutable {@link RunResult} for this session
     */
    public RunResult createRunResult(double wpm, AccuracyTracker accuracy){
        int timeSeconds = (int)(elapsedTime / 1000);
        int cappedLevel = Math.min(level, 10);
        RunResult rr = new RunResult(this.modeType, this.score, wpm, accuracy.getAccuracyPercent(), accuracy.getErrorCount(), timeSeconds, cappedLevel);
        return rr;
    }
}



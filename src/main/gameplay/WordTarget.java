package main.gameplay;

/**
 * Represents an active word target currently displayed on the game screen.
 *
 * <p>A {@code WordTarget} wraps a {@link Word} and augments it with all state needed
 * to track its lifetime in a game round: the player's current typing position
 * ({@link #progressIndex}), the time the target has been alive ({@link #timeAlive}),
 * its time-to-live ({@link #ttl}), and optional power-up flags.
 *
 * <p>Lifecycle:
 * <ol>
 *   <li>Created by {@code GameEngine} / {@code TargetManager.spawnTarget()} using a
 *       {@link Word} from {@link WordRepository}.</li>
 *   <li>Added to {@link TargetManager}'s active-target list and rendered by
 *       {@code GameScreen} with a corresponding {@code BirdSprite}.</li>
 *   <li>Ticked every game frame via {@link #update(double)}.</li>
 *   <li>Removed from {@link TargetManager} when either {@link #isCompleted()} returns
 *       {@code true} (player finished typing) or {@link #hasEscaped()} returns
 *       {@code true} (TTL expired).</li>
 * </ol>
 *
 * @author
 */
public class WordTarget{

    /** The underlying word the player must type. Supplied by {@link WordRepository}. */
    private Word word;

    /**
     * Zero-based index of the next character the player must type.
     * Incremented by {@link #advanceProgress()} on each correct keystroke.
     */
    private int progressIndex;

    /**
     * Whether this target has escaped (i.e. its TTL expired before the player
     * completed it). Set to {@code true} by {@link #markEscaped()}.
     */
    private boolean escaped;

    /** Accumulated time in seconds since this target was spawned. */
    private double timeAlive;

    /** Maximum time in seconds this target may remain on screen before escaping. */
    private double ttl;

    /**
     * Whether this target carries a slowdown power-up. When {@code true}, completing
     * the word triggers a game-speed reduction in {@code GameEngine}.
     */
    private boolean hasSlowdownPowerup;

    /**
     * Whether this target carries an extra-life power-up. When {@code true}, completing
     * the word grants the player an additional life via {@code GameEngine}.
     */
    private boolean hasExtraLifePowerup;

    /**
     * Constructs a new {@code WordTarget} for the given word.
     *
     * <p>Called by {@code GameEngine} / {@code TargetManager.spawnTarget()} after
     * obtaining a {@link Word} from {@link WordRepository#getRandomWord(main.modes.Difficulty)}.
     * The resulting target is immediately added to {@link TargetManager}'s active list
     * and a {@code BirdSprite} is created in {@code GameScreen} for rendering.
     *
     * @param word  the {@link Word} this target represents; must not be {@code null}
     * @param speed the initial movement speed of the corresponding {@code BirdSprite}
     *              (stored externally in the sprite; not used directly by this class)
     * @param ttl   the time-to-live in seconds; once {@link #timeAlive} reaches this
     *              value the target will be marked as escaped
     */
    public WordTarget(Word word, double speed, double ttl) {
        this.word = word;
        this.ttl = ttl;
        this.progressIndex = 0;
        this.escaped = false;
        this.timeAlive = 0.0;
        this.hasSlowdownPowerup = false;
        this.hasExtraLifePowerup = false;
    }

    /**
     * Returns the {@link Word} wrapped by this target.
     *
     * <p>Used by {@code GameScreen} / {@code BirdSprite} to retrieve the display text,
     * and by {@code GameEngine} when processing player keystrokes.
     *
     * @return the non-null {@link Word} associated with this target
     */
    public Word getWord() {
        return word;
    }

    /**
     * Returns the current typing progress index.
     *
     * <p>The index is zero-based and represents the number of characters the player
     * has correctly typed so far. Used by {@code GameScreen} / {@code BirdSprite} to
     * split the word into a typed prefix and a remaining suffix for display.
     *
     * @return the number of characters correctly typed, in the range
     *         {@code [0, word.getText().length()]}
     */
    public int getProgressIndex() {
        return progressIndex;
    }

    /**
     * Returns whether this target has escaped.
     *
     * <p>A target escapes when its {@link #timeAlive} reaches or exceeds its
     * {@link #ttl} before the player completes it. Checked by {@link TargetManager}
     * and {@code GameEngine} each frame to deduct a life and remove the target.
     *
     * @return {@code true} if the target has escaped; {@code false} otherwise
     */
    public boolean hasEscaped() {
        return escaped;
    }

    /**
     * Marks this target as escaped.
     *
     * <p>Called internally by {@link #update(double)} when {@link #timeAlive} meets
     * or exceeds {@link #ttl}. Private to enforce that escape logic is driven solely
     * by the time-based update cycle.
     */
    private void markEscaped() {
        escaped = true;
    }

    /**
     * Advances the typing progress by one character.
     *
     * <p>Called by {@code GameEngine} each time the player correctly types the next
     * expected character of this target's word. Has no effect if the word is already
     * fully typed ({@link #isCompleted()} is {@code true}).
     */
    public void advanceProgress() {
        if (progressIndex < word.getText().length()){
            progressIndex++;
        }
    }

    /**
     * Returns whether the player has finished typing the entire word.
     *
     * <p>Checked by {@code GameEngine} after each successful keystroke. When
     * {@code true}, {@code GameEngine} awards points, applies any power-up, and
     * instructs {@link TargetManager} to remove this target via
     * {@link TargetManager#removeTarget(WordTarget)}.
     *
     * @return {@code true} if {@link #progressIndex} has reached the end of the word;
     *         {@code false} otherwise
     */
    public boolean isCompleted(){
        return progressIndex >= word.getText().length();
    }

    /**
     * Updates this target's lifetime and checks for escape.
     *
     * <p>Called every game frame by {@link TargetManager#update(double)} with the
     * elapsed time since the last frame. Accumulates time into {@link #timeAlive} and
     * triggers {@link #markEscaped()} if the TTL has been exceeded.
     *
     * @param deltaSeconds the time elapsed since the last frame, in seconds; must be
     *                     non-negative
     */
    public void update(double deltaSeconds) {
        timeAlive += deltaSeconds;
        if (timeAlive >= ttl && !escaped) {
            markEscaped();
        }
    }

    /**
     * Returns the total time in seconds this target has been alive.
     *
     * <p>Used by {@code GameScreen} / {@code BirdSprite} to calculate the bird's
     * current on-screen position (proportion of the path travelled).
     *
     * @return accumulated time in seconds since this target was spawned
     */
    public double getTimeAlive() {
        return timeAlive;
    }

    /**
     * Returns the time-to-live for this target in seconds.
     *
     * <p>Used alongside {@link #getTimeAlive()} by {@code GameScreen} /
     * {@code BirdSprite} to compute the fraction of the bird's flight path
     * that has been traversed.
     *
     * @return the maximum lifetime of this target in seconds
     */
    public double getTtl() {
        return ttl;
    }

    /**
     * Returns whether this target carries a slowdown power-up.
     *
     * <p>Checked by {@code GameEngine} when the player completes this target. If
     * {@code true}, {@code GameEngine} temporarily reduces the game speed.
     *
     * @return {@code true} if completing this target activates the slowdown power-up
     */
    public boolean hasSlowdownPowerup() {
        return hasSlowdownPowerup;
    }

    /**
     * Sets whether this target carries a slowdown power-up.
     *
     * <p>Called by {@code TargetManager.spawnTarget()} when it randomly assigns a
     * power-up to a newly created target.
     *
     * @param hasSlowdownPowerup {@code true} to enable the slowdown power-up on this
     *                           target; {@code false} to disable it
     */
    public void setSlowdownPowerup(boolean hasSlowdownPowerup) {
        this.hasSlowdownPowerup = hasSlowdownPowerup;
    }

    /**
     * Returns whether this target carries an extra-life power-up.
     *
     * <p>Checked by {@code GameEngine} when the player completes this target. If
     * {@code true}, {@code GameEngine} grants the player one additional life.
     *
     * @return {@code true} if completing this target awards an extra life
     */
    public boolean hasExtraLifePowerup() {
        return hasExtraLifePowerup;
    }

    /**
     * Sets whether this target carries an extra-life power-up.
     *
     * <p>Called by {@code TargetManager.spawnTarget()} when it randomly assigns a
     * power-up to a newly created target.
     *
     * @param hasExtraLifePowerup {@code true} to enable the extra-life power-up on
     *                            this target; {@code false} to disable it
     */
    public void setExtraLifePowerup(boolean hasExtraLifePowerup) {
        this.hasExtraLifePowerup = hasExtraLifePowerup;
    }
}
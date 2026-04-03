package main.gameplay;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the collection of {@link WordTarget} objects that are currently active
 * on the game screen.
 *
 * <p>{@code TargetManager} is owned by {@code GameEngine} and is the single source
 * of truth for which words are alive in a given round. Each game tick
 * {@code GameEngine} calls {@link #update(double)} to advance every target's
 * internal clock, and separately calls {@link #spawnTarget(WordTarget)} to introduce
 * new targets based on spawn-interval logic. {@code GameScreen} reads
 * {@link #getActiveTargets()} to create or destroy {@code BirdSprite} instances that
 * render each target.
 *
 * @author
 */
public class TargetManager {

    /** The list of {@link WordTarget} objects currently alive on screen. */
    private List<WordTarget> activeTargets;

    /**
     * Accumulated seconds since the last target was spawned. Used by {@code GameEngine}
     * to decide when to call {@link #spawnTarget(WordTarget)} again.
     */
    private double timeSinceLastSpawn;

    /**
     * Constructs a new {@code TargetManager} with an empty active-target list and a
     * zeroed spawn timer.
     *
     * <p>Instantiated once by {@code GameEngine} at game-engine creation time and
     * reused for the lifetime of the engine.
     */
    public TargetManager() {
        this.activeTargets = new ArrayList<>();
        this.timeSinceLastSpawn = 0.0;
    }

    /**
     * Clears all active targets and resets the spawn timer to zero.
     *
     * <p>Called by {@code GameEngine} at the start of a new round or level transition
     * to ensure no stale targets carry over. {@code GameScreen} is responsible for
     * removing the corresponding {@code BirdSprite} objects when the active list
     * becomes empty.
     */
    public void reset() {
        activeTargets.clear();
        timeSinceLastSpawn = 0.0;
    }

    /**
     * Advances the spawn timer and ticks every active {@link WordTarget}.
     *
     * <p>Called once per game frame by {@code GameEngine.update()}. Delegates to
     * {@link WordTarget#update(double)} for each target in the active list so that
     * time-based escape logic is applied consistently.
     *
     * @param deltaSeconds the time elapsed since the last frame, in seconds; must be
     *                     non-negative
     */
    public void update(double deltaSeconds) {
        timeSinceLastSpawn += deltaSeconds;
        for (WordTarget target : activeTargets) {
            target.update(deltaSeconds);
        }
    }

    /**
     * Returns the number of seconds elapsed since the last target was spawned.
     *
     * <p>Read by {@code GameEngine} each frame to determine whether enough time has
     * passed to spawn the next {@link WordTarget} according to the current difficulty
     * and game mode spawn interval.
     *
     * @return non-negative elapsed time in seconds since the most recent spawn
     */
    public double getTimeSinceLastSpawn() {
        return timeSinceLastSpawn;
    }

    /**
     * Adds a new {@link WordTarget} to the active list and resets the spawn timer.
     *
     * <p>Called by {@code GameEngine} after constructing a {@link WordTarget} from a
     * {@link Word} obtained via {@link WordRepository#getRandomWord(main.modes.Difficulty)}.
     * After this call, {@code GameScreen} detects the new entry in
     * {@link #getActiveTargets()} and creates a matching {@code BirdSprite}.
     *
     * @param target the fully configured {@link WordTarget} to add; must not be
     *               {@code null}
     */
    public void spawnTarget(WordTarget target) {
        activeTargets.add(target);
        timeSinceLastSpawn = 0.0;
    }

    /**
     * Removes a {@link WordTarget} from the active list.
     *
     * <p>Called by {@code GameEngine} when a target has either been completed by the
     * player ({@link WordTarget#isCompleted()}) or has escaped
     * ({@link WordTarget#hasEscaped()}). {@code GameScreen} subsequently removes the
     * corresponding {@code BirdSprite}.
     *
     * @param target the {@link WordTarget} to remove; if not present, this is a no-op
     */
    public void removeTarget(WordTarget target) {
        activeTargets.remove(target);
    }

    /**
     * Resets the spawn timer to zero without affecting the active-target list.
     *
     * <p>Used by {@code GameEngine} in situations where spawn timing needs to be
     * restarted independently of the active targets (e.g., after a slowdown power-up
     * or level transition).
     */
    public void resetSpawnTimer() {
        timeSinceLastSpawn = 0.0;
    }

    /**
     * Removes all active targets without resetting the spawn timer.
     *
     * <p>Used by {@code GameEngine} when the game ends or the player navigates away
     * from the game screen, ensuring the active list is clean for the next session.
     */
    public void clearAll() {
        activeTargets.clear();
    }

    /**
     * Returns the live list of active {@link WordTarget} objects.
     *
     * <p>Read each frame by {@code GameScreen} to synchronise the set of rendered
     * {@code BirdSprite} instances with the targets managed here. Also iterated by
     * {@code GameEngine} when processing player keystrokes to find the target whose
     * word begins with the typed character.
     *
     * @return the mutable list of currently active targets; never {@code null}
     */
    public List<WordTarget> getActiveTargets() {
        return activeTargets;
    }
}

package main.persistence;
import main.modes.ModeType;

/**
 * Represents a single high score record for one player in one game mode.
 *
 * <p>Each entry captures the player's username, their score, the {@link ModeType} the
 * score was achieved in, and the wall-clock time at which the record was set.
 * Entries are created by {@code HighScoreTable.record()} and are stored in aggregate
 * inside a {@link HighScoreTable}.</p>
 *
 * <p>Instances are displayed in {@code HighScoreScreen} and {@code PlayerStatsScreen},
 * and are serialized to / deserialized from {@code highscores.json} by
 * {@link PersistenceService}.</p>
 *
 * @author
 */
public class HighScoreEntry {
    /** The username of the player who achieved this score. */
    private String username;

    /** The numeric score achieved by the player. */
    private int score;

    /** The game mode in which this score was achieved. */
    private ModeType modeType;

    /**
     * The epoch time in milliseconds at which this score was recorded.
     * Used to distinguish entries when scores are equal and for display purposes.
     */
    private long timestampMillis;

    /**
     * Constructs a new {@code HighScoreEntry} with all required fields.
     *
     * <p>Called by {@code HighScoreTable.record()} when a new best score needs
     * to be stored, and by {@link PersistenceService#loadHighScores()} when
     * deserializing entries from {@code highscores.json}.</p>
     *
     * @param username        the username of the player; must not be {@code null}
     * @param score           the score achieved in the game session
     * @param modeType        the game mode in which the score was achieved; must not be {@code null}
     * @param timestampMillis the epoch time in milliseconds when the score was recorded
     */
    public HighScoreEntry(String username, int score, ModeType modeType, long timestampMillis) {
        this.username = username;
        this.score = score;
        this.modeType = modeType;
        this.timestampMillis = timestampMillis;
    }

    /**
     * Returns the username of the player who achieved this score.
     *
     * <p>Used by {@link HighScoreTable} to check for duplicate entries per player
     * per mode, and by {@code HighScoreScreen} and {@code PlayerStatsScreen} for display.</p>
     *
     * @return the player's username; never {@code null}
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the score value for this entry.
     *
     * <p>Used by {@link HighScoreTable#getTop(ModeType, int)} during bubble-sort
     * ranking and by the UI screens for display.</p>
     *
     * @return the numeric score achieved
     */
    public int getScore() {
        return score;
    }

    /**
     * Returns the game mode associated with this score entry.
     *
     * <p>Used by {@link HighScoreTable} to filter entries by mode when retrieving
     * top scores, and by {@link PersistenceService} during serialization.</p>
     *
     * @return the {@link ModeType} for this entry; never {@code null}
     */
    public ModeType getModeType() {
        return modeType;
    }

    /**
     * Returns the epoch time in milliseconds at which this score was recorded.
     *
     * <p>Persisted to {@code highscores.json} by {@link PersistenceService} and
     * can be used by UI screens to show when the high score was achieved.</p>
     *
     * @return the timestamp in milliseconds since the Unix epoch
     */
    public long getTimestampMillis() {
        return timestampMillis;
    }
}
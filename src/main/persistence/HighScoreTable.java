package main.persistence;
import java.util.ArrayList;
import java.util.List;

import main.modes.ModeType;

/**
 * Stores the all-time best score for every player across each game mode.
 *
 * <p>The table enforces a <em>one entry per player per mode</em> policy: calling
 * {@link #record(ModeType, HighScoreEntry)} with a higher score replaces the
 * existing entry for that player/mode combination; lower scores are silently
 * ignored.</p>
 *
 * <p>An instance of this class is owned by {@code ScreenManager} and is updated
 * at the end of each game session via {@code ScreenManager.showGameOver()}.
 * It is persisted to and loaded from {@code highscores.json} by
 * {@link PersistenceService}.  The table can be fully reset by
 * {@code ResetHighScoresScreen}, or reset for a single player (e.g. on account
 * deletion) via {@link #resetForPlayer(String)}.</p>
 *
 * @author
 */
public class HighScoreTable {
    /** The flat list of best-score entries across all players and modes. */
    private List<HighScoreEntry> entries;

    /**
     * Constructs an empty {@code HighScoreTable}.
     *
     * <p>Called by {@code ScreenManager} on startup (before
     * {@link PersistenceService#loadHighScores()} populates it) and by
     * {@link PersistenceService#loadHighScores()} when building a fresh table
     * from disk.</p>
     */
    public HighScoreTable() {
        this.entries = new ArrayList<>();
    }

    /**
     * Records a score entry, enforcing the one-entry-per-player-per-mode policy.
     *
     * <p>If an entry already exists for the same username and {@link ModeType}, it is
     * replaced only when the new score is strictly higher. If no existing entry is
     * found, the entry is appended to the table.  This method is called by
     * {@code ScreenManager.showGameOver()} after each game session, and by
     * {@link PersistenceService#loadHighScores()} when deserializing entries from
     * {@code highscores.json}.</p>
     *
     * @param mode  the game mode the entry belongs to; used only to route the lookup
     *              (the mode is also stored inside {@code entry} itself)
     * @param entry the {@link HighScoreEntry} to record; must not be {@code null}
     */
    public void record(ModeType mode, HighScoreEntry entry) {
        // Only keep one entry per player per mode — replace if new score is higher
        for (int i = 0; i < entries.size(); i++) {
            HighScoreEntry existing = entries.get(i);
            if (existing.getModeType() == mode
                    && existing.getUsername().equals(entry.getUsername())) {
                if (entry.getScore() > existing.getScore()) {
                    entries.set(i, entry);
                }
                return;
            }
        }
        this.entries.add(entry);
    }

    /**
     * Returns the top-scoring entries for the given game mode, sorted from highest
     * to lowest score using a bubble-sort algorithm.
     *
     * <p>At most {@code limit} entries are returned. If fewer entries exist for the
     * requested mode, only those entries are returned.  Called by
     * {@code HighScoreScreen} to populate the leaderboard display.</p>
     *
     * @param mode  the {@link ModeType} to filter entries by; must not be {@code null}
     * @param limit the maximum number of entries to return; use {@link Integer#MAX_VALUE}
     *              to retrieve all entries for the mode
     * @return an array of up to {@code limit} {@link HighScoreEntry} objects ordered
     *         from highest to lowest score; never {@code null}, may be empty
     */
    public HighScoreEntry[] getTop(ModeType mode, int limit) {
        // Step 1: Create a temporary list and add only the scores for the requested mode
        ArrayList<HighScoreEntry> matchingScores = new ArrayList<>();
        
        for (HighScoreEntry entry : this.entries) {
            if (entry.getModeType() == mode) {
                matchingScores.add(entry);
            }
        }

        // Step 2: Sort those matching scores from highest to lowest
        for (int i = 0; i < matchingScores.size(); i++) {
            for (int j = i + 1; j < matchingScores.size(); j++) {
                
                // Grab the two scores we are comparing
                int leftScore = matchingScores.get(i).getScore();
                int rightScore = matchingScores.get(j).getScore();
                
                // If the score on the right is BIGGER than the score on the left...
                if (rightScore > leftScore) {
                    
                    // ... swap their positions in the list!
                    HighScoreEntry temp = matchingScores.get(i);
                    matchingScores.set(i, matchingScores.get(j));
                    matchingScores.set(j, temp);
                }
            }
        }

        // Step 3: Figure out how many scores to actually return
        int actualSize = Math.min(limit, matchingScores.size());

        // Step 4: Create the final Array and copy the top scores into it
        HighScoreEntry[] topScores = new HighScoreEntry[actualSize];
        
        for (int i = 0; i < actualSize; i++) {
            topScores[i] = matchingScores.get(i);
        }

        return topScores;
    }

    /**
     * Returns a defensive copy of all entries in the table, regardless of mode.
     *
     * <p>Used by {@link PersistenceService#saveHighScores(HighScoreTable)} to
     * iterate over every entry when serializing the table to
     * {@code highscores.json}.</p>
     *
     * @return a new {@link java.util.List} containing all {@link HighScoreEntry}
     *         objects currently held in this table; never {@code null}, may be empty
     */
    public List<HighScoreEntry> getAllEntries() {
        return new ArrayList<>(entries);
    }

    /**
     * Removes all entries from the table, effectively clearing the leaderboard.
     *
     * <p>Called by {@code ResetHighScoresScreen} when the user explicitly wipes
     * all high scores. After calling this method, callers should invoke
     * {@link PersistenceService#saveHighScores(HighScoreTable)} to persist the
     * change.</p>
     */
    public void reset() {
        this.entries.clear();
    }

    /**
     * Removes every entry belonging to the specified player from the table.
     *
     * <p>Used during account deletion to purge all scores associated with the
     * player without affecting other players' entries. Callers should persist the
     * updated table via {@link PersistenceService#saveHighScores(HighScoreTable)}
     * after this call.</p>
     *
     * @param username the username whose entries should be removed; must not be
     *                 {@code null}
     */
    public void resetForPlayer(String username) {
        entries.removeIf(e -> e.getUsername().equals(username));
    }
}

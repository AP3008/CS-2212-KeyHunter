package main.ui;

/**
 * Marker interface for UI screens that need to refresh their displayed data
 * each time they become visible to the user.
 *
 * <p>Any screen that holds state derived from the account or persistence layer
 * (for example player statistics, high scores, or the player-selection list)
 * should implement this interface so that stale data is never shown after a
 * user switches screens.</p>
 *
 * <p>Implemented by: {@code LevelSelectScreen}, {@code PlayerStatsScreen},
 * {@code ViewPlayerStatsParentalScreen}, {@code HighScoreScreen}, and
 * {@code PlayerScreen}.</p>
 *
 * <p>Called by {@link ScreenManager#showScreen(String)} immediately after the
 * {@link java.awt.CardLayout} transitions to the new screen, on whichever
 * component is currently visible.</p>
 *
 * @author
 */
public interface Refreshable {

    /**
     * Called by {@link ScreenManager#showScreen(String)} every time this
     * screen is brought to the front of the card stack.
     *
     * <p>Implementations should reload any data that may have changed while
     * another screen was active (e.g., re-query the {@code AccountManager} or
     * {@code HighScoreTable}) and repaint the component as necessary.</p>
     */
    void onScreenShown();
}

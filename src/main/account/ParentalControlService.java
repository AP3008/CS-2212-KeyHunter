package main.account;
import main.persistence.HighScoreTable;

/**
 * Provides PIN-protected parental-control operations for KeyHunter.
 * <p>
 * A parent or administrator must first pass PIN verification via
 * {@link #verifyPin(String)} before any destructive action is permitted.
 * The default PIN is {@code "1234"} and is supplied at construction time.
 * </p>
 * <p>
 * This service is the single entry point for administrative actions that
 * affect child accounts: viewing statistics, resetting stats, resetting
 * passwords, and clearing the global high-score table. It delegates account
 * mutations to {@link AccountManager} and score clearing to
 * {@code HighScoreTable}.
 * </p>
 * <p>
 * Used by {@code ParentalPinScreen}, {@code ResetPasswordParentalScreen},
 * {@code ResetStatsScreen}, {@code ResetHighScoresScreen}, and
 * {@code ViewPlayerStatsParentalScreen}.
 * </p>
 *
 * @author
 * @see AccountManager
 * @see PlayerStats
 */
public class ParentalControlService {

    /** The PIN required to authorise any parental-control action. */
    private String pin;

    /** The account manager used to look up and modify player profiles. */
    private AccountManager accountManager;

    /** The global high-score table that can be reset by a parent. */
    private HighScoreTable highScoreTable;

    /**
     * Constructs a {@code ParentalControlService} with the given PIN, account
     * manager, and high-score table.
     * <p>
     * Instantiated once at application start-up by {@code ScreenManager}.
     * The default PIN used in production is {@code "1234"}.
     * </p>
     *
     * @param pin            the PIN string required to authorise parental actions;
     *                       must not be {@code null}
     * @param accountManager the {@link AccountManager} used to look up profiles
     *                       and persist changes; must not be {@code null}
     * @param highScoreTable the global {@code HighScoreTable} that can be cleared;
     *                       may be {@code null} (resets are silently skipped)
     */
    public ParentalControlService(String pin, AccountManager accountManager, HighScoreTable highScoreTable) {
        this.pin = pin;
        this.accountManager = accountManager;
        this.highScoreTable = highScoreTable;
    }

    /**
     * Verifies whether the supplied PIN matches the stored parental PIN.
     * <p>
     * Called by {@code ParentalPinScreen} before granting access to any
     * administrative screen. The comparison is case-sensitive and exact.
     * </p>
     *
     * @param inputPin the PIN string entered by the parent or administrator
     * @return {@code true} if {@code inputPin} matches the stored PIN;
     *         {@code false} otherwise
     */
    public boolean verifyPin(String inputPin) {
        return this.pin.equals(inputPin);
    }

    /**
     * Retrieves the {@link PlayerStats} for the specified player.
     * <p>
     * Used by {@code ViewPlayerStatsParentalScreen} to display a child's
     * long-term performance data without exposing the full
     * {@link PlayerProfile}. Returns {@code null} if no account with the
     * given username exists.
     * </p>
     *
     * @param username the username of the player whose stats are requested
     * @return the {@link PlayerStats} owned by that player's profile,
     *         or {@code null} if the player does not exist
     */
    public PlayerStats viewPlayerStats(String username) {
        PlayerProfile profile = accountManager.findPlayer(username);
        if (profile != null) {
            return profile.getStats();
        }
        return null;
    }

    /**
     * Resets the password of the specified player and persists the change.
     * <p>
     * Delegates to {@link AccountManager#resetPassword(String, String)}.
     * Called by {@code ResetPasswordParentalScreen} after PIN verification.
     * If the username does not exist the call is a no-op.
     * </p>
     *
     * @param username    the username of the account whose password should change
     * @param newPassword the replacement plain-text password to store
     */
    public void resetPassword(String username, String newPassword) {
        accountManager.resetPassword(username, newPassword);
    }

    /**
     * Resets all statistics for the specified player to their initial values
     * and persists the change.
     * <p>
     * Calls {@link PlayerStats#resetStats()} on the player's stats object,
     * then invokes {@link AccountManager#saveAll()} to write the change to
     * {@code players.json}. Called by {@code ResetStatsScreen} after PIN
     * verification. If the username does not exist the call is a no-op.
     * </p>
     *
     * @param username the username of the player whose stats should be cleared
     */
    public void resetPlayerStats(String username) {
        PlayerProfile profile = accountManager.findPlayer(username);
        if (profile != null) {
            profile.getStats().resetStats();
            accountManager.saveAll();
        }
    }

    /**
     * Clears the global high-score table.
     * <p>
     * Delegates to {@code HighScoreTable#reset()}. If the
     * {@code highScoreTable} reference is {@code null} the call is silently
     * ignored. Called by {@code ResetHighScoresScreen} after PIN verification.
     * </p>
     */
    public void resetHighScores() {
        if (highScoreTable != null) {
            highScoreTable.reset();
        }
    }

}
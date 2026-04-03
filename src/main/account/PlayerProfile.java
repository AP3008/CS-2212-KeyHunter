package main.account;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a single player's account in KeyHunter.
 * <p>
 * Stores identity credentials, long-term statistics, audio/game settings,
 * and the set of levels the player has unlocked (levels 1–10).
 * Level 1 is unlocked by default on creation; additional levels are unlocked
 * by calling {@link #unlockLevel(int)} after a successful game session.
 * </p>
 * <p>
 * Instances are created and managed by {@link AccountManager} and are
 * serialized to / deserialized from {@code players.json} by
 * {@code PersistenceService}. The active profile is propagated throughout
 * the UI via {@code GameSession} and {@code ScreenManager}.
 * </p>
 *
 * @author
 * @see AccountManager
 * @see PlayerStats
 * @see Settings
 */
public class PlayerProfile {

    /** The player's unique login name. */
    private String username;

    /** The player's login password, stored in plain text. */
    private String password;

    /** Long-term statistics across all sessions. Never {@code null} after construction. */
    private PlayerStats stats;

    /** Ordered list of level numbers (1–10) this player has unlocked. */
    private List<Integer> unlockedLevels;

    /** Audio and gameplay preferences for this player. Never {@code null} after construction. */
    private Settings settings;

    /**
     * Creates a new {@code PlayerProfile} with the given credentials.
     * <p>
     * Initialises a fresh {@link PlayerStats} and default {@link Settings},
     * and unlocks level 1. Called by {@link AccountManager#createAccount(String, String)}.
     * </p>
     *
     * @param username the unique display name and login key for this player
     * @param password the plain-text password used to authenticate the player
     */
    public PlayerProfile(String username, String password) {
        this.username = username;
        this.password = password;
        this.stats = new PlayerStats();
        this.settings = new Settings();
        this.unlockedLevels = new ArrayList<>();
        this.unlockedLevels.add(1);
    }

    /**
     * Returns the player's unique username.
     * <p>
     * Used as the primary key in {@link AccountManager}'s account map and
     * displayed throughout the UI by {@code ScreenManager}.
     * </p>
     *
     * @return the player's username; never {@code null}
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the player's plain-text password.
     * <p>
     * Used by {@link AccountManager#login(String, String)} to authenticate
     * the player at login time.
     * </p>
     *
     * @return the player's current password; never {@code null}
     */
    public String getPassword() {
        return password;
    }

    /**
     * Updates the player's password.
     * <p>
     * Called by {@link AccountManager#resetPassword(String, String)}, which is
     * in turn invoked by {@code ParentalControlService} and
     * {@code ResetPasswordParentalScreen}.
     * </p>
     *
     * @param newPassword the replacement password to store; must not be {@code null}
     */
    public void setPassword(String newPassword) {
        this.password = newPassword;
    }

    /**
     * Returns the player's long-term statistics, lazily initialising them if
     * the field is {@code null} (can occur after JSON deserialisation).
     * <p>
     * Consumed by {@code PlayerStatsScreen}, {@code ViewPlayerStatsParentalScreen},
     * and {@code ResetStatsScreen}. Updated by {@code ScreenManager.showGameOver()}
     * after every game session.
     * </p>
     *
     * @return the {@link PlayerStats} instance owned by this profile; never {@code null}
     */
    public PlayerStats getStats() {
        if (stats == null) {
            stats = new PlayerStats();
        }
        return stats;
    }

    /**
     * Returns an unmodifiable view of the list of level numbers this player has unlocked.
     * <p>
     * Callers must use {@link #unlockLevel(int)} to add new levels; direct mutation
     * is prevented to maintain data integrity.
     * </p>
     *
     * @return an unmodifiable {@link List} of unlocked level numbers (1–10)
     */
    public List<Integer> getUnlockedLevels() {
        return Collections.unmodifiableList(unlockedLevels);
    }

    /**
     * Replaces the entire list of unlocked levels.
     * <p>
     * Used by {@code PersistenceService} during JSON deserialisation to restore
     * a player's saved unlock state.
     * </p>
     *
     * @param unlockedLevels the list of level numbers to set; must not be {@code null}
     */
    public void setUnlockedLevels(List<Integer> unlockedLevels) {
        this.unlockedLevels = unlockedLevels;
    }

    /**
     * Unlocks the specified level for this player if it is not already unlocked.
     * <p>
     * Valid level numbers are 1–10. Levels outside this range are silently
     * ignored. Called by {@code ScreenManager} when a player completes a level
     * and progresses to the next stage.
     * </p>
     *
     * @param level the level number to unlock (1–10 inclusive)
     */
    public void unlockLevel(int level) {
        if (level >= 1 && level <= 10 && !unlockedLevels.contains(level)) {
            unlockedLevels.add(level);
        }
    }

    /**
     * Returns whether the given level number has been unlocked by this player.
     * <p>
     * Consulted by {@code ScreenManager} and level-selection screens to determine
     * which levels are available for the player to play.
     * </p>
     *
     * @param level the level number to test (1–10)
     * @return {@code true} if the level has been unlocked; {@code false} otherwise
     */
    public boolean isLevelUnlocked(int level) {
        return unlockedLevels.contains(level);
    }

    /**
     * Returns the player's audio and gameplay settings, lazily initialising them
     * if the field is {@code null} (can occur after JSON deserialisation).
     * <p>
     * The returned {@link Settings} object is applied to {@code SoundManager}
     * via {@code ScreenManager} whenever the player logs in or changes preferences
     * through {@code SettingsPanel}.
     * </p>
     *
     * @return the {@link Settings} instance owned by this profile; never {@code null}
     */
    public Settings getSettings() {
        if (settings == null) {
            settings = new Settings();
        }
        return settings;
    }

    /**
     * Replaces the player's settings with the supplied object.
     * <p>
     * Used by {@code PersistenceService} during JSON deserialisation to restore
     * previously saved preferences.
     * </p>
     *
     * @param settings the {@link Settings} object to store; must not be {@code null}
     */
    public void setSettings(Settings settings) {
        this.settings = settings;
    }
}
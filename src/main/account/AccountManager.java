package main.account;

import main.persistence.PersistenceService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The go-to class for everything account-related in KeyHunter.
 *
 * <p>Whether a player is logging in, creating a new profile, resetting
 * their password, or wiping their stats, this class handles it all.
 * Every registered player lives in an in-memory map (username → profile),
 * and {@link PersistenceService} makes sure that data survives app restarts
 * by reading and writing a {@code players.json} file on disk.</p>
 *
 * @author Jaideep Singh
 * @see PlayerProfile
 * @see PlayerStats
 */
public class AccountManager {

    // All registered players, keyed by username for quick lookup
    private Map<String, PlayerProfile> accounts;

    // The player who is currently logged in — null if nobody is signed in
    private PlayerProfile currentPlayer;

    // Handles loading and saving player data to/from disk
    private PersistenceService persistence;

    /**
     * Creates an {@code AccountManager} and immediately pulls all previously
     * saved player profiles from disk into memory.
     *
     * <p>This should only ever be called once — by {@code ScreenManager} at
     * startup. That single instance is then shared across the entire app.
     * Don't create a second one; you'd end up with two separate account
     * stores that are completely unaware of each other.</p>
     *
     * @param persistence the {@link PersistenceService} that reads and writes
     *                    {@code players.json}; must not be {@code null}
     */
    public AccountManager(PersistenceService persistence) {
        this.persistence = persistence;
        this.accounts = new HashMap<>();
        this.currentPlayer = null;
        loadAll();
    }

    /**
     * Reads all saved {@link PlayerProfile} objects from disk and rebuilds
     * the in-memory accounts map from scratch.
     *
     * <p>This delegates to {@link PersistenceService#loadPlayers()}, which
     * parses {@code players.json}. It's called automatically in the constructor
     * so the map is always populated before anyone uses it.</p>
     */
    private void loadAll() {
        List<PlayerProfile> players = persistence.loadPlayers();
        accounts.clear();
        for (PlayerProfile p : players) {
            accounts.put(p.getUsername(), p);
        }
    }

    /**
     * Writes every in-memory {@link PlayerProfile} to disk so nothing is lost
     * if the app closes.
     *
     * <p>This is called automatically after any action that changes account
     * data — creating an account, resetting a password, or logging out.
     * {@code ParentalControlService} also calls it after resetting a child's
     * stats or high scores.</p>
     */
    public void saveAll() {
        persistence.savePlayers(new ArrayList<>(accounts.values()));
    }

    /**
     * Tries to log in a player using the given username and password.
     *
     * <p>If the username exists and the password matches, that player becomes
     * the current player and the method returns {@code true}. Otherwise nothing
     * changes and it returns {@code false}. This is called by {@code LoginScreen}
     * when the player hits the login button.</p>
     *
     * @param username the username of the account to log in to
     * @param password the plain-text password to check
     * @return {@code true} if login succeeded; {@code false} if the username
     *         doesn't exist or the password is wrong
     */
    public boolean login(String username, String password) {
        PlayerProfile p = accounts.get(username);
        if (p != null && p.getPassword().equals(password)) {
            currentPlayer = p;
            return true;
        }
        return false;
    }

    /**
     * Creates a brand-new player account and saves it to disk right away.
     *
     * <p>The method will refuse to create an account if the username or
     * password is blank, or if that username is already taken. On success,
     * a fresh {@link PlayerProfile} — complete with empty {@link PlayerStats}
     * and default {@link Settings} — is added to the map and persisted.
     * Used by {@code CreateChildAccountScreen} and the first-run flow in
     * {@code LoginScreen}.</p>
     *
     * @param username the unique username the player wants; must not be blank
     * @param password the password for the new account; must not be blank
     * @return {@code true} if the account was created; {@code false} if the
     *         username is already taken or either field is blank
     */
    public boolean createAccount(String username, String password) {
        if (username == null || username.trim().isEmpty()) return false;
        if (password == null || password.trim().isEmpty()) return false;
        if (accounts.containsKey(username)) return false;
        accounts.put(username, new PlayerProfile(username, password));
        saveAll();
        return true;
    }

    /**
     * Looks up a player by username and returns their profile.
     *
     * <p>Used mainly by {@code ParentalControlService} to find a child's
     * profile before doing things like resetting their stats or changing
     * their password. Also used by {@code ScreenManager} to confirm a
     * username exists before navigating somewhere account-specific.</p>
     *
     * @param username the username to search for
     * @return the matching {@link PlayerProfile}, or {@code null} if no
     *         account with that username exists
     */
    public PlayerProfile findPlayer(String username) {
        return accounts.get(username);
    }

    /**
     * Changes the password for a given account and immediately saves the update.
     *
     * <p>If the username doesn't match any account, this quietly does nothing.
     * The actual password swap is handled by {@link PlayerProfile#setPassword(String)},
     * and then {@link #saveAll()} makes sure it sticks. Called from
     * {@code ParentalControlService#resetPassword} and
     * {@code ResetPasswordParentalScreen}.</p>
     *
     * @param username    the username of the account to update
     * @param newPassword the new plain-text password to set
     */
    public void resetPassword(String username, String newPassword) {
        PlayerProfile p = accounts.get(username);
        if (p != null) {
            p.setPassword(newPassword);
            saveAll();
        }
    }

    /**
     * Ends the current player's session by saving all accounts and clearing
     * the active player reference.
     *
     * <p>After this call, {@link #getCurrentPlayer()} will return {@code null}
     * until someone logs in again. Called by {@code ScreenManager} when the
     * player chooses to log out from the main menu or pause screen.</p>
     */
    public void logout() {
        saveAll();
        this.currentPlayer = null;
    }

    /**
     * Returns the profile of whoever is currently logged in.
     *
     * <p>This returns {@code null} if no one has logged in yet, or after
     * {@link #logout()} has been called. It's used all over the place —
     * by {@code ScreenManager}, {@code GameSession}, and any screen that
     * needs to read or update the active player's stats and settings.</p>
     *
     * @return the currently logged-in {@link PlayerProfile}, or {@code null}
     *         if there's no active session
     */
    public PlayerProfile getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Returns the full map of every registered account, keyed by username.
     *
     * <p>This is the live backing map, so treat it as read-only unless you
     * really know what you're doing. It's used by {@code PersistenceService}
     * when writing {@code players.json}, and by parental-control screens
     * that need to list all child accounts.</p>
     *
     * @return a {@link Map} from username to {@link PlayerProfile} for all
     *         registered accounts
     */
    public Map<String, PlayerProfile> getAllAccounts() {
        return accounts;
    }
}

package main.account;

import main.persistence.PersistenceService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages all player accounts in KeyHunter.
 * Handles login, account creation, password resets, and stat resets.
 * Integrates with PersistenceService to save/load accounts from JSON.
 * @author Jaideep Singh
 * @see PlayerProfile
 * @see PlayerStats
 */
public class AccountManager {
    private Map<String, PlayerProfile> accounts;
    private PlayerProfile currentPlayer;
    private PersistenceService persistence;

    /**
     * Constructs an {@code AccountManager} backed by the given
     * {@link PersistenceService} and immediately loads all saved player
     * profiles from disk into the in-memory account map.
     * <p>
     * Called once at application start-up by {@code ScreenManager}, which
     * keeps the single shared instance for the lifetime of the application.
     * </p>
     *
     * @param persistence the {@link PersistenceService} used to read and write
     *                    {@code players.json}; must not be {@code null}
     */
    public AccountManager(PersistenceService persistence) {
        this.persistence = persistence;
        this.accounts = new HashMap<>();
        this.currentPlayer = null;
        loadAll();
    }

    /**
     * Loads all {@link PlayerProfile} objects from disk into the in-memory
     * accounts map, keyed by username.
     * <p>
     * Delegates to {@link PersistenceService#loadPlayers()}, which reads
     * {@code players.json}. Called once from the constructor and implicitly
     * refreshes the map on each call.
     * </p>
     */
    private void loadAll() {
        List<PlayerProfile> players = persistence.loadPlayers();
        accounts.clear();
        for (PlayerProfile p : players) {
            accounts.put(p.getUsername(), p);
        }
    }

    /**
     * Persists all in-memory {@link PlayerProfile} objects to disk via
     * {@link PersistenceService#savePlayers(List)}.
     * <p>
     * Called after any state-changing operation ({@link #createAccount},
     * {@link #resetPassword}, {@link #logout}) and by
     * {@code ParentalControlService} after resetting stats or high scores,
     * to ensure changes survive application restarts.
     * </p>
     */
    public void saveAll() {
        persistence.savePlayers(new ArrayList<>(accounts.values()));
    }

    /**
     * Attempts to authenticate a player with the given credentials.
     * <p>
     * If a {@link PlayerProfile} with the supplied username exists and its
     * stored password matches, that profile is set as the current player.
     * Called by {@code LoginScreen} when the player submits the login form.
     * </p>
     *
     * @param username the username of the account to authenticate
     * @param password the plain-text password to verify
     * @return {@code true} if authentication succeeded and the current player
     *         has been set; {@code false} if the username does not exist or
     *         the password is incorrect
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
     * Creates a new player account and persists it immediately.
     * <p>
     * Rejects blank usernames or passwords, and usernames that are already
     * registered. On success a new {@link PlayerProfile} (with a fresh
     * {@link PlayerStats} and default {@link Settings}) is stored and
     * {@link #saveAll()} is called. Used by {@code CreateChildAccountScreen}
     * and the initial account-creation flow in {@code LoginScreen}.
     * </p>
     *
     * @param username the desired unique username; must not be blank
     * @param password the desired password; must not be blank
     * @return {@code true} if the account was created successfully;
     *         {@code false} if the username is taken or either argument is blank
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
     * Looks up a player profile by username.
     * <p>
     * Used by {@code ParentalControlService} to locate a child's profile
     * before performing administrative actions such as resetting stats or
     * changing a password, and by {@code ScreenManager} to verify that a
     * username exists before navigation.
     * </p>
     *
     * @param username the username to search for
     * @return the matching {@link PlayerProfile}, or {@code null} if no account
     *         with that username exists
     */
    public PlayerProfile findPlayer(String username) {
        return accounts.get(username);
    }

    /**
     * Updates the stored password for the specified player and persists the change.
     * <p>
     * If no account with the given username exists the method is a no-op.
     * Delegates actual credential storage to
     * {@link PlayerProfile#setPassword(String)}, then calls {@link #saveAll()}.
     * Invoked by {@code ParentalControlService#resetPassword(String, String)}
     * and by {@code ResetPasswordParentalScreen}.
     * </p>
     *
     * @param username    the username of the account whose password should change
     * @param newPassword the replacement plain-text password
     */
    public void resetPassword(String username, String newPassword) {
        PlayerProfile p = accounts.get(username);
        if (p != null) {
            p.setPassword(newPassword);
            saveAll();
        }
    }

    /**
     * Saves all accounts to disk and clears the current player reference,
     * effectively ending the active session.
     * <p>
     * Called by {@code ScreenManager} when the player chooses to log out from
     * the main menu or pause screen.
     * </p>
     */
    public void logout() {
        saveAll();
        this.currentPlayer = null;
    }

    /**
     * Returns the {@link PlayerProfile} of the currently authenticated player.
     * <p>
     * Returns {@code null} if no player has logged in or after {@link #logout()}
     * has been called. Consumed extensively by {@code ScreenManager},
     * {@code GameSession}, and all stat/settings screens to access and modify
     * the active player's data.
     * </p>
     *
     * @return the currently logged-in {@link PlayerProfile}, or {@code null}
     *         if no session is active
     */
    public PlayerProfile getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Returns the full map of registered accounts, keyed by username.
     * <p>
     * The returned map is the live backing map; callers should treat it as
     * read-only unless explicitly performing administrative operations.
     * Used by {@code PersistenceService} when writing {@code players.json}
     * and by parental-control screens that need to enumerate all child accounts.
     * </p>
     *
     * @return a {@link Map} from username to {@link PlayerProfile} for every
     *         registered account
     */
    public Map<String, PlayerProfile> getAllAccounts() {
        return accounts;
    }
}

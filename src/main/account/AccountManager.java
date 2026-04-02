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

    public AccountManager(PersistenceService persistence) {
        this.persistence = persistence;
        this.accounts = new HashMap<>();
        this.currentPlayer = null;
        loadAll();
    }

    /** Loads all player profiles from disk into the accounts map. */
    public void loadAll() {
        List<PlayerProfile> players = persistence.loadPlayers();
        accounts.clear();
        for (PlayerProfile p : players) {
            accounts.put(p.getUsername(), p);
        }
    }

    /** Saves all player profiles to disk. */
    public void saveAll() {
        persistence.savePlayers(new ArrayList<>(accounts.values()));
    }

    /** @param username the username @param password the password @return true if login succeeded */
    public boolean login(String username, String password) {
        PlayerProfile p = accounts.get(username);
        if (p != null && p.getPassword().equals(password)) {
            currentPlayer = p;
            return true;
        }
        return false;
    }

    /** @param username desired username @param password desired password @return true if created, false if taken */
    public boolean createAccount(String username, String password) {
        if (username == null || username.trim().isEmpty()) return false;
        if (password == null || password.trim().isEmpty()) return false;
        if (accounts.containsKey(username)) return false;
        accounts.put(username, new PlayerProfile(username, password));
        saveAll();
        return true;
    }

    /** Finds a player profile by username. @return the profile, or null if not found */
    public PlayerProfile findPlayer(String username) {
        return accounts.get(username);
    }

    /** Resets a player's password. @param username player to update @param newPassword new password */
    public void resetPassword(String username, String newPassword) {
        PlayerProfile p = accounts.get(username);
        if (p != null) {
            p.setPassword(newPassword);
            saveAll();
        }
    }

    /** Resets a player's stats. Triggered by ParentalControlService. @param username player to reset */
    public void resetStats(String username) {
        PlayerProfile p = findPlayer(username);
        if (p != null) {
            p.getStats().resetStats();
            saveAll();
        }
    }

    /** Deletes an account. @param username account to remove */
    public void deleteAccount(String username) {
        if (accounts.remove(username) != null) {
            if (currentPlayer != null && currentPlayer.getUsername().equals(username)) {
                currentPlayer = null;
            }
            saveAll();
        }
    }

    /** Logs out the current player. */
    public void logout() {
        saveAll();
        this.currentPlayer = null;
    }

    /** @return currently logged in player, or null */
    public PlayerProfile getCurrentPlayer() {
        return currentPlayer;
    }

    /** @return all accounts map, used by PersistenceService to save players.json */
    public Map<String, PlayerProfile> getAllAccounts() {
        return accounts;
    }
}

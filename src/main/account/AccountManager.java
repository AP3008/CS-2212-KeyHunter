package main.account;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages all player accounts in KeyHunter.
 * Handles login, account creation, and stat resets.
 * @author Jaideep Singh
 * @see PlayerProfile
 * @see PlayerStats
 */
public class AccountManager {
    private Map<String, PlayerProfile> accounts;
    private PlayerProfile currentPlayer;

    /** Constructs AccountManager with an empty accounts map. */
    public AccountManager() {
        //TODO: Use persistence to populate hashmap w/ players. 
        this.accounts = new HashMap<>();
        this.currentPlayer = null;
    }

    /** @param username the username @param password the password @return true if login succeeded */
    public boolean login(String username, String password) {
        PlayerProfile p = accounts.get(username);
        if (p != null && p.getPassword().equals(password)) { currentPlayer = p; return true; }
        return false;
    }

    /** @param username desired username @param password desired password @return true if created, false if taken */
    public boolean createAccount(String username, String password) {
        if (accounts.containsKey(username)) return false;
        accounts.put(username, new PlayerProfile(username, password));
        return true;
    }

    /** Resets a player stats. Triggered by ParentalControlService. @param username player to reset */
    public void resetStats(String username) {
        if (accounts.containsKey(username)) accounts.get(username).getStats().resetStats();
    }

    /** @return currently logged in player, or null */
    public PlayerProfile getCurrentPlayer() { return currentPlayer; }

    /** @return all accounts, used by PersistenceService to save players.json */
    public Map<String, PlayerProfile> getAllAccounts() { return accounts; }
}

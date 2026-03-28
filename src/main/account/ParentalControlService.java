package main.account;
import main.persistence.HighScoreTable;

public class ParentalControlService {

    private String pin;
    private AccountManager accountManager;
    private HighScoreTable highScoreTable;

    public ParentalControlService(String pin, AccountManager accountManager, HighScoreTable highScoreTable) {
        this.pin = pin;
        this.accountManager = accountManager;
        this.highScoreTable = highScoreTable;
    }
    public boolean verifyPin(String inputPin) {
        return this.pin.equals(inputPin);
    }
    public PlayerStats viewPlayerStats(String username) {
        PlayerProfile profile = accountManager.findPlayer(username);
        if (profile != null) {
            return profile.getStats();
        }
        return null;
    }
    public void createAccount(String username, String password) {
        accountManager.createAccount(username, password);
    }
   public void resetPassword(String username, String newPassword) {
        accountManager.resetPassword(username, newPassword);
    }
    public void resetPlayerStats(String username) {
        PlayerProfile profile = accountManager.findPlayer(username);
        if (profile != null) {
            profile.getStats().resetStats();
            accountManager.saveAll();
        }
    }
    public void resetHighScores() {
        if (highScoreTable != null) {
            highScoreTable.reset();
        }
    }

}
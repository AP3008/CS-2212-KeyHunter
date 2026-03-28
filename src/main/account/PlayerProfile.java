package main.account; 
import java.util.List;

public class PlayerProfile {

    private String username;
    private String password;
    private PlayerStats stats;
    private List<Integer> unlockedLevels;
    private Settings settings;
    
    public PlayerProfile(String username, String password) {
        this.username = username;
        this.password = password;
        this.stats = new PlayerStats();
        this.settings = new Settings();
        this.unlockedLevels.add(1);
    }
    public String getUsername() {
        return username;
    }
    public boolean verifyPassword(String password) {
        return this.password.equals(password);
    }
    public void setPassword(String newPassword) {
        this.password = newPassword; 
    }
    public PlayerStats getStats() {
        return stats;
    }
    public void unlockLevel(int level) {
        if (!unlockedLevels.contains(level)) {
            unlockedLevels.add(level);
        }
    }
    public boolean isLevelUnlocked(int level) {
        return unlockedLevels.contains(level);
    }
    public Settings getSettings() {
        return settings;
    }

}
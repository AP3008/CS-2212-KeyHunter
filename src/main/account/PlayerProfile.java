package main.account;

import java.util.ArrayList;
import java.util.Collections;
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
        this.unlockedLevels = new ArrayList<>();
        this.unlockedLevels.add(1);
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public boolean verifyPassword(String password) {
        return this.password.equals(password);
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }

    public PlayerStats getStats() {
        if (stats == null) {
            stats = new PlayerStats();
        }
        return stats;
    }

    public void setStats(PlayerStats stats) {
        this.stats = stats;
    }

    public List<Integer> getUnlockedLevels() {
        return Collections.unmodifiableList(unlockedLevels);
    }

    public void setUnlockedLevels(List<Integer> unlockedLevels) {
        this.unlockedLevels = unlockedLevels;
    }

    public void unlockLevel(int level) {
        if (level >= 1 && level <= 10 && !unlockedLevels.contains(level)) {
            unlockedLevels.add(level);
        }
    }

    public boolean isLevelUnlocked(int level) {
        return unlockedLevels.contains(level);
    }

    public Settings getSettings() {
        if (settings == null) {
            settings = new Settings();
        }
        return settings;
    }

    public void setSettings(Settings settings) {
        this.settings = settings;
    }
}
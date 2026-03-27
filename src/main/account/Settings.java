package main.account;

public class Settings {
    
    private boolean musicEnabled;
    private boolean soundEffectsEnabled;
    private int volume;
    public Settings() {
        this.musicEnabled = true;
        this.soundEffectsEnabled = true;
        this.volume = 10; // Default volume out of 10
    }
    public boolean isMusicEnabled() {
        return musicEnabled;
    }
    public void setMusicEnabled(boolean enabled) {
        this.musicEnabled = enabled;
    }
    public boolean isSoundEffectsEnabled() {
        return soundEffectsEnabled;
    }
    public void setSoundEffectsEnabled(boolean enabled) {
        this.soundEffectsEnabled = enabled;
    }
    public int getVolume() {
        return volume;
    }
    public void setVolume(int volume) {
        this.volume = volume;
    }
}
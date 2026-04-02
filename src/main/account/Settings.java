package main.account;

public class Settings {
    private int volume; 
    private boolean musicEnabled;
    private boolean soundEffectsEnabled;

    public Settings(){
        this.volume = 5;
        this.musicEnabled = true;
        this.soundEffectsEnabled = true;
    }

    public Settings(int volume, boolean musicEnabled, boolean soundEffectsEnabled) {
        this.musicEnabled = musicEnabled;
        this.soundEffectsEnabled = soundEffectsEnabled;
        setVolume(volume);
    }

    public int getVolume() {
        return volume;
    }

    public void setVolume(int volume) {
        if (volume >= 0 && volume <= 10) {
            this.volume = volume;
        }
    }

    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    public void setMusicEnabled(boolean musicEnabled) {
        this.musicEnabled = musicEnabled;
    }

    public boolean isSoundEffectsEnabled() {
        return soundEffectsEnabled;
    }

    public void setSoundEffectsEnabled(boolean soundEffectsEnabled) {
        this.soundEffectsEnabled = soundEffectsEnabled;
    }


}

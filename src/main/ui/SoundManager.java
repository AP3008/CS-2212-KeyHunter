package main.ui;

import main.account.Settings;

import javax.sound.sampled.*;
import java.io.File;

public class SoundManager {

    private Clip musicClip;
    private String currentTrack;
    private boolean musicEnabled = true;
    private boolean sfxEnabled = true;
    private float volume = 0.5f;
    private static final String AUDIO_BASE = "src/main/assets/audio/";

    public void playMusic(String filename) {
        if (filename.equals(currentTrack) && musicClip != null && musicClip.isRunning()) return;
        stopMusic();
        if (!musicEnabled) return;
        try {
            File file = new File(AUDIO_BASE + filename);
            if (!file.exists()) {
                System.err.println("Audio file not found: " + filename);
                return;
            }
            AudioInputStream ais = AudioSystem.getAudioInputStream(file);
            musicClip = AudioSystem.getClip();
            musicClip.open(ais);
            ais.close();
            currentTrack = filename;
            applyVolume(musicClip);
            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            System.err.println("Failed to play music: " + filename + " - " + e.getMessage());
        }
    }

    public void stopMusic() {
        if (musicClip != null) {
            if (musicClip.isRunning()) musicClip.stop();
            musicClip.close();
            musicClip = null;
            currentTrack = null;
        }
    }

    public void playSFX(String filename) {
        if (!sfxEnabled) return;
        try {
            File file = new File(AUDIO_BASE + filename);
            if (!file.exists()) return;
            AudioInputStream ais = AudioSystem.getAudioInputStream(file);
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            ais.close();
            applyVolume(clip);
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.start();
        } catch (Exception e) {
            System.err.println("Failed to play SFX: " + filename + " - " + e.getMessage());
        }
    }

    private void applyVolume(Clip clip) {
        try {
            FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            // MASTER_GAIN is in decibels; linear interpolation sounds too quiet.
            // Convert 0.0-1.0 to a dB range using logarithmic scale.
            float dB;
            if (volume <= 0f) {
                dB = control.getMinimum();
            } else {
                dB = (float)(20.0 * Math.log10(volume));
                dB = Math.max(dB, control.getMinimum());
                dB = Math.min(dB, control.getMaximum());
            }
            control.setValue(dB);
        } catch (Exception ignored) {}
    }

    public void setVolume(int level) {
        this.volume = Math.max(0f, Math.min(1f, level / 10.0f));
        if (musicClip != null && musicClip.isOpen()) {
            applyVolume(musicClip);
        }
    }

    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    public void setMusicEnabled(boolean enabled) {
        this.musicEnabled = enabled;
        if (!enabled) stopMusic();
    }

    public boolean isSFXEnabled() {
        return sfxEnabled;
    }

    public void setSFXEnabled(boolean enabled) {
        this.sfxEnabled = enabled;
    }

    public void applySettings(Settings settings) {
        if (settings == null) return;
        setVolume(settings.getVolume());
        setMusicEnabled(settings.isMusicEnabled());
        setSFXEnabled(settings.isSoundEffectsEnabled());
    }
}

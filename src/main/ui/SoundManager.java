package main.ui;

import main.account.Settings;

import javax.sound.sampled.*;
import java.io.File;

/**
 * Manages all audio playback for KeyHunter, including looping background
 * music and one-shot sound effects.
 *
 * <p>Audio is played using the {@code javax.sound.sampled} API.  The class
 * maintains a single long-lived {@link Clip} for the background music track
 * and opens a short-lived {@link Clip} for each sound effect, closing it
 * automatically via a {@link javax.sound.sampled.LineListener} when playback
 * ends.</p>
 *
 * <p>Volume is stored as a linear {@code float} in the range {@code [0.0, 1.0]}
 * and converted to decibels using a logarithmic scale before being applied to
 * the {@link javax.sound.sampled.FloatControl#Type#MASTER_GAIN} control, which
 * produces perceptually uniform loudness steps.</p>
 *
 * <p>A single instance is created by {@link KeyHunterApp} and passed into
 * {@link ScreenManager}, which calls {@link #playMusic(String)},
 * {@link #stopMusic()}, and {@link #applySettings(main.account.Settings)}
 * during screen transitions and at login/logout.  Individual screens may call
 * {@link #playSFX(String)} to trigger button-click or game-event sounds.</p>
 *
 * @author
 */
public class SoundManager {

    /**
     * The currently open music {@link Clip}, or {@code null} when no track is
     * playing or the clip has been closed.
     */
    private Clip musicClip;

    /**
     * File name of the track most recently passed to {@link #playMusic(String)}.
     * Used to avoid restarting a track that is already playing.
     */
    private String currentTrack;

    /**
     * Whether background music playback is enabled.  When {@code false},
     * calls to {@link #playMusic(String)} are ignored and any running clip is
     * stopped immediately.
     */
    private boolean musicEnabled = true;

    /**
     * Whether sound-effect playback is enabled.  When {@code false}, calls to
     * {@link #playSFX(String)} return immediately without opening a clip.
     */
    private boolean sfxEnabled = true;

    /**
     * Current linear volume level in the range {@code [0.0, 1.0]}.
     * Defaults to {@code 0.5f} (50 %).  Applied to clips via
     * {@link #applyVolume(Clip)}.
     */
    private float volume = 0.5f;

    /**
     * Root directory for all audio assets, relative to the project working
     * directory.
     */
    private static final String AUDIO_BASE = "src/main/assets/audio/";

    /**
     * Starts playing the specified audio file as looping background music.
     *
     * <p>If the requested track is already playing, this method returns
     * immediately without restarting it.  Any previously playing track is
     * stopped and its clip is closed before the new one is opened.  The clip
     * loops indefinitely via {@link Clip#LOOP_CONTINUOUSLY}.</p>
     *
     * <p>If {@link #musicEnabled} is {@code false} the method stops any
     * current track but does not start the new one.</p>
     *
     * <p>Called by {@link ScreenManager} on construction and on transitions to
     * {@code MAIN_MENU} or {@code PLAYER} screens.</p>
     *
     * @param filename the audio file name relative to
     *                 {@code src/main/assets/audio/}
     *                 (e.g. {@code "01. Title BGM.wav"})
     */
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

    /**
     * Stops the currently playing background music clip and releases its
     * system resources.
     *
     * <p>After this call, {@link #musicClip} and {@link #currentTrack} are
     * both set to {@code null}.  Calling this method when no music is playing
     * is a no-op.</p>
     *
     * <p>Called internally by {@link #playMusic(String)} before opening a new
     * track, and externally by {@link ScreenManager#logout()}.</p>
     */
    public void stopMusic() {
        if (musicClip != null) {
            if (musicClip.isRunning()) musicClip.stop();
            musicClip.close();
            musicClip = null;
            currentTrack = null;
        }
    }

    /**
     * Plays a sound effect once without interrupting the background music.
     *
     * <p>A fresh {@link Clip} is opened for every invocation.  A
     * {@link javax.sound.sampled.LineListener} closes the clip automatically
     * when playback reaches the end, preventing resource leaks.  If
     * {@link #sfxEnabled} is {@code false} the method returns immediately.</p>
     *
     * <p>Called by game screens and button handlers throughout
     * {@code main.ui.screens} to signal user interactions and in-game
     * events.</p>
     *
     * @param filename the audio file name relative to
     *                 {@code src/main/assets/audio/}
     *                 (e.g. {@code "sfx_shoot.wav"})
     */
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

    /**
     * Applies the current {@link #volume} to a {@link Clip}'s
     * {@code MASTER_GAIN} control using a logarithmic (dB) conversion.
     *
     * <p>Linear interpolation of the gain control sounds perceptually uneven
     * because the human ear responds logarithmically to sound pressure.  This
     * method converts the {@code [0.0, 1.0]} linear level to decibels via
     * {@code 20 * log10(volume)}, then clamps the result to the control's
     * reported minimum/maximum range.  If {@code volume} is {@code 0} or the
     * control is unavailable the method handles the edge case silently.</p>
     *
     * <p>Called by both {@link #playMusic(String)} and
     * {@link #playSFX(String)} immediately after opening a clip, and also
     * called on the live music clip when {@link #setVolume(int)} is
     * invoked.</p>
     *
     * @param clip the open {@link Clip} whose gain should be updated; must not
     *             be {@code null}
     */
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

    /**
     * Sets the playback volume from an integer level in the range {@code 0–10}.
     *
     * <p>The integer level is normalised to the {@code [0.0, 1.0]} linear
     * range ({@code level / 10.0}) and clamped to ensure it stays within
     * bounds.  If the music clip is currently open the new volume is applied
     * immediately without restarting playback.</p>
     *
     * <p>Called by {@link #applySettings(main.account.Settings)} with the
     * value returned by {@link main.account.Settings#getVolume()}.</p>
     *
     * @param level integer volume level from {@code 0} (silent) to {@code 10}
     *              (maximum); values outside this range are clamped
     */
    public void setVolume(int level) {
        this.volume = Math.max(0f, Math.min(1f, level / 10.0f));
        if (musicClip != null && musicClip.isOpen()) {
            applyVolume(musicClip);
        }
    }

    /**
     * Returns whether background music playback is currently enabled.
     *
     * @return {@code true} if music is enabled; {@code false} if it has been
     *         disabled via {@link #setMusicEnabled(boolean)} or
     *         {@link #applySettings(main.account.Settings)}
     */
    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    /**
     * Enables or disables background music playback.
     *
     * <p>If {@code enabled} is {@code false} and a track is currently playing,
     * {@link #stopMusic()} is called immediately.  Re-enabling music does
     * <em>not</em> automatically restart any track; callers must call
     * {@link #playMusic(String)} explicitly.</p>
     *
     * <p>Called by {@link #applySettings(main.account.Settings)} and by the
     * settings screen in {@code main.ui.screens}.</p>
     *
     * @param enabled {@code true} to allow music playback; {@code false} to
     *                stop and suppress it
     */
    public void setMusicEnabled(boolean enabled) {
        this.musicEnabled = enabled;
        if (!enabled) stopMusic();
    }

    /**
     * Returns whether sound-effect playback is currently enabled.
     *
     * @return {@code true} if SFX are enabled; {@code false} if they have been
     *         disabled via {@link #setSFXEnabled(boolean)} or
     *         {@link #applySettings(main.account.Settings)}
     */
    public boolean isSFXEnabled() {
        return sfxEnabled;
    }

    /**
     * Enables or disables sound-effect playback.
     *
     * <p>When disabled, subsequent calls to {@link #playSFX(String)} return
     * immediately without opening a clip.  Any SFX clips that are already
     * playing are not affected.</p>
     *
     * <p>Called by {@link #applySettings(main.account.Settings)} and by the
     * settings screen in {@code main.ui.screens}.</p>
     *
     * @param enabled {@code true} to allow SFX playback; {@code false} to
     *                suppress it
     */
    public void setSFXEnabled(boolean enabled) {
        this.sfxEnabled = enabled;
    }

    /**
     * Applies all audio-related preferences from a {@link Settings} object in
     * a single call.
     *
     * <p>Convenience method used by {@link ScreenManager} after a player logs
     * in, so that the audio state immediately reflects the player's saved
     * preferences.  Equivalent to calling {@link #setVolume(int)},
     * {@link #setMusicEnabled(boolean)}, and {@link #setSFXEnabled(boolean)}
     * individually.  If {@code settings} is {@code null} the method returns
     * without making any changes.</p>
     *
     * @param settings the {@link Settings} instance retrieved from the current
     *                 player's {@link main.account.PlayerProfile}; may be
     *                 {@code null} (no-op)
     */
    public void applySettings(Settings settings) {
        if (settings == null) return;
        setVolume(settings.getVolume());
        setMusicEnabled(settings.isMusicEnabled());
        setSFXEnabled(settings.isSoundEffectsEnabled());
    }
}

package main.account;

/**
 * Stores per-player audio and gameplay preferences for KeyHunter.
 * <p>
 * Each {@link PlayerProfile} owns exactly one {@code Settings} instance.
 * Default values are: {@code volume=5}, {@code musicEnabled=true},
 * {@code soundEffectsEnabled=true}.
 * </p>
 * <p>
 * Settings are applied to {@code SoundManager} via {@code ScreenManager}
 * whenever the active player changes or the player adjusts preferences through
 * {@code SettingsPanel} in the pause overlay. The object is serialized to and
 * restored from {@code players.json} by {@code PersistenceService}.
 * </p>
 *
 * @author
 * @see PlayerProfile
 */
public class Settings {

    /** Master volume level; valid range is 0 (mute) to 10 (maximum). */
    private int volume;

    /** Whether background music playback is enabled. */
    private boolean musicEnabled;

    /** Whether sound-effect playback is enabled. */
    private boolean soundEffectsEnabled;

    /**
     * Constructs a {@code Settings} object with default values:
     * volume {@code 5}, music enabled, and sound effects enabled.
     * Called by {@link PlayerProfile#PlayerProfile(String, String)} on
     * new account creation and as a fallback when the field is {@code null}
     * after deserialisation.
     */
    public Settings(){
        this.volume = 5;
        this.musicEnabled = true;
        this.soundEffectsEnabled = true;
    }

    /**
     * Constructs a {@code Settings} object with explicit values.
     * <p>
     * The {@code volume} parameter is validated via {@link #setVolume(int)};
     * values outside 0–10 are silently ignored and the previous default is kept.
     * Used by {@code PersistenceService} when reconstructing settings from JSON.
     * </p>
     *
     * @param volume              the desired master volume level (0–10)
     * @param musicEnabled        {@code true} to enable background music
     * @param soundEffectsEnabled {@code true} to enable sound effects
     */
    public Settings(int volume, boolean musicEnabled, boolean soundEffectsEnabled) {
        this.musicEnabled = musicEnabled;
        this.soundEffectsEnabled = soundEffectsEnabled;
        setVolume(volume);
    }

    /**
     * Returns the current master volume level.
     * <p>
     * Read by {@code ScreenManager} to configure {@code SoundManager} when
     * applying this player's settings.
     * </p>
     *
     * @return the volume level in the range 0–10
     */
    public int getVolume() {
        return volume;
    }

    /**
     * Sets the master volume level, enforcing the valid range of 0–10.
     * <p>
     * Values outside 0–10 are silently ignored. Called by {@code SettingsPanel}
     * when the player adjusts the volume slider.
     * </p>
     *
     * @param volume the desired volume level; must be between 0 and 10 inclusive
     */
    public void setVolume(int volume) {
        if (volume >= 0 && volume <= 10) {
            this.volume = volume;
        }
    }

    /**
     * Returns whether background music is currently enabled.
     * <p>
     * Consulted by {@code ScreenManager} when applying settings to
     * {@code SoundManager} at login or after a settings change.
     * </p>
     *
     * @return {@code true} if music playback is enabled; {@code false} otherwise
     */
    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    /**
     * Enables or disables background music playback.
     * <p>
     * Called by {@code SettingsPanel} when the player toggles the music option.
     * The change takes effect the next time {@code ScreenManager} applies these
     * settings to {@code SoundManager}.
     * </p>
     *
     * @param musicEnabled {@code true} to enable music; {@code false} to disable it
     */
    public void setMusicEnabled(boolean musicEnabled) {
        this.musicEnabled = musicEnabled;
    }

    /**
     * Returns whether sound effects are currently enabled.
     * <p>
     * Consulted by {@code ScreenManager} when applying settings to
     * {@code SoundManager} at login or after a settings change.
     * </p>
     *
     * @return {@code true} if sound effects are enabled; {@code false} otherwise
     */
    public boolean isSoundEffectsEnabled() {
        return soundEffectsEnabled;
    }

    /**
     * Enables or disables sound-effect playback.
     * <p>
     * Called by {@code SettingsPanel} when the player toggles the sound-effects
     * option.
     * </p>
     *
     * @param soundEffectsEnabled {@code true} to enable sound effects;
     *                            {@code false} to disable them
     */
    public void setSoundEffectsEnabled(boolean soundEffectsEnabled) {
        this.soundEffectsEnabled = soundEffectsEnabled;
    }


}

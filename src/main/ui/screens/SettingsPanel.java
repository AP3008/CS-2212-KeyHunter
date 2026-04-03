package main.ui.screens;

import main.account.PlayerProfile;
import main.account.Settings;
import main.ui.AssetLoader;
import main.ui.SoundManager;
import main.ui.components.PixelLabel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Reusable audio-settings panel providing volume, music, and SFX controls.
 *
 * <p>SettingsPanel is a non-opaque {@link JPanel} laid out with a vertical
 * {@link BoxLayout}. It contains:
 * <ul>
 *   <li>A gold "Audio" section title.</li>
 *   <li>A volume header row showing the label "Volume" and the current numeric value.</li>
 *   <li>A control row with minus ("-") and plus ("+") {@link JLabel} buttons flanking
 *       an inner {@link VolumeBarPanel} that visualises the level as 10 filled/empty bars.
 *       Volume ranges from 0 to 10 and is applied immediately to
 *       {@link main.ui.SoundManager#setVolume(int)}.</li>
 *   <li>A "Music" {@link JCheckBox} that enables/disables background music via
 *       {@link main.ui.SoundManager#setMusicEnabled(boolean)}.</li>
 *   <li>An "SFX" {@link JCheckBox} that enables/disables sound effects via
 *       {@link main.ui.SoundManager#setSFXEnabled(boolean)}.</li>
 * </ul>
 *
 * <p>All changes are applied immediately and persisted to the player's
 * {@link main.account.Settings} object. The optional {@code onSettingChanged} callback
 * (typically {@link main.account.AccountManager#saveAll()}) is invoked after each change.
 *
 * <p>This panel is embedded in {@link PauseOverlay} and is refreshed with the current
 * player profile each time the pause overlay becomes visible via
 * {@link #refresh(main.account.PlayerProfile)}.
 *
 * @author
 */
public class SettingsPanel extends JPanel {

    /** Manages audio playback; receives volume, music-enabled, and SFX-enabled updates. */
    private SoundManager soundManager;

    /** The currently active player whose {@link main.account.Settings} are read and written. */
    private PlayerProfile player;

    /** Optional callback invoked after any setting changes; typically triggers account persistence. */
    private Runnable onSettingChanged;

    /** Current volume level (0–10), kept in sync with {@link main.account.Settings#getVolume()}. */
    private int volume;

    /** Whether background music is currently enabled. */
    private boolean musicOn;

    /** Whether sound effects are currently enabled. */
    private boolean sfxOn;

    /** Visual 10-bar strip that reflects the current {@link #volume} level. */
    private VolumeBarPanel barPanel;

    /** Pixel-font label displaying the numeric volume value next to the "Volume" heading. */
    private PixelLabel valueLabel;

    /** Checkbox that toggles background music on/off. */
    private JCheckBox musicCheck;

    /** Checkbox that toggles sound effects on/off. */
    private JCheckBox sfxCheck;

    /**
     * Constructs a SettingsPanel initialised from the given player's saved settings.
     *
     * <p>If {@code player} or its settings are {@code null}, sensible defaults are used
     * (volume 5, music on, SFX on). Builds the full UI and wires all listeners so that
     * changes take effect immediately.
     *
     * @param soundManager      the {@link main.ui.SoundManager} to receive audio control calls;
     *                          must not be {@code null}
     * @param player            the {@link main.account.PlayerProfile} whose
     *                          {@link main.account.Settings} are displayed and updated;
     *                          may be {@code null} (defaults are used)
     * @param onSettingChanged  a {@link Runnable} invoked after each setting change, or
     *                          {@code null} if no post-change callback is needed
     */
    public SettingsPanel(SoundManager soundManager, PlayerProfile player, Runnable onSettingChanged) {
        this.soundManager = soundManager;
        this.player = player;
        this.onSettingChanged = onSettingChanged;

        Settings settings = player != null ? player.getSettings() : null;
        volume  = settings != null ? settings.getVolume()             : 5;
        musicOn = settings != null ? settings.isMusicEnabled()        : true;
        sfxOn   = settings != null ? settings.isSoundEffectsEnabled() : true;

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // ── Title ──────────────────────────────────────────────────────────
        PixelLabel audioLabel = new PixelLabel("Audio", 24f, new Color(255, 215, 0));
        audioLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Volume header: "Volume  [value]" ──────────────────────────────
        PixelLabel volLabel = new PixelLabel("Volume", 18f);

        valueLabel = new PixelLabel(String.valueOf(volume), 18f, new Color(255, 215, 0));

        JPanel headerRow = new JPanel();
        headerRow.setOpaque(false);
        headerRow.setLayout(new BoxLayout(headerRow, BoxLayout.X_AXIS));
        headerRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerRow.setMaximumSize(new Dimension(220, 26));
        headerRow.add(volLabel);
        headerRow.add(Box.createHorizontalGlue());
        headerRow.add(valueLabel);

        // ── Volume control: "[-]  [bars]  [+]" ────────────────────────────
        JLabel minusBtn = makeArrowLabel("-");
        JLabel plusBtn  = makeArrowLabel("+");

        barPanel = new VolumeBarPanel(volume);

        JPanel controlRow = new JPanel();
        controlRow.setOpaque(false);
        controlRow.setLayout(new BoxLayout(controlRow, BoxLayout.X_AXIS));
        controlRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        controlRow.setMaximumSize(new Dimension(220, 28));
        controlRow.add(minusBtn);
        controlRow.add(Box.createHorizontalStrut(6));
        controlRow.add(barPanel);
        controlRow.add(Box.createHorizontalStrut(6));
        controlRow.add(plusBtn);

        // ── Checkboxes ─────────────────────────────────────────────────────
        musicCheck = makeCheckBox("Music", musicOn);
        sfxCheck   = makeCheckBox("SFX",   sfxOn);

        // ── Assemble ───────────────────────────────────────────────────────
        add(audioLabel);
        add(Box.createVerticalStrut(10));
        add(headerRow);
        add(Box.createVerticalStrut(4));
        add(controlRow);
        add(Box.createVerticalStrut(8));
        add(musicCheck);
        add(Box.createVerticalStrut(4));
        add(sfxCheck);

        // ── Listeners ──────────────────────────────────────────────────────
        minusBtn.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { adjustVolume(-1); }
        });
        plusBtn.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { adjustVolume(+1); }
        });

        musicCheck.addActionListener(e -> {
            musicOn = musicCheck.isSelected();
            soundManager.setMusicEnabled(musicOn);
            if (musicOn) soundManager.playMusic("in-game-bg.wav");
            if (this.player != null) this.player.getSettings().setMusicEnabled(musicOn);
            if (onSettingChanged != null) onSettingChanged.run();
        });

        sfxCheck.addActionListener(e -> {
            sfxOn = sfxCheck.isSelected();
            soundManager.setSFXEnabled(sfxOn);
            if (this.player != null) this.player.getSettings().setSoundEffectsEnabled(sfxOn);
            if (onSettingChanged != null) onSettingChanged.run();
        });
    }

    // ── Public API ─────────────────────────────────────────────────────────

    /**
     * Refreshes all UI controls from the given player's saved Settings.
     * Call this each time the panel becomes visible so it reflects the
     * currently logged-in player rather than whoever was current at construction.
     */
    public void refresh(PlayerProfile newPlayer) {
        this.player = newPlayer;
        Settings s = newPlayer != null ? newPlayer.getSettings() : null;
        volume  = s != null ? s.getVolume() : 5;
        // Read live audio state from SoundManager so the checkboxes always
        // reflect what's actually playing, including icon toggles on other screens.
        musicOn = soundManager.isMusicEnabled();
        sfxOn   = soundManager.isSFXEnabled();

        barPanel.setValue(volume);
        valueLabel.setText(String.valueOf(volume));
        musicCheck.setSelected(musicOn);
        sfxCheck.setSelected(sfxOn);
    }

    // ── Private helpers ────────────────────────────────────────────────────

    /**
     * Adjusts the current volume by the given signed delta and applies the change.
     *
     * <p>Clamps the result to the range [0, 10]. If the new value equals the current
     * volume, the method returns immediately without side effects. Otherwise it updates
     * {@link #barPanel}, {@link #valueLabel}, {@link main.ui.SoundManager#setVolume(int)},
     * the player's {@link main.account.Settings}, and invokes {@link #onSettingChanged}.
     *
     * @param delta signed integer to add to the current volume; typically +1 or -1
     */
    private void adjustVolume(int delta) {
        int next = Math.max(0, Math.min(10, volume + delta));
        if (next == volume) return;
        volume = next;
        barPanel.setValue(volume);
        valueLabel.setText(String.valueOf(volume));
        soundManager.setVolume(volume);
        if (player != null) player.getSettings().setVolume(volume);
        if (onSettingChanged != null) onSettingChanged.run();
    }

    /**
     * Creates a styled clickable label used as a volume increment/decrement button.
     *
     * <p>The label uses the pixel font at 20 pt, white foreground, and a hand cursor
     * so it visually signals interactivity. Click listeners must be attached by the caller.
     *
     * @param text the character to display, typically {@code "-"} or {@code "+"}
     * @return a configured {@link JLabel} ready for use as an arrow button
     */
    private JLabel makeArrowLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AssetLoader.getPixelFont(20f));
        lbl.setForeground(Color.WHITE);
        lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return lbl;
    }

    /**
     * Creates a styled {@link JCheckBox} with pixel-font text for use in the settings UI.
     *
     * <p>The checkbox uses the pixel font at 18 pt, white foreground, transparent
     * background, no focus painted, and is centre-aligned. Action listeners must be
     * attached by the caller.
     *
     * @param text     the display label for the checkbox (e.g., {@code "Music"} or {@code "SFX"})
     * @param selected the initial selected state of the checkbox
     * @return a configured {@link JCheckBox}
     */
    private JCheckBox makeCheckBox(String text, boolean selected) {
        JCheckBox cb = new JCheckBox(text, selected);
        cb.setFont(AssetLoader.getPixelFont(18f));
        cb.setForeground(Color.WHITE);
        cb.setOpaque(false);
        cb.setFocusPainted(false);
        cb.setAlignmentX(Component.CENTER_ALIGNMENT);
        return cb;
    }

    // ── Inner component: painted bar strip ─────────────────────────────────

    /**
     * Custom painted panel that renders a row of 10 rectangular bars representing the
     * current volume level.
     *
     * <p>Bars to the left of the current value are drawn filled (white); bars to the
     * right are drawn empty (dark grey). Each bar has a grey 1 px border.
     * The panel's preferred and maximum size are calculated from the bar count, width,
     * and gap constants so it fits neatly inside the {@link SettingsPanel} control row.
     */
    private static class VolumeBarPanel extends JPanel {

        /** Number of bars in the strip; corresponds to the maximum volume value (10). */
        private static final int BARS       = 10;

        /** Width in pixels of each individual bar. */
        private static final int BAR_W      = 10;

        /** Height in pixels of each individual bar. */
        private static final int BAR_H      = 18;

        /** Gap in pixels between adjacent bars. */
        private static final int BAR_GAP    = 3;

        /** Fill colour for bars whose index is below the current volume value. */
        private static final Color FILLED   = new Color(255, 255, 255);

        /** Fill colour for bars whose index is at or above the current volume value. */
        private static final Color EMPTY    = new Color(60, 60, 60);

        /** Border colour drawn around each bar. */
        private static final Color BORDER   = new Color(120, 120, 120);

        /** The current volume level (0–10) determining how many bars appear filled. */
        private int value;

        /**
         * Constructs a VolumeBarPanel with the specified initial volume value.
         *
         * <p>Calculates and sets both preferred and maximum sizes based on the bar
         * constants so the strip does not expand beyond its natural dimensions.
         *
         * @param value initial volume level (0–10)
         */
        VolumeBarPanel(int value) {
            this.value = value;
            setOpaque(false);
            int w = BARS * BAR_W + (BARS - 1) * BAR_GAP;
            setPreferredSize(new Dimension(w, BAR_H + 2));
            setMaximumSize(new Dimension(w, BAR_H + 2));
        }

        /**
         * Updates the displayed volume level and schedules a repaint.
         *
         * @param v new volume level (0–10)
         */
        void setValue(int v) {
            this.value = v;
            repaint();
        }

        /**
         * Paints the 10-bar volume strip.
         *
         * <p>Iterates over all {@value #BARS} bars left to right. Bars whose index is
         * less than {@link #value} are filled with {@link #FILLED}; the rest use
         * {@link #EMPTY}. A 1 px {@link #BORDER} rectangle is drawn over each bar.
         *
         * @param g the {@link Graphics} context provided by Swing
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            int y = (getHeight() - BAR_H) / 2;
            for (int i = 0; i < BARS; i++) {
                int x = i * (BAR_W + BAR_GAP);
                g2.setColor(i < value ? FILLED : EMPTY);
                g2.fillRect(x, y, BAR_W, BAR_H);
                g2.setColor(BORDER);
                g2.drawRect(x, y, BAR_W - 1, BAR_H - 1);
            }
        }
    }
}

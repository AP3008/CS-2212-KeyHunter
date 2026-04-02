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

public class SettingsPanel extends JPanel {

    private SoundManager soundManager;
    private PlayerProfile player;
    private Runnable onSettingChanged;

    private int volume;
    private boolean musicOn;
    private boolean sfxOn;

    private VolumeBarPanel barPanel;
    private PixelLabel valueLabel;
    private JCheckBox musicCheck;
    private JCheckBox sfxCheck;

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

    private JLabel makeArrowLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AssetLoader.getPixelFont(20f));
        lbl.setForeground(Color.WHITE);
        lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return lbl;
    }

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

    private static class VolumeBarPanel extends JPanel {

        private static final int BARS       = 10;
        private static final int BAR_W      = 10;
        private static final int BAR_H      = 18;
        private static final int BAR_GAP    = 3;
        private static final Color FILLED   = new Color(255, 255, 255);
        private static final Color EMPTY    = new Color(60, 60, 60);
        private static final Color BORDER   = new Color(120, 120, 120);

        private int value;

        VolumeBarPanel(int value) {
            this.value = value;
            setOpaque(false);
            int w = BARS * BAR_W + (BARS - 1) * BAR_GAP;
            setPreferredSize(new Dimension(w, BAR_H + 2));
            setMaximumSize(new Dimension(w, BAR_H + 2));
        }

        void setValue(int v) {
            this.value = v;
            repaint();
        }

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

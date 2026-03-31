package main.ui.screens;

import main.account.PlayerProfile;
import main.account.Settings;
import main.ui.AssetLoader;
import main.ui.SoundManager;
import main.ui.components.PixelLabel;

import javax.swing.*;
import java.awt.*;

public class SettingsPanel extends JPanel {

    private JSlider volumeSlider;
    private JCheckBox musicCheck;
    private JCheckBox sfxCheck;
    private SoundManager soundManager;
    private PlayerProfile player;

    public SettingsPanel(SoundManager soundManager, PlayerProfile player) {
        this.soundManager = soundManager;
        this.player = player;
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        Settings settings = player != null ? player.getSettings() : null;
        int vol = settings != null ? settings.getVolume() : 5;
        boolean music = settings != null ? settings.isMusicEnabled() : true;
        boolean sfx = settings != null ? settings.isSoundEffectsEnabled() : true;

        PixelLabel audioLabel = new PixelLabel("Audio Settings", 24f, new Color(255, 215, 0));
        audioLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        PixelLabel volLabel = new PixelLabel("Volume", 20f);
        volLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        volumeSlider = new JSlider(0, 10, vol);
        volumeSlider.setOpaque(false);
        volumeSlider.setForeground(Color.WHITE);
        volumeSlider.setFont(AssetLoader.getPixelFont(14f));
        volumeSlider.setMajorTickSpacing(5);
        volumeSlider.setMinorTickSpacing(1);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(true);
        volumeSlider.setMaximumSize(new Dimension(200, 45));
        volumeSlider.setAlignmentX(Component.CENTER_ALIGNMENT);

        musicCheck = new JCheckBox("Music", music);
        musicCheck.setFont(AssetLoader.getPixelFont(20f));
        musicCheck.setForeground(Color.WHITE);
        musicCheck.setOpaque(false);
        musicCheck.setFocusPainted(false);
        musicCheck.setAlignmentX(Component.CENTER_ALIGNMENT);

        sfxCheck = new JCheckBox("Sound Effects", sfx);
        sfxCheck.setFont(AssetLoader.getPixelFont(20f));
        sfxCheck.setForeground(Color.WHITE);
        sfxCheck.setOpaque(false);
        sfxCheck.setFocusPainted(false);
        sfxCheck.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(audioLabel);
        add(Box.createVerticalStrut(10));
        add(volLabel);
        add(volumeSlider);
        add(Box.createVerticalStrut(5));
        add(musicCheck);
        add(Box.createVerticalStrut(5));
        add(sfxCheck);

        volumeSlider.addChangeListener(e -> {
            int v = volumeSlider.getValue();
            soundManager.setVolume(v);
            if (player != null) player.getSettings().setVolume(v);
        });

        musicCheck.addActionListener(e -> {
            boolean enabled = musicCheck.isSelected();
            soundManager.setMusicEnabled(enabled);
            if (player != null) player.getSettings().setMusicEnabled(enabled);
        });

        sfxCheck.addActionListener(e -> {
            boolean enabled = sfxCheck.isSelected();
            soundManager.setSFXEnabled(enabled);
            if (player != null) player.getSettings().setSoundEffectsEnabled(enabled);
        });
    }
}

package main.ui.screens;

import main.account.ParentalControlService;
import main.account.PlayerStats;
import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;
import main.ui.components.StyledButton;
import main.ui.components.StyledTextField;
import main.ui.components.StyledPasswordField;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ParentalControlScreen extends BackgroundPanel implements Refreshable {

    private ScreenManager screenManager;
    private PixelLabel statusLabel;
    private PixelLabel statsDisplayLabel;
    private MenuKeyHandler keyHandler;

    private StyledTextField createUserField, createPassField;
    private StyledTextField resetUserField;
    private StyledPasswordField resetPassField;
    private StyledTextField statsUserField;

    public ParentalControlScreen(ScreenManager screenManager) {
        super("bg/generic-menu-bg.png");
        this.screenManager = screenManager;
        setLayout(new GridBagLayout());

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(0, 0, 0, 180));
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80), 2),
            BorderFactory.createEmptyBorder(15, 30, 15, 30)
        ));
        mainPanel.setOpaque(true);

        PixelLabel titleLabel = new PixelLabel("Parental Controls", 40f, new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new PixelLabel(" ", 16f, new Color(0, 220, 0));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- Create Account Section ---
        JPanel createSection = createSection("Create Account");
        createUserField = new StyledTextField(12);
        createUserField.setMaximumSize(new Dimension(220, 35));
        createPassField = new StyledTextField(12);
        createPassField.setMaximumSize(new Dimension(220, 35));
        StyledButton createBtn = new StyledButton("Create", 150, 40);
        createBtn.setMaximumSize(new Dimension(150, 40));

        JPanel createRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        createRow.setOpaque(false);
        createRow.add(new PixelLabelInline("User:", 16f));
        createRow.add(createUserField);
        createRow.add(new PixelLabelInline("Pass:", 16f));
        createRow.add(createPassField);
        createRow.add(createBtn);
        createSection.add(createRow);

        // --- Reset Password Section ---
        JPanel resetSection = createSection("Reset Password");
        resetUserField = new StyledTextField(12);
        resetUserField.setMaximumSize(new Dimension(220, 35));
        resetPassField = new StyledPasswordField(12);
        resetPassField.setMaximumSize(new Dimension(220, 35));
        StyledButton resetBtn = new StyledButton("Reset", 150, 40);
        resetBtn.setMaximumSize(new Dimension(150, 40));

        JPanel resetRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        resetRow.setOpaque(false);
        resetRow.add(new PixelLabelInline("User:", 16f));
        resetRow.add(resetUserField);
        resetRow.add(new PixelLabelInline("Pass:", 16f));
        resetRow.add(resetPassField);
        resetRow.add(resetBtn);
        resetSection.add(resetRow);

        // --- Player Stats Section ---
        JPanel statsSection = createSection("Player Stats");
        statsUserField = new StyledTextField(12);
        statsUserField.setMaximumSize(new Dimension(220, 35));
        StyledButton viewStatsBtn = new StyledButton("View", 100, 40);
        viewStatsBtn.setMaximumSize(new Dimension(100, 40));
        StyledButton resetStatsBtn = new StyledButton("Reset Stats", 140, 40);
        resetStatsBtn.setMaximumSize(new Dimension(140, 40));

        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        statsRow.setOpaque(false);
        statsRow.add(new PixelLabelInline("User:", 16f));
        statsRow.add(statsUserField);
        statsRow.add(viewStatsBtn);
        statsRow.add(resetStatsBtn);
        statsSection.add(statsRow);

        statsDisplayLabel = new PixelLabel(" ", 16f);
        statsDisplayLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsSection.add(Box.createVerticalStrut(5));
        statsSection.add(statsDisplayLabel);

        // --- Reset High Scores ---
        StyledButton resetHSBtn = new StyledButton("Reset All High Scores", 280, 45);
        resetHSBtn.setMaximumSize(new Dimension(280, 45));
        resetHSBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        StyledButton backBtn = new StyledButton("Back");
        backBtn.setMaximumSize(new Dimension(250, 50));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(statusLabel);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(createSection);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(resetSection);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(statsSection);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(resetHSBtn);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(backBtn);

        add(mainPanel);

        ParentalControlService pcs = screenManager.getParentalControlService();

        createBtn.addActionListener(e -> {
            String user = createUserField.getText().trim();
            String pass = createPassField.getText().trim();
            if (user.isEmpty() || pass.isEmpty()) {
                setStatus("Please fill in all fields", false);
                return;
            }
            pcs.createAccount(user, pass);
            setStatus("Account created for: " + user, true);
            createUserField.setText("");
            createPassField.setText("");
        });

        resetBtn.addActionListener(e -> {
            String user = resetUserField.getText().trim();
            String pass = new String(resetPassField.getPassword()).trim();
            if (user.isEmpty() || pass.isEmpty()) {
                setStatus("Please fill in all fields", false);
                return;
            }
            pcs.resetPassword(user, pass);
            setStatus("Password reset for: " + user, true);
            resetUserField.setText("");
            resetPassField.setText("");
        });

        viewStatsBtn.addActionListener(e -> {
            String user = statsUserField.getText().trim();
            if (user.isEmpty()) {
                setStatus("Enter a username", false);
                return;
            }
            PlayerStats stats = pcs.viewPlayerStats(user);
            if (stats != null) {
                statsDisplayLabel.setText(String.format(
                    "WPM: %.1f | Peak: %.1f | Acc: %.1f%% | Words: %d | Sessions: %d",
                    stats.getAverageWPM(), stats.getPeakWPM(), stats.getOverallAccuracy(),
                    stats.getTotalWordsCorrect(), stats.getTotalSessions()
                ));
            } else {
                statsDisplayLabel.setText("Player not found");
            }
        });

        resetStatsBtn.addActionListener(e -> {
            String user = statsUserField.getText().trim();
            if (user.isEmpty()) {
                setStatus("Enter a username", false);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                "Reset all stats for " + user + "?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                pcs.resetPlayerStats(user);
                setStatus("Stats reset for: " + user, true);
                statsDisplayLabel.setText(" ");
            }
        });

        resetHSBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Reset ALL high scores? This cannot be undone.", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                pcs.resetHighScores();
                screenManager.getPersistence().saveHighScores(screenManager.getHighScoreTable());
                setStatus("All high scores reset", true);
            }
        });

        backBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.MAIN_MENU));

        List<JComponent> navs = new ArrayList<>();
        navs.add(createUserField);
        navs.add(createPassField);
        navs.add(createBtn);
        navs.add(resetUserField);
        navs.add(resetPassField);
        navs.add(resetBtn);
        navs.add(statsUserField);
        navs.add(viewStatsBtn);
        navs.add(resetStatsBtn);
        navs.add(resetHSBtn);
        navs.add(backBtn);
        keyHandler = new MenuKeyHandler(navs);
        keyHandler.install(this);
    }

    private JPanel createSection(String title) {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setOpaque(false);
        section.setAlignmentX(Component.CENTER_ALIGNMENT);
        PixelLabel label = new PixelLabel(title, 22f, new Color(200, 200, 200));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        section.add(label);
        section.add(Box.createVerticalStrut(5));
        return section;
    }

    private void setStatus(String msg, boolean success) {
        statusLabel.setForeground(success ? new Color(0, 220, 0) : new Color(255, 80, 80));
        statusLabel.setText(msg);
    }

    @Override
    public void onScreenShown() {
        statusLabel.setText(" ");
        statsDisplayLabel.setText(" ");
    }

    /** Inline pixel label for form rows (left-aligned, no center) */
    private static class PixelLabelInline extends JLabel {
        PixelLabelInline(String text, float size) {
            super(text);
            setFont(main.ui.AssetLoader.getPixelFont(size));
            setForeground(Color.WHITE);
        }
    }
}

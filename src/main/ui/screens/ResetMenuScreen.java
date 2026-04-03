package main.ui.screens;

import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.ImageButton;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.Arrays;

/**
 * Parental controls sub-menu that groups the three reset operations available
 * to parents.
 *
 * <p>Presents four navigation buttons:
 * <ul>
 *   <li><b>Reset Password</b> — navigates to {@link ResetPasswordParentalScreen}</li>
 *   <li><b>Reset Stats</b> — navigates to {@link ResetStatsScreen}</li>
 *   <li><b>Reset High Scores</b> — navigates to {@link ResetHighScoresScreen}</li>
 *   <li><b>Back</b> — returns to {@link ParentalControlScreen}</li>
 * </ul>
 *
 * <p>This screen is registered in {@link main.ui.ScreenManager} under the key
 * {@code ScreenManager.RESET_MENU}. It is opened from
 * {@link ParentalControlScreen}.
 *
 * @author
 */
public class ResetMenuScreen extends BackgroundPanel implements Refreshable {

    /** Keyboard navigation handler that cycles focus between the menu buttons. */
    private MenuKeyHandler keyHandler;

    /**
     * Constructs the reset menu and wires all navigation buttons.
     *
     * <p>Each button delegates to {@link ScreenManager#showScreen(String)} with
     * the appropriate screen constant. The Escape key is also mapped to return
     * to {@link ParentalControlScreen}.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to
     *                      switch screens
     */
    public ResetMenuScreen(ScreenManager screenManager) {
        super("bg/generic-menu-bg.png");
        setLayout(new GridBagLayout());

        JPanel contentPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(0, 0, 0, 180));
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80), 2),
            BorderFactory.createEmptyBorder(30, 50, 30, 50)
        ));
        contentPanel.setOpaque(false);

        PixelLabel titleLabel = new PixelLabel("Reset Menu", 48f, new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageButton resetPasswordBtn = new ImageButton("reset-password-button");
        resetPasswordBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetPasswordBtn.setMaximumSize(new Dimension(300, 65));

        ImageButton resetStatsBtn = new ImageButton("reset-stats-button");
        resetStatsBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetStatsBtn.setMaximumSize(new Dimension(300, 65));

        ImageButton resetHighScoresBtn = new ImageButton("reset-highscores-button");
        resetHighScoresBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetHighScoresBtn.setMaximumSize(new Dimension(300, 65));

        ImageButton backBtn = new ImageButton("back-button");
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.setMaximumSize(new Dimension(250, 55));

        resetPasswordBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.RESET_PASSWORD_PARENTAL));
        resetStatsBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.RESET_STATS));
        resetHighScoresBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.RESET_HIGH_SCORES));
        backBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.PARENTAL_CONTROL));

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(30));
        contentPanel.add(resetPasswordBtn);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(resetStatsBtn);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(resetHighScoresBtn);
        contentPanel.add(Box.createVerticalStrut(25));
        contentPanel.add(backBtn);

        add(contentPanel);

        keyHandler = new MenuKeyHandler(Arrays.asList(resetPasswordBtn, resetStatsBtn, resetHighScoresBtn, backBtn));
        keyHandler.install(this);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBack");
        getActionMap().put("goBack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                screenManager.showScreen(ScreenManager.PARENTAL_CONTROL);
            }
        });
    }

    /**
     * Called by {@link ScreenManager} each time this screen is made visible.
     *
     * <p>Resets keyboard focus to the first focusable menu button via
     * {@link MenuKeyHandler#resetFocus()}.
     */
    @Override
    public void onScreenShown() {
        keyHandler.resetFocus();
    }
}

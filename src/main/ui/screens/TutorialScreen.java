package main.ui.screens;

import main.ui.AssetLoader;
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
 * A read-only tutorial screen that explains how to play KeyHunter.
 * <p>
 * Displays a scrollable {@link javax.swing.JTextArea} containing static instructions covering
 * game mechanics, the three game modes (Normal, Timed, Endless), the streak-bonus system,
 * and all available power-ups (Time Slowdown, Extra Life). The content is set once at
 * construction time and never changes at runtime. The only interactive element is a Back
 * button (and Escape key) that returns to {@link MainMenuScreen}
 * ({@code ScreenManager.MAIN_MENU}).
 * </p>
 * <p>
 * This screen is shown by {@link ScreenManager} from {@link MainMenuScreen} when the Tutorial
 * button is pressed. It implements {@link main.ui.Refreshable} solely to reset keyboard focus
 * each time it is made visible.
 * </p>
 *
 * @author
 */
public class TutorialScreen extends BackgroundPanel implements Refreshable {

    /** Handles keyboard (arrow-key / Enter) navigation; only the Back button is navigable here. */
    private MenuKeyHandler keyHandler;

    /**
     * Constructs the tutorial screen. Builds a semi-transparent content panel containing a
     * title label, a scrollable read-only {@link javax.swing.JTextArea} with the full
     * tutorial text, and a Back button. Also registers an Escape-key action that navigates
     * back to {@link MainMenuScreen}.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to switch screens;
     *                      referenced only for navigation (no data is read from it at runtime)
     */
    public TutorialScreen(ScreenManager screenManager) {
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
            BorderFactory.createEmptyBorder(25, 40, 25, 40)
        ));
        contentPanel.setOpaque(false);

        PixelLabel titleLabel = new PixelLabel("Tutorial", 48f, new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea tutorialText = new JTextArea();
        tutorialText.setFont(AssetLoader.getPixelFont(20f));
        tutorialText.setBackground(new Color(30, 30, 30));
        tutorialText.setForeground(Color.WHITE);
        tutorialText.setEditable(false);
        tutorialText.setFocusable(false);
        tutorialText.setLineWrap(true);
        tutorialText.setWrapStyleWord(true);
        tutorialText.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        tutorialText.setText(
            "Welcome to KeyHunter!\n\n" +
            "HOW TO PLAY:\n" +
            "Words will appear on screen attached to flying ducks.\n" +
            "Type the words correctly before they escape!\n" +
            "Each correct letter turns green. Complete a word to\n" +
            "shoot down the duck and score points.\n\n" +
            "GAME MODES:\n" +
            "- Normal: Progress through 10 levels of increasing\n" +
            "  difficulty. You have 3 lives - lose one each time\n" +
            "  a word escapes.\n" +
            "- Timed: Score as many points as you can in 60\n" +
            "  seconds! No lives to worry about.\n" +
            "- Endless: Play until you run out of lives. Words\n" +
            "  get progressively harder.\n\n" +
            "STREAK BONUS:\n" +
            "Complete 10 words in a row to activate DOUBLE POINTS\n" +
            "for 10 seconds! The streak bar shows your progress.\n\n" +
            "TIME SLOWDOWN:\n" +
            "Some ducks carry a special powerup shown by blue\n" +
            "text. Type their word to activate TIME SLOWDOWN for\n" +
            "5 seconds - all ducks slow to half speed!\n\n" +
            "EXTRA LIFE:\n" +
            "Rarely, a duck may carry an extra life powerup shown\n" +
            "by pink text. Type their word to gain +1 life! This\n" +
            "powerup only appears in Normal and Endless modes when\n" +
            "you have fewer than 4 lives.\n\n" +
            "CONTROLS:\n" +
            "- Type letters to match words on screen\n" +
            "- ESC to pause during gameplay\n" +
            "- Arrow keys to navigate menus\n" +
            "- ENTER to select menu options"
        );

        JScrollPane scrollPane = new JScrollPane(tutorialText);
        scrollPane.setPreferredSize(new Dimension(550, 380));
        scrollPane.setMaximumSize(new Dimension(550, 380));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80), 2));
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        scrollPane.getViewport().setBackground(new Color(30, 30, 30));

        ImageButton backBtn = new ImageButton("back-button");
        backBtn.setMaximumSize(new Dimension(250, 55));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.MAIN_MENU));

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(scrollPane);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(backBtn);

        add(contentPanel);

        keyHandler = new MenuKeyHandler(Arrays.asList(backBtn));
        keyHandler.install(this);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBack");
        getActionMap().put("goBack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                screenManager.showScreen(ScreenManager.MAIN_MENU);
            }
        });
    }

    /**
     * Called by {@link ScreenManager} each time this screen becomes visible. Resets keyboard
     * focus to the Back button via {@link MenuKeyHandler#resetFocus()}. No data refresh is
     * needed because the tutorial content is entirely static.
     */
    @Override
    public void onScreenShown() {
        keyHandler.resetFocus();
    }
}

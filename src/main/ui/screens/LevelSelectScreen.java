package main.ui.screens;

import main.account.PlayerProfile;
import main.modes.ModeType;
import main.ui.Refreshable;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;
import main.ui.components.ImageButton;
import main.ui.components.MenuKeyHandler;
import main.ui.components.PixelLabel;
import main.ui.components.StyledButton;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * A screen that displays a 2-row x 5-column grid of level buttons (levels 1–10) for the
 * Normal game mode, allowing the player to start a specific level.
 * <p>
 * Each time the screen is shown, {@link #onScreenShown()} consults the current
 * {@link main.account.PlayerProfile} to determine which levels are unlocked. Locked levels
 * are displayed with an "X" label and are disabled (not clickable). Unlocked levels show
 * their number and invoke {@code ScreenManager.startGame(ModeType.NORMAL, level)} when
 * clicked. The Back button and the Escape key return to {@link GameModeSelectScreen}
 * ({@code ScreenManager.MODE_SELECT}).
 * </p>
 * <p>
 * This screen is shown by {@link ScreenManager} from {@link GameModeSelectScreen} when the
 * Normal button is pressed. It implements {@link main.ui.Refreshable} so the grid is rebuilt
 * on every visit to reflect the player's latest progress.
 * </p>
 *
 * @author
 */
public class LevelSelectScreen extends BackgroundPanel implements Refreshable {

    /** Reference to the application-wide screen manager used to navigate and start game sessions. */
    private ScreenManager screenManager;

    /**
     * Array of ten level buttons indexed 0–9 (corresponding to levels 1–10). Disabled and
     * labelled "X" for locked levels; enabled and labelled with the level number when unlocked.
     */
    private StyledButton[] levelButtons = new StyledButton[10];

    /** Handles keyboard navigation among the currently enabled (unlocked) level buttons and Back. */
    private MenuKeyHandler keyHandler;

    /** Button that navigates back to {@link GameModeSelectScreen}. */
    private ImageButton backBtn;

    /**
     * Constructs the level-select screen. Builds a {@link javax.swing.JPanel} grid of ten
     * {@link main.ui.components.StyledButton} instances, attaches action listeners that start
     * Normal-mode games, adds a Back button, and performs an initial call to
     * {@link #rebuildKeyHandler()} to set up keyboard navigation.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to switch screens
     *                      and to launch game sessions
     */
    public LevelSelectScreen(ScreenManager screenManager) {
        super("bg/generic-menu-bg.png");
        this.screenManager = screenManager;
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

        PixelLabel titleLabel = new PixelLabel("Select Level", 48f, new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel gridPanel = new JPanel(new GridLayout(2, 5, 15, 15));
        gridPanel.setOpaque(false);
        gridPanel.setMaximumSize(new Dimension(600, 230));
        gridPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        for (int i = 0; i < 10; i++) {
            final int level = i + 1;
            levelButtons[i] = new StyledButton(String.valueOf(level), 100, 100);
            levelButtons[i].addActionListener(e -> screenManager.startGame(ModeType.NORMAL, level));
            gridPanel.add(levelButtons[i]);
        }

        backBtn = new ImageButton("back-button");
        backBtn.setMaximumSize(new Dimension(250, 55));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.MODE_SELECT));

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(gridPanel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(backBtn);

        add(contentPanel);

        rebuildKeyHandler();
    }

    /**
     * Called by {@link ScreenManager} each time this screen becomes visible. Re-evaluates the
     * current {@link main.account.PlayerProfile}'s unlocked levels and updates each button's
     * enabled state and label accordingly, then calls {@link #rebuildKeyHandler()} so that
     * keyboard navigation only includes currently enabled buttons.
     */
    @Override
    public void onScreenShown() {
        PlayerProfile player = screenManager.getAccountManager().getCurrentPlayer();
        if (player != null) {
            for (int i = 0; i < 10; i++) {
                boolean unlocked = player.isLevelUnlocked(i + 1);
                levelButtons[i].setEnabled(unlocked);
                levelButtons[i].setText(unlocked ? String.valueOf(i + 1) : "X");
            }
        }
        rebuildKeyHandler();
    }

    /**
     * Rebuilds the {@link MenuKeyHandler} to include only the currently enabled (unlocked)
     * level buttons plus the Back button. Any previously installed key handler is uninstalled
     * first to avoid duplicate key bindings. Also re-registers the Escape-key action to
     * navigate back to {@link GameModeSelectScreen}. Called from the constructor and from
     * {@link #onScreenShown()} after the unlock state may have changed.
     */
    private void rebuildKeyHandler() {
        List<JComponent> navigables = new ArrayList<>();
        for (StyledButton btn : levelButtons) {
            if (btn.isEnabled()) {
                navigables.add(btn);
            }
        }
        navigables.add(backBtn);
        if (keyHandler != null) keyHandler.uninstall();
        keyHandler = new MenuKeyHandler(navigables);
        keyHandler.install(this);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "goBack");
        getActionMap().put("goBack", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                screenManager.showScreen(ScreenManager.MODE_SELECT);
            }
        });
    }
}

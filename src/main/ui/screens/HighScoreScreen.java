package main.ui.screens;

import main.modes.ModeType;
import main.persistence.HighScoreTable;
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
import java.util.Arrays;

/**
 * A screen that displays the top-10 high scores for each game mode (Normal, Timed, Endless).
 * <p>
 * Three tab-style buttons allow the player to switch between modes; selecting a tab calls
 * {@link #refreshScores()} to repopulate the scores list from the
 * {@link main.persistence.HighScoreTable} obtained via {@link ScreenManager#getHighScoreTable()}.
 * Scores are ranked 1–10; unfilled slots show "---". The Back button and the Escape key
 * return to {@link MainMenuScreen} ({@code ScreenManager.MAIN_MENU}).
 * </p>
 * <p>
 * This screen is shown by {@link ScreenManager} from {@link MainMenuScreen} when the High
 * Scores button is pressed. It implements {@link main.ui.Refreshable} so the scores are
 * refreshed (and reset to the Normal tab) each time the screen becomes visible.
 * </p>
 *
 * @author
 */
public class HighScoreScreen extends BackgroundPanel implements Refreshable {

    /** Reference to the application-wide screen manager used to navigate and fetch score data. */
    private ScreenManager screenManager;

    /** Container panel that is repopulated with score rows each time the active mode changes. */
    private JPanel scoresPanel;

    /** The game mode whose scores are currently displayed; defaults to {@link ModeType#NORMAL}. */
    private ModeType currentMode = ModeType.NORMAL;

    /** Tab button that switches the view to Normal-mode high scores. */
    private StyledButton normalBtn;

    /** Tab button that switches the view to Timed-mode high scores. */
    private StyledButton timedBtn;

    /** Tab button that switches the view to Endless-mode high scores. */
    private StyledButton endlessBtn;

    /** Handles keyboard (arrow-key / Enter) navigation among the tab buttons and Back. */
    private MenuKeyHandler keyHandler;

    /**
     * Constructs the high-score screen. Builds the semi-transparent content panel containing
     * a title, three mode-tab buttons, a scrollable scores area, and a Back button. Attaches
     * action listeners on the tab buttons to update {@code currentMode} and refresh the
     * displayed list. Sets up keyboard navigation and the Escape-key shortcut.
     *
     * @param screenManager the application-wide {@link ScreenManager} used to switch screens
     *                      and to retrieve the {@link main.persistence.HighScoreTable}
     */
    public HighScoreScreen(ScreenManager screenManager) {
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

        PixelLabel titleLabel = new PixelLabel("High Scores", 48f, new Color(255, 215, 0));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel tabPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        tabPanel.setOpaque(false);
        normalBtn = new StyledButton("Normal", 150, 45);
        timedBtn = new StyledButton("Timed", 150, 45);
        endlessBtn = new StyledButton("Endless", 150, 45);
        tabPanel.add(normalBtn);
        tabPanel.add(timedBtn);
        tabPanel.add(endlessBtn);
        tabPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        tabPanel.setMaximumSize(new Dimension(500, 50));

        normalBtn.addActionListener(e -> { currentMode = ModeType.NORMAL; refreshScores(); });
        timedBtn.addActionListener(e -> { currentMode = ModeType.TIMED; refreshScores(); });
        endlessBtn.addActionListener(e -> { currentMode = ModeType.ENDLESS; refreshScores(); });

        scoresPanel = new JPanel();
        scoresPanel.setLayout(new BoxLayout(scoresPanel, BoxLayout.Y_AXIS));
        scoresPanel.setOpaque(false);
        scoresPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel scoresWrapper = new JPanel(new BorderLayout());
        scoresWrapper.setOpaque(false);
        scoresWrapper.setMaximumSize(new Dimension(550, 350));
        scoresWrapper.setPreferredSize(new Dimension(550, 350));
        scoresWrapper.add(scoresPanel, BorderLayout.NORTH);
        scoresWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

        ImageButton backBtn = new ImageButton("back-button");
        backBtn.setMaximumSize(new Dimension(250, 55));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> screenManager.showScreen(ScreenManager.MAIN_MENU));

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(tabPanel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(scoresWrapper);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(backBtn);

        add(contentPanel);

        keyHandler = new MenuKeyHandler(Arrays.asList(normalBtn, timedBtn, endlessBtn, backBtn));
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
     * Called by {@link ScreenManager} each time this screen becomes visible. Refreshes the
     * scores list for the currently selected mode and resets keyboard focus to the first
     * navigable component via {@link MenuKeyHandler#resetFocus()}.
     */
    @Override
    public void onScreenShown() {
        refreshScores();
        keyHandler.resetFocus();
    }

    /**
     * Clears and repopulates {@code scoresPanel} with a header row and up to 10 score rows
     * for {@code currentMode}. Score data is retrieved from {@link main.persistence.HighScoreTable}
     * via {@link ScreenManager#getHighScoreTable()}. Entries are fetched with
     * {@code HighScoreTable.getTop(ModeType, int)}; slots with no data display "---". Odd and
     * even rows alternate between white and light-grey label colours. The panel is revalidated
     * and repainted after population.
     */
    private void refreshScores() {
        scoresPanel.removeAll();

        JPanel headerRow = createRow("#", "Player", "Score", new Color(255, 215, 0));
        scoresPanel.add(headerRow);
        scoresPanel.add(Box.createVerticalStrut(5));

        HighScoreTable table = screenManager.getHighScoreTable();
        var entries = table.getTop(currentMode, 10);

        for (int i = 0; i < 10; i++) {
            String rank = String.valueOf(i + 1);
            String name = "---";
            String score = "---";
            if (i < entries.length && entries[i] != null) {
                name = entries[i].getUsername();
                score = String.valueOf(entries[i].getScore());
            }
            Color rowColor = (i % 2 == 0) ? new Color(255, 255, 255) : new Color(200, 200, 200);
            JPanel row = createRow(rank, name, score, rowColor);
            scoresPanel.add(row);
        }

        scoresPanel.revalidate();
        scoresPanel.repaint();
    }

    /**
     * Creates a single display row containing three equally-spaced {@link main.ui.components.PixelLabel}
     * instances for the rank, player name, and score. Used for both the header row (with a
     * gold colour) and the data rows in the scores list.
     *
     * @param rank      the rank number or column heading (e.g. "1" or "#")
     * @param name      the player's username or column heading (e.g. "Player")
     * @param score     the score value or column heading (e.g. "Score")
     * @param textColor the {@link Color} applied to all three labels in this row
     * @return a transparent {@link JPanel} using a 1x3 {@link java.awt.GridLayout} containing
     *         the three labels
     */
    private JPanel createRow(String rank, String name, String score, Color textColor) {
        JPanel row = new JPanel(new GridLayout(1, 3));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(550, 30));

        PixelLabel rankLabel = new PixelLabel(rank, 22f, textColor);
        PixelLabel nameLabel = new PixelLabel(name, 22f, textColor);
        PixelLabel scoreLabel = new PixelLabel(score, 22f, textColor);

        row.add(rankLabel);
        row.add(nameLabel);
        row.add(scoreLabel);
        return row;
    }
}

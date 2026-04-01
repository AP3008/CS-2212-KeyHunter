package main.ui.screens;

import main.engine.GameEngine;
import main.engine.GameSession;
import main.engine.GameState;
import main.engine.RunResult;
import main.engine.ScoreManager;
import main.gameplay.WordTarget;
import main.modes.ModeType;
import main.ui.AssetLoader;
import main.ui.ScreenManager;
import main.ui.components.BackgroundPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class GameScreen extends BackgroundPanel implements ActionListener {

    private ScreenManager screenManager;
    private Timer gameTimer;
    private long lastNanoTime;
    private Map<WordTarget, int[]> targetPositions;
    private Random random;
    private PauseOverlay pauseOverlay;
    private LevelPassedOverlay levelPassedOverlay;
    private boolean paused;
    private boolean levelPassedShowing;
    private int lastLevel;
    private boolean lastDoublePointsState;

    private BufferedImage heartImg;
    private BufferedImage duckFrame;

    private static final double PLAYFIELD_X_MIN_RATIO = 50.0 / 1024;
    private static final double PLAYFIELD_X_MAX_RATIO = 750.0 / 1024;
    private static final double PLAYFIELD_Y_MIN_RATIO = 90.0 / 768;
    private static final double PLAYFIELD_Y_MAX_RATIO = 600.0 / 768;
    private static final int TARGET_PADDING = 20;

    public GameScreen(ScreenManager screenManager) {
        super("bg/generic-menu-bg.png");
        this.screenManager = screenManager;
        this.targetPositions = new HashMap<>();
        this.random = new Random();
        this.paused = false;
        this.levelPassedShowing = false;

        setLayout(null);
        setFocusable(true);

        heartImg = AssetLoader.loadImage("sprites/pixel-heart.png");
        extractDuckFrame();

        pauseOverlay = new PauseOverlay(this);
        pauseOverlay.setVisible(false);
        add(pauseOverlay);

        levelPassedOverlay = new LevelPassedOverlay(this);
        levelPassedOverlay.setVisible(false);
        add(levelPassedOverlay);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int pw = 400, ph = 400;
                pauseOverlay.setBounds((getWidth() - pw) / 2, (getHeight() - ph) / 2, pw, ph);
                levelPassedOverlay.setBounds((getWidth() - pw) / 2, (getHeight() - ph) / 2, pw, ph);
            }
        });

        gameTimer = new Timer(16, this);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (paused || levelPassedShowing) return;
                char c = e.getKeyChar();
                if (c != KeyEvent.CHAR_UNDEFINED && !Character.isISOControl(c)) {
                    GameEngine engine = screenManager.getGameEngine();
                    engine.handleKeystroke(c);
                    screenManager.getSoundManager().playSFX("99 - Dead Duck Falls (SFX).wav");
                    repaint();
                }
            }

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE && !levelPassedShowing) {
                    togglePause();
                }
            }
        });
    }

    private void extractDuckFrame() {
        BufferedImage spritesheet = AssetLoader.loadImage("sprites/duck-spritesheet.png");
        if (spritesheet != null) {
            int fw = Math.min(34, spritesheet.getWidth());
            int fh = Math.min(34, spritesheet.getHeight());
            duckFrame = spritesheet.getSubimage(0, 0, fw, fh);
        }
    }

    public void startGameLoop() {
        targetPositions.clear();
        paused = false;
        levelPassedShowing = false;
        pauseOverlay.setVisible(false);
        levelPassedOverlay.setVisible(false);
        lastNanoTime = System.nanoTime();
        GameEngine engine = screenManager.getGameEngine();
        lastLevel = engine.getSession().getLevel();
        lastDoublePointsState = engine.getScoreManager().isDoublePointsActive();
        screenManager.getSoundManager().playMusic("in-game-bg.wav");
        gameTimer.start();
        requestFocusInWindow();
    }

    public void stopGameLoop() {
        gameTimer.stop();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (paused) return;

        long now = System.nanoTime();
        double delta = (now - lastNanoTime) / 1_000_000_000.0;
        lastNanoTime = now;
        delta = Math.min(delta, 0.05);

        GameEngine engine = screenManager.getGameEngine();
        engine.update(delta);

        assignPositionsToNewTargets(engine.getActiveTargets());
        removeStalePositions(engine.getActiveTargets());

        GameSession session = engine.getSession();
        if (session.getState() == GameState.GAME_OVER) {
            gameTimer.stop();
            screenManager.getSoundManager().stopMusic();
            RunResult result = engine.endSession();
            if (session.getModeType() == ModeType.TIMED) {
                screenManager.getSoundManager().playSFX("06. Clear.wav");
                screenManager.showLevelComplete(result);
            } else {
                screenManager.getSoundManager().playSFX("10. Game Over.wav");
                screenManager.showGameOver(result);
            }
            return;
        }

        // Detect level clear (Normal mode)
        int currentLevel = session.getLevel();
        if (currentLevel != lastLevel && session.getModeType() == ModeType.NORMAL) {
            if (lastLevel == 10) {
                // Completed level 10 -> Congratulations
                gameTimer.stop();
                screenManager.getSoundManager().stopMusic();
                screenManager.getSoundManager().playSFX("06. Clear.wav");
                RunResult result = engine.endSession();
                screenManager.showCongratulations(result);
                lastLevel = currentLevel;
                return;
            } else {
                // Completed levels 1-9 -> Level Passed overlay
                screenManager.getSoundManager().playSFX("06. Clear.wav");
                showLevelPassed();
                lastLevel = currentLevel;
            }
        }

        // Detect double points activation
        boolean doubleNow = engine.getScoreManager().isDoublePointsActive();
        if (doubleNow && !lastDoublePointsState) {
            screenManager.getSoundManager().playSFX("Double-points-active.wav");
        }
        lastDoublePointsState = doubleNow;

        repaint();
    }

    private void assignPositionsToNewTargets(List<WordTarget> targets) {
        int w = getWidth();
        int h = getHeight();
        int xMin = (int)(w * PLAYFIELD_X_MIN_RATIO);
        int xMax = (int)(w * PLAYFIELD_X_MAX_RATIO);
        int yMin = (int)(h * PLAYFIELD_Y_MIN_RATIO);
        int yMax = (int)(h * PLAYFIELD_Y_MAX_RATIO);

        for (WordTarget t : targets) {
            if (!targetPositions.containsKey(t)) {
                int x = xMin + random.nextInt(Math.max(1, xMax - xMin));
                int y = yMin + random.nextInt(Math.max(1, yMax - yMin));

                for (int attempt = 0; attempt < 10; attempt++) {
                    boolean overlap = false;
                    for (int[] pos : targetPositions.values()) {
                        if (Math.abs(pos[0] - x) < 120 && Math.abs(pos[1] - y) < 50) {
                            overlap = true;
                            break;
                        }
                    }
                    if (!overlap) break;
                    x = xMin + random.nextInt(Math.max(1, xMax - xMin));
                    y = yMin + random.nextInt(Math.max(1, yMax - yMin));
                }

                targetPositions.put(t, new int[]{x, y});
            }
        }
    }

    private void removeStalePositions(List<WordTarget> activeTargets) {
        targetPositions.keySet().removeIf(t -> !activeTargets.contains(t));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        GameEngine engine = screenManager.getGameEngine();
        if (engine.getSession() == null) return;

        drawTargets(g2, engine);
        drawHUD(g2, engine);
    }

    private void drawTargets(Graphics2D g2, GameEngine engine) {
        List<WordTarget> targets = engine.getActiveTargets();
        Font wordFont = AssetLoader.getPixelFont(24f);

        for (WordTarget target : targets) {
            int[] pos = targetPositions.get(target);
            if (pos == null) continue;

            String text = target.getWord().getText();
            int progress = target.getProgressIndex();

            g2.setFont(wordFont);
            FontMetrics fm = g2.getFontMetrics();
            int textW = fm.stringWidth(text);
            int textH = fm.getHeight();

            int boxW = textW + TARGET_PADDING * 2;
            int boxH = textH + TARGET_PADDING;
            int duckSize = 40;
            int duckOffsetX = -duckSize - 5;

            // Draw duck sprite
            if (duckFrame != null) {
                g2.drawImage(duckFrame, pos[0] + duckOffsetX, pos[1] - duckSize / 2 + boxH / 2 - 5, duckSize, duckSize, null);
            }

            // TTL bar above word
            double ttlRatio = 1.0 - (target.getTimeAlive() / target.getTtl());
            ttlRatio = Math.max(0, Math.min(1, ttlRatio));
            int barW = boxW;
            int barH = 4;
            int barY = pos[1] - barH - 3;
            g2.setColor(new Color(40, 40, 40, 150));
            g2.fillRect(pos[0], barY, barW, barH);
            Color barColor = ttlRatio > 0.5 ? new Color(0, 200, 0) : ttlRatio > 0.25 ? new Color(255, 200, 0) : new Color(255, 50, 50);
            g2.setColor(barColor);
            g2.fillRect(pos[0], barY, (int)(barW * ttlRatio), barH);

            // Dark rounded background behind text
            g2.setColor(new Color(20, 20, 20, 200));
            g2.fillRoundRect(pos[0], pos[1], boxW, boxH, 8, 8);
            g2.setColor(new Color(80, 80, 80));
            g2.drawRoundRect(pos[0], pos[1], boxW, boxH, 8, 8);

            // Draw text: typed chars green, remaining white
            int textX = pos[0] + TARGET_PADDING;
            int textY = pos[1] + TARGET_PADDING / 2 + fm.getAscent();

            for (int i = 0; i < text.length(); i++) {
                if (i < progress) {
                    g2.setColor(new Color(0, 220, 0));
                } else {
                    g2.setColor(Color.WHITE);
                }
                String ch = String.valueOf(text.charAt(i));
                g2.drawString(ch, textX, textY);
                textX += fm.stringWidth(ch);
            }
        }
    }

    private void drawHUD(Graphics2D g2, GameEngine engine) {
        GameSession session = engine.getSession();
        ScoreManager scoreManager = engine.getScoreManager();

        // HUD bar background
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(0, 0, getWidth(), 70);

        Font hudFont = AssetLoader.getPixelFont(28f);
        Font smallFont = AssetLoader.getPixelFont(20f);
        g2.setFont(hudFont);

        // Score (left)
        g2.setColor(Color.WHITE);
        g2.drawString("Score: " + session.getScore(), 20, 35);

        // Mode info (center)
        String modeInfo = "";
        ModeType mode = session.getModeType();
        if (mode == ModeType.NORMAL) {
            modeInfo = "Level " + session.getLevel();
        } else if (mode == ModeType.TIMED) {
            long elapsed = session.getElapsedTime();
            int remaining = Math.max(0, 60 - (int)(elapsed / 1000));
            modeInfo = "Time: " + remaining + "s";
        } else if (mode == ModeType.ENDLESS) {
            modeInfo = "Endless";
        }
        FontMetrics fm = g2.getFontMetrics();
        int modeX = (getWidth() - fm.stringWidth(modeInfo)) / 2;
        g2.drawString(modeInfo, modeX, 35);

        // Lives (right) - heart sprites (skip for Timed mode — no lives)
        if (mode != ModeType.TIMED) {
            int heartSize = 28;
            int heartsX = getWidth() - 20 - (session.getLives() * (heartSize + 5));
            for (int i = 0; i < session.getLives(); i++) {
                if (heartImg != null) {
                    g2.drawImage(heartImg, heartsX + i * (heartSize + 5), 8, heartSize, heartSize, null);
                } else {
                    g2.setColor(new Color(255, 50, 50));
                    g2.fillOval(heartsX + i * (heartSize + 5), 8, heartSize, heartSize);
                }
            }
        }

        // Streak bar (bottom of HUD)
        g2.setFont(smallFont);
        int streak = scoreManager.getStreak();
        boolean doubleActive = scoreManager.isDoublePointsActive();

        if (doubleActive) {
            g2.setColor(new Color(255, 215, 0));
            g2.drawString("DOUBLE POINTS!", 20, 60);
        } else {
            // Streak progress bar
            g2.setColor(new Color(60, 60, 60));
            g2.fillRect(20, 50, 200, 12);
            int streakFill = (int)((streak / 10.0) * 200);
            g2.setColor(new Color(255, 165, 0));
            g2.fillRect(20, 50, streakFill, 12);
            g2.setColor(new Color(180, 180, 180));
            g2.drawString("Streak: " + streak + "/10", 230, 62);
        }

        // WPM (right side of bottom row)
        double elapsedMinutes = session.getElapsedTime() / 60000.0;
        double wpm = (elapsedMinutes > 0) ? engine.getAccuracyTracker().getWordsCorrect() / elapsedMinutes : 0;
        String wpmText = String.format("WPM: %.1f", wpm);
        g2.setFont(smallFont);
        FontMetrics smFm = g2.getFontMetrics();
        g2.setColor(new Color(100, 200, 255));
        g2.drawString(wpmText, getWidth() - smFm.stringWidth(wpmText) - 20, 62);
    }

    public void togglePause() {
        GameEngine engine = screenManager.getGameEngine();
        if (paused) {
            resumeGame();
        } else {
            paused = true;
            engine.pause();
            screenManager.getSoundManager().playSFX("99 - Pause (SFX).wav");
            pauseOverlay.refresh();
            pauseOverlay.setVisible(true);
            pauseOverlay.requestFocusInWindow();
            repaint();
        }
    }

    public void resumeGame() {
        paused = false;
        screenManager.getGameEngine().resume();
        pauseOverlay.setVisible(false);
        lastNanoTime = System.nanoTime();
        requestFocusInWindow();
        repaint();
    }

    public void showLevelPassed() {
        paused = true;
        levelPassedShowing = true;
        screenManager.getGameEngine().pause();
        screenManager.getAccountManager().saveAll();
        levelPassedOverlay.setVisible(true);
        levelPassedOverlay.requestFocusInWindow();
        repaint();
    }

    public void resumeFromLevelPassed() {
        levelPassedShowing = false;
        paused = false;
        screenManager.getGameEngine().getSession().reset();
        screenManager.getGameEngine().resume();
        levelPassedOverlay.setVisible(false);
        lastNanoTime = System.nanoTime();
        requestFocusInWindow();
        repaint();
    }

    public void exitToMenu() {
        gameTimer.stop();
        screenManager.getSoundManager().stopMusic();
        screenManager.getGameEngine().endSession();
        screenManager.getAccountManager().saveAll();
        screenManager.showScreen(ScreenManager.PLAYER);
    }

    public ScreenManager getScreenManager() {
        return screenManager;
    }
}

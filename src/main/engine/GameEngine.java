package main.engine;

import main.account.PlayerProfile;
import main.gameplay.TargetManager;
import main.gameplay.Word;
import main.gameplay.WordRepository;
import main.gameplay.WordTarget;
import main.modes.Difficulty;
import main.modes.EndlessMode;
import main.modes.GameMode;
import main.modes.ModeType;
import main.modes.NormalMode;
import main.modes.TimedMode;
import main.modes.WordBatchConfig;
import main.persistence.HighScoreEntry;
import main.persistence.HighScoreTable;
import main.persistence.PersistenceService;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class GameEngine {
    private GameSession session;
    private GameMode mode;
    private TargetManager targetManager;
    private ScoreManager scoreManager;
    private AccuracyTracker accuracyTracker;
    private WordRepository wordRepository;
    private HighScoreTable highScoreTable;
    private PersistenceService persistence;

    public GameEngine(WordRepository wordRepository, PersistenceService persistence, HighScoreTable highScoreTable) {
        this.wordRepository = wordRepository;
        this.persistence = persistence;
        this.highScoreTable = highScoreTable;
        this.scoreManager = new ScoreManager(10, -5, false);
        this.accuracyTracker = new AccuracyTracker();
        this.targetManager = new TargetManager();
    }

    //Starting new session for this object
    public void startNewSession(PlayerProfile player, ModeType modeType, int startingLevel) {
        this.mode = createMode(modeType);
        this.session = new GameSession(player, modeType, startingLevel);
        session.setLives(mode.getInitialLives());
        session.setState(GameState.RUNNING);
        session.setTimeMili(System.currentTimeMillis());
        targetManager.reset();
        accuracyTracker.reset();
        scoreManager.reset();
        generateAndLoadQueue();
    }

    private void generateAndLoadQueue() {
        WordBatchConfig config = mode.getWordBatchConfig(session.getLevel());
        Queue<Word> words = wordRepository.generateWordList(config);
        targetManager.loadQueue(words);
    }

    // Creates the correct GameMode implementation based on ModeType
    private GameMode createMode(ModeType modeType) {
        switch (modeType) {
            case NORMAL:
                return new NormalMode(15, 5);
            case ENDLESS:
                return new EndlessMode();
            case TIMED:
                return new TimedMode(60);
            default:
                return new NormalMode(15, 5);
        }
    }

    public void handleKeystroke(char c) {
        if (session.getState() != GameState.RUNNING) return;

        List<WordTarget> targets = targetManager.getActiveTargets();
        for (WordTarget target : targets) {
            char expected = target.getWord().getText().charAt(target.getProgressIndex());
            if (expected == c) {
                accuracyTracker.recordKeystroke(expected, c);
                target.advanceProgress();
                if (target.isCompleted()) {
                    accuracyTracker.recordWordCorrect();
                    scoreManager.applyCorrectWord(session, target.getWord());
                    scoreManager.recordCorrectWord();
                    int levelBefore = session.getLevel();
                    mode.onWordCorrect(session, target.getWord());
                    if (session.getLevel() != levelBefore) {
                        generateAndLoadQueue();
                    }
                    targetManager.removeTarget(target);
                }
                return;
            }
        }

        // No target matched this keystroke
        accuracyTracker.recordKeystroke('\0', c);
    }

    public void update(double deltaSeconds) {
        if (session.getState() != GameState.RUNNING) return;

        // Update elapsed time in milliseconds
        long elapsed = session.getElapsedTime();
        session.setElapsedTime(elapsed + (long)(deltaSeconds * 1000));

        targetManager.update(deltaSeconds);
        scoreManager.update(deltaSeconds);

        // Check for escaped targets
        List<WordTarget> escaped = new ArrayList<>();
        for (WordTarget target : targetManager.getActiveTargets()) {
            if (target.hasEscaped()) {
                escaped.add(target);
            }
        }
        for (WordTarget target : escaped) {
            scoreManager.applyMistake(session);
            scoreManager.resetStreak();
            mode.onWordIncorrect(session, target.getWord());
            targetManager.removeTarget(target);
        }

        // Refill queue if running low (for endless/timed modes with no level transitions)
        if (targetManager.getQueueSize() <= 5) {
            generateAndLoadQueue();
        }

        // Spawn new target if enough time has passed
        if (targetManager.getTimeSinceLastSpawn() >= mode.getSpawnRate(session.getLevel())) {
            Word word = targetManager.pollNextWord();
            if (word != null) {
                double speed = 1.0;
                double ttl = mode.getTargetTTL(word, session.getLevel());
                targetManager.spawnTarget(new WordTarget(word, speed, ttl));
            }
        }

        // Check if the mode says the session is over
        if (mode.isSessionComplete(session)) {
            session.setState(GameState.GAME_OVER);
            targetManager.clearAll();
        }
    }

    public void pause() {
        if (session != null && session.getState() == GameState.RUNNING) {
            session.setState(GameState.PAUSED);
        }
    }

    public void resume() {
        if (session != null && session.getState() == GameState.PAUSED) {
            session.setState(GameState.RUNNING);
        }
    }

    public RunResult endSession() {
        session.setState(GameState.GAME_OVER);
        targetManager.clearAll();
        double elapsedMinutes = session.getElapsedTime() / 60000.0;
        double wpm = (elapsedMinutes > 0) ? accuracyTracker.getWordsCorrect() / elapsedMinutes : 0;
        RunResult result = session.createRunResult(wpm, accuracyTracker);

        // Update player stats
        PlayerProfile player = session.getPlayer();
        if (player != null) {
            player.getStats().updateStats(
                result.getWpm(),
                result.getAccuracyPercent(),
                accuracyTracker.getWordsCorrect()
            );
        }

        // Record high score
        if (highScoreTable != null && player != null) {
            HighScoreEntry entry = new HighScoreEntry(
                player.getUsername(),
                result.getScore(),
                session.getModeType(),
                System.currentTimeMillis()
            );
            highScoreTable.record(session.getModeType(), entry);
        }

        // Save high scores to disk
        if (persistence != null && highScoreTable != null) {
            persistence.saveHighScores(highScoreTable);
        }

        return result;
    }

    public void saveProgress() {
        if (persistence != null && highScoreTable != null) {
            persistence.saveHighScores(highScoreTable);
        }
    }

    public GameSession getSession() {
        return session;
    }

    public List<WordTarget> getActiveTargets() {
        return targetManager.getActiveTargets();
    }

    public AccuracyTracker getAccuracyTracker() {
        return accuracyTracker;
    }

    public GameMode getMode() {
        return mode;
    }
}

package main.modes;

import main.engine.GameSession;
import main.gameplay.Word;
import java.util.Random;

public class TimedMode implements GameMode {

    private int durationSeconds;

    public TimedMode(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public ModeType getType() {
        return ModeType.TIMED;
    }

    // Lives don't matter in timed mode — player just types until time runs out
    public int getInitialLives() {
        return 100;
    }

    // Consistent spawn rate stays at 2.5 seconds regardless of level
    public double getSpawnRate(int level) {
        return 2.5;
    }

    // 35% EASY, 45% MEDIUM, 20% HARD — fixed distribution
    public Difficulty getDifficultyForLevel(int level) {
        int roll = new Random().nextInt(100);
        if (roll < 35) {
            return Difficulty.EASY;
        } else if (roll < 80) {
            return Difficulty.MEDIUM;
        } else {
            return Difficulty.HARD;
        }
    }

    public void onWordCorrect(GameSession session, Word word) {
        // Nothing — ScoreManager handles points
    }

    public void onWordIncorrect(GameSession session, Word word) {
        // Nothing — no lives to lose in timed mode
        // Everything will be handled by scoring manager
    }

    // Generous TTL since there are no life penalties in timed mode
    public double getTargetTTL(Word word, int level) {
        double baseTTL = word.getText().length() * 0.8 + 2.0;
        return baseTTL * 1.2;
    }

    public boolean isSessionComplete(GameSession session) {
        return session.getElapsedTime() >= durationSeconds * 1000L;
    }

    public WordBatchConfig getWordBatchConfig(int level) {
        return new WordBatchConfig(30, 35, 45, 20);
    }
}

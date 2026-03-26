package main.modes;

import main.engine.GameSession;
import main.gameplay.Word;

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
        return Integer.MAX_VALUE;
    }

    // Consistent spawn rate stays at 2.5 seconds regardless of level
    public double getSpawnRate(int level) {
        return 2.5;
    }

    // Difficulty stays at MEDIUM throughout — timed mode is about speed, not scaling
    public Difficulty getDifficultyForLevel(int level) {
        return Difficulty.MEDIUM;
    }

    // No mode-specific action needed — scoring is handled by ScoreManager in GameEngine
    public void onWordCorrect(GameSession session, Word word) {
        // Nothing — ScoreManager handles points
    }

    public void onWordIncorrect(GameSession session, Word word) {
        // Nothing — no lives to lose in timed mode
        // Everything will be handled by scoring manager
    }

    public boolean isSessionComplete(GameSession session) {
        return session.getElapsedTime() >= durationSeconds * 1000L;
    }
}

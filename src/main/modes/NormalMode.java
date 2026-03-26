package main.modes;

import main.engine.GameSession;
import main.gameplay.Word;

public class NormalMode implements GameMode {

    private int wordsClearedThisLevel;
    private int wordsRequiredPerLevel;

    public NormalMode(int wordsRequiredPerLevel) {
        this.wordsRequiredPerLevel = wordsRequiredPerLevel;
        this.wordsClearedThisLevel = 0;
    }

    public ModeType getType() {
        return ModeType.NORMAL;
    }

    public int getInitialLives() {
        return 3;
    }

    // Returns spawn rate in intervals based of the level, but never goes below 0.8 seconds 
    public double getSpawnRate(int level) {
        double rate = 3.0 - (level - 1) * 0.3;
        return Math.max(rate, 0.8);
    }

    // Levels 1-3: EASY, Levels 4-6: MEDIUM, Levels 7+: HARD.
    public Difficulty getDifficultyForLevel(int level) {
        if (level <= 3) {
            return Difficulty.EASY;
        } else if (level <= 6) {
            return Difficulty.MEDIUM;
        } else {
            return Difficulty.HARD;
        }
    }

    public void onWordCorrect(GameSession session, Word word) {
        wordsClearedThisLevel++;
        if (wordsClearedThisLevel >= wordsRequiredPerLevel) {
            session.advanceLevel();
            wordsClearedThisLevel = 0;
        }
    }

    public void onWordIncorrect(GameSession session, Word word) {
        session.loseLife();
    }

    public boolean isSessionComplete(GameSession session) {
        return session.getLives() <= 0;
    }
}

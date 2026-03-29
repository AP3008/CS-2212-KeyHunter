package main.modes;

import main.engine.GameSession;
import main.gameplay.Word;
import java.util.Random;

public class EndlessMode implements GameMode {

    private int wordsCleared;

    public EndlessMode() {
        this.wordsCleared = 0;
    }

    public ModeType getType() {
        return ModeType.ENDLESS;
    }

    public int getInitialLives() {
        return 3;
    }

    // though the interface takes in a level for endless mode we don't use it. 
    // the spawn rate just progressively harder for each word cleared.
    public double getSpawnRate(int level) {
        double rate = 3.0 - (wordsCleared / 15) * 0.15;
        return Math.max(rate, 0.5);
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
        wordsCleared++;
    }

    public void onWordIncorrect(GameSession session, Word word) {
        session.loseLife();
    }

    // TTL scales with word length, gets tighter as more words are cleared
    public double getTargetTTL(Word word, int level) {
        double baseTTL = word.getText().length() * 0.8 + 2.0;
        double multiplier = Math.max(0.6, 1.3 - (wordsCleared / 30) * 0.1);
        return baseTTL * multiplier;
    }

    public boolean isSessionComplete(GameSession session) {
        return session.getLives() <= 0;
    }

    public WordBatchConfig getWordBatchConfig(int level) {
        return new WordBatchConfig(30, 35, 45, 20);
    }
}

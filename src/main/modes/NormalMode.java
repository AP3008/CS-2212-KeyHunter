package main.modes;

import main.engine.GameSession;
import main.gameplay.Word;
import java.util.Random;

public class NormalMode implements GameMode {

    private int wordsClearedThisLevel;
    private int baseWordsRequired;
    private int wordsIncrementPerLevel;

    private final Random random = new Random();

    public NormalMode(int baseWordsRequired, int wordsIncrementPerLevel) {
        if (baseWordsRequired <= 0 || wordsIncrementPerLevel < 0) {
            throw new IllegalArgumentException("baseWordsRequired must be > 0 and wordsIncrementPerLevel must be >= 0");
        }
        this.baseWordsRequired = baseWordsRequired;
        this.wordsIncrementPerLevel = wordsIncrementPerLevel;
        this.wordsClearedThisLevel = 0;
    }

    private int getWordsRequiredForLevel(int level) {
        return baseWordsRequired + (level - 1) * wordsIncrementPerLevel;
    }

    public ModeType getType() {
        return ModeType.NORMAL;
    }

    public int getInitialLives() {
        return 3;
    }

    // Returns spawn rate in intervals based of the level, but never goes below 1.5 seconds
    public double getSpawnRate(int level) {
        double rate = 3.0 - (level - 1) * 0.15;
        return Math.max(rate, 1.5);
    }

    // Progressive difficulty: starts mostly EASY, by level 10 no EASY words.
    public Difficulty getDifficultyForLevel(int level) {
        int easyChance = Math.max(5, 100 - (level - 1) * 20);
        int hardChance = Math.min(20, Math.max(0, (level - 4) * 10));
        int roll = random.nextInt(100);
        if (roll < easyChance) {
            return Difficulty.EASY;
        } else if (roll < 100 - hardChance) {
            return Difficulty.MEDIUM;
        } else {
            return Difficulty.HARD;
        }
    }

    public void onWordCorrect(GameSession session, Word word) {
        wordsClearedThisLevel++;
        if (wordsClearedThisLevel >= getWordsRequiredForLevel(session.getLevel())) {
            session.advanceLevel();
            if (session.getLevel() <= 10) {
                session.getPlayer().unlockLevel(session.getLevel());
            }
            wordsClearedThisLevel = 0;
        }
    }

    public void onWordIncorrect(GameSession session, Word word) {
        session.loseLife();
    }

    // TTL scales with word length, gets tighter at higher levels
    public double getTargetTTL(Word word, int level) {
        double baseTTL = word.getText().length() * 0.8 + 2.0;
        double multiplier = Math.max(0.7, 1.5 - (level - 1) * 0.09);
        return baseTTL * multiplier;
    }

    public boolean isSessionComplete(GameSession session) {
        return session.getLives() <= 0;
    }

}

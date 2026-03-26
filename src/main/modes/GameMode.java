package main.modes;

import main.engine.GameSession;
import main.gameplay.Word;

public interface GameMode {
    public ModeType getType();
    public int getInitialLives();
    public Difficulty getDifficultyForLevel();
    public void onWordCorrect(GameSession session, Word word);
    public void onWordIncorrect(GameSession session, Word word);
    public boolean isSessionComplete(GameSession session);
    public double getSpawnRate(int level); 
}
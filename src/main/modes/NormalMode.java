package main.modes;

import main.engine.GameSession;
import main.gameplay.Word;

public class NormalMode implements GameMode{

    private int wordsClearedThisLevel;
    private int wordsRequiredPerLevel;

    public NormalMode(int wordsRequiredPerLevel){
        this.wordsClearedThisLevel = wordsRequiredPerLevel;
    }

    @Override
    public ModeType getType() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public int getInitialLives() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Difficulty getDifficultyForLevel() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void onWordCorrect(Object session, Object word) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void onWordIncorrect(Object session, Object word) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public boolean isSessionComplete(Object session) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void onWordCorrect(GameSession session, Word word) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void onWordIncorrect(GameSession session, Word word) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean isSessionComplete(GameSession session) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

}
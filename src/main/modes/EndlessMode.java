package main.modes;

import main.engine.GameSession;
import main.gameplay.Word;
import main.modes.ModeType;

public class EndlessMode implements GameMode{

    public EndlessMode(){
        
    }

    @Override
    public ModeType getType() {
        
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
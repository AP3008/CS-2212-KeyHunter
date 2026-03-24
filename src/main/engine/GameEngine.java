package main.engine;

import main.account.PlayerProfile;
import main.gameplay.TargetManager;
import main.gameplay.WordRepository;
import main.modes.GameMode;
import main.modes.ModeType;
import main.persistence.HighScoreTable;
import main.persistence.PersistenceService;

public class GameEngine {
    GameSession session; 
    GameMode mode; 
    TargetManager targetManager; 
    ScoreManager scoreManager; 
    AccuracyTracker accuracyTracker; 
    WordRepository wordRepository; 
    HighScoreTable highScoreTable; 
    PersistenceService persistence; 

    public GameEngine(WordRepository wordRepository, PersistenceService persistence, HighScoreTable highScoreTable){
        this.wordRepository = wordRepository; 
        this.persistence = persistence;
        this.highScoreTable = highScoreTable; 
    }

    public void startNewSession(PlayerProfile player, ModeType modeType, int startingLevel){
        GameSession gs = new GameSession(player, modeType, startingLevel); 
        this.session = gs; 
    } 

    public void handleKeystroke(char c){
        //TODO: Figure out logic for handling keystrokes 
    }

    public void update(double seconds){
        long elapsedTime = session.getElapsedTime();
        session.setElapsedTime((long)(elapsedTime + seconds));
    }

    public void pause(){
        //What does pause do in this class?
    }

    public void resume(){
        //what does resume do in this class? 
    }

    public RunResult endSession(){
        //Figure out what logic is for ending session
        return new RunResult(null, 0, 0, 0, 0, 0, 0); 
    }

}
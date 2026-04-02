package main.engine; 

import main.account.PlayerProfile;
import main.modes.ModeType;
public class GameSession {

    private PlayerProfile player;
    private ModeType modeType; 
    private int level = 1; 
    private int score = 0; 
    private int lives = 3; 
    private GameState state; 
    private long elapsedTime = 0;

    public GameSession(PlayerProfile player, ModeType modeType, int startingLevel){
        this.player = player; 
        this.modeType = modeType; 
        level = startingLevel; 
        this.state = GameState.RUNNING; 
    }

    public void addScore(int points){
        this.score += points;
        if (this.score < 0) this.score = 0;
    }

    public void loseLife(){
        if (this.lives > 0) this.lives -= 1;
    }

    public void gainLife(){
        this.lives += 1; 
    }

    public void setState(GameState state){
        this.state = state; 
    }

    public GameState getState(){
        return this.state; 
    }

    public void advanceLevel(){
        this.level += 1;
    }

    public void reset(){
        this.score = 0;
        this.lives = 3;
        this.state = GameState.RUNNING;
        this.elapsedTime = 0;
    }

    public PlayerProfile getPlayer(){
        return this.player; 
    }

    public int getScore(){
        return this.score; 
    }

    public void setLives(int lives){
        this.lives = lives;
    }

    public int getLives(){
        return this.lives;
    }

    public int getLevel(){
        return this.level; 
    }

    public long getElapsedTime(){
        return this.elapsedTime; 
    }
    public void setElapsedTime(long newElapsedTime){
        this.elapsedTime = newElapsedTime; 
    }

    public ModeType getModeType(){
        return this.modeType; 
    }

    public RunResult createRunResult(double wpm, AccuracyTracker accuracy){
        int timeSeconds = (int)(elapsedTime / 1000);
        int cappedLevel = Math.min(level, 10);
        RunResult rr = new RunResult(this.modeType, this.score, wpm, accuracy.getAccuracyPercent(), accuracy.getErrorCount(), timeSeconds, cappedLevel);
        return rr;
    }
}



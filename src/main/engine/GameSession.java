package main.engine; 

import main.account.PlayerProfile;
import main.modes.ModeType;
public class GameSession {

    private PlayerProfile player;
    private ModeType modeType; 
    private int level; 
    private int score = 0; 
    private int lives = 3; 
    private GameState state; 
    private long startTimeMillis = 0;
    private long elapsedTime = 0; 

    public GameSession(PlayerProfile player, ModeType modeType, int startingLevel){
        this.player = player; 
        this.modeType = modeType; 
        level = startingLevel; 
    }

    public void addScore(int points){
        this.score += points; 
    }

    public void loseLife(){
        this.lives -= 1; 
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

    public boolean isOver(int threshold){
        if (threshold <= score) return true; 
        return this.lives == 0; 
    }

    public boolean isOver(){
        return this.lives == 0; 
    }

    public void reset(){
        this.score = 0; 
    }

    public PlayerProfile getPlayer(){
        return this.player; 
    }

    public int getScore(){
        return this.score; 
    }

    public int getLives(){
        return this.lives; 
    }

    public int getLevel(){
        return this.level; 
    }

    public long getTimeMili(){
        return this.startTimeMillis; 
    }

    public void setTimeMili(long newTime){
        this.startTimeMillis = newTime; 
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
}



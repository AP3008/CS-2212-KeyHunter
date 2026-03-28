package main.engine;

import main.modes.ModeType;

public class RunResult {

    private ModeType modeType; 
    private int score; 
    private double wpm; 
    private double accuracyPercent; 
    private int errors; 
    private int durationSeconds; 
    private int levelReached; 

    public RunResult(ModeType modeType, int score, double wpm, double accuracyPercent, int errors, int durationSeconds, int levelReached){
        this.modeType = modeType; 
        this.score = score; 
        this.wpm = wpm; 
        this.accuracyPercent = accuracyPercent; 
        this.errors = errors; 
        this.durationSeconds = durationSeconds; 
        this.levelReached = levelReached; 
    }

    public int getScore(){
        return score; 
    }

    public double getWpm(){
        return wpm; 
    }

    public double getAccuracyPercent(){
        return accuracyPercent; 
    }

    public int getErrors(){
        return errors; 
    } 

    public int getDurationInSeconds(){
        return durationSeconds; 
    }

    public int getLevelReached(){
        return levelReached; 
    }

    public ModeType getMode(){
        return modeType; 
    }
}
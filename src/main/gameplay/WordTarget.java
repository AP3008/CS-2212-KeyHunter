package main.gameplay;

public class WordTarget{
    private Word word;
    private int progressIndex;
    private double speed;
    private boolean escaped;
    private double timeAlive;
    private double ttl;
    private boolean hasSlowdownPowerup;
    private boolean hasExtraLifePowerup;

    public WordTarget(Word word, double speed, double ttl) {
        this.word = word;
        this.speed = speed;
        this.ttl = ttl;
        this.progressIndex = 0;
        this.escaped = false;
        this.timeAlive = 0.0;
        this.hasSlowdownPowerup = false;
        this.hasExtraLifePowerup = false;
    }

    public Word getWord() {
        return word;
    }

    public int getProgressIndex() {
        return progressIndex;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean hasEscaped() {
        return escaped;
    }

    public void markEscaped() {
        escaped = true;
    }

    public void advanceProgress() {
        if (progressIndex < word.getText().length()){
            progressIndex++;
        }
    }

    public boolean isCompleted(){
        return progressIndex >= word.getText().length();
    }

    public void update(double deltaSeconds) {
        timeAlive += deltaSeconds;
        if (timeAlive >= ttl && !escaped) {
            markEscaped();
        }
    }

    public double getTimeAlive() {
        return timeAlive;
    }

    public double getTtl() {
        return ttl;
    }

    public boolean hasSlowdownPowerup() {
        return hasSlowdownPowerup;
    }

    public void setSlowdownPowerup(boolean hasSlowdownPowerup) {
        this.hasSlowdownPowerup = hasSlowdownPowerup;
    }

    public boolean hasExtraLifePowerup() {
        return hasExtraLifePowerup;
    }

    public void setExtraLifePowerup(boolean hasExtraLifePowerup) {
        this.hasExtraLifePowerup = hasExtraLifePowerup;
    }
}
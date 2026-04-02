package main.engine;

import main.gameplay.Word;
public class ScoreManager {
    private int pointsPerChar;
    private int mistakePenalty;
    private boolean doublePointsActive;
    private double doublePointsRemaining;
    private boolean slowdownActive;
    private double slowdownRemaining;
    private int currentStreak;

    private static final int STREAK_THRESHOLD = 10;
    private static final double POWER_UP_DURATION = 10.0;
    private static final double SLOWDOWN_DURATION = 5.0;

    public ScoreManager(int pointsPerChar, int mistakePenalty, boolean doublePointsActive){
        this.pointsPerChar = pointsPerChar;
        this.mistakePenalty = mistakePenalty;
        this.doublePointsActive = doublePointsActive;
        this.doublePointsRemaining = 0.0;
        this.slowdownActive = false;
        this.slowdownRemaining = 0.0;
        this.currentStreak = 0;
    }

    public void applyCorrectWord(GameSession session, Word word){
        int points = this.pointsPerChar * word.getText().length();
        if (doublePointsActive) points *= 2;
        session.addScore(points);
    }

    public void applyMistake(GameSession session){
        session.addScore(mistakePenalty);
    }

    // Called when a word is completed correctly — tracks streak and triggers power-up
    public void recordCorrectWord() {
        currentStreak++;
        if (currentStreak >= STREAK_THRESHOLD && !doublePointsActive) {
            activateDoublePoints(POWER_UP_DURATION);
            currentStreak = 0;
        }
    }

    // Called when a word is missed/escaped — resets the streak
    public void resetStreak() {
        currentStreak = 0;
    }

    private void activateDoublePoints(double durationSeconds) {
        doublePointsActive = true;
        doublePointsRemaining = durationSeconds;
    }

    public void activateSlowdown() {
        slowdownActive = true;
        slowdownRemaining = SLOWDOWN_DURATION;
    }

    // Tick the power-up timers each frame
    public void update(double deltaSeconds) {
        if (doublePointsActive) {
            doublePointsRemaining -= deltaSeconds;
            if (doublePointsRemaining <= 0) {
                doublePointsActive = false;
                doublePointsRemaining = 0.0;
            }
        }
        if (slowdownActive) {
            slowdownRemaining -= deltaSeconds;
            if (slowdownRemaining <= 0) {
                slowdownActive = false;
                slowdownRemaining = 0.0;
            }
        }
    }

    public void reset() {
        doublePointsActive = false;
        doublePointsRemaining = 0.0;
        slowdownActive = false;
        slowdownRemaining = 0.0;
        currentStreak = 0;
    }

    public boolean isDoublePointsActive() {
        return doublePointsActive;
    }

    public boolean isSlowdownActive() {
        return slowdownActive;
    }

    public int getStreak() {
        return currentStreak;
    }
}

package main.account;

import main.modes.ModeType;

/**
 * Tracks long-term player statistics across all sessions.
 * Each PlayerProfile owns exactly one PlayerStats instance.
 * @author Jaideep Singh
 * @see PlayerProfile
 */
public class PlayerStats {
    private double averageWPM;
    private double peakWPM;
    private double overallAccuracy;
    private int totalWordsCorrect;
    private int totalSessions;
    private int totalErrors;
    private long totalTimePlayed;
    private int highScore;
    private int highScoreNormal;
    private int highScoreTimed;
    private int highScoreEndless;
    private int highestLevel;

    public PlayerStats() {
        averageWPM = 0.0; peakWPM = 0.0;
        overallAccuracy = 0.0; totalWordsCorrect = 0; totalSessions = 0;
        totalErrors = 0; totalTimePlayed = 0; highScore = 0;
        highScoreNormal = 0; highScoreTimed = 0; highScoreEndless = 0;
        highestLevel = 1;
    }

    /** @param newWPM wpm this session @param accuracy accuracy this session @param wordsCorrect words typed correctly */
    public void updateStats(double newWPM, double accuracy, int wordsCorrect) {
        if (newWPM > peakWPM) peakWPM = newWPM;
        averageWPM = ((averageWPM * totalSessions) + newWPM) / (totalSessions + 1);
        overallAccuracy = ((overallAccuracy * totalSessions) + accuracy) / (totalSessions + 1);
        totalWordsCorrect += wordsCorrect;
        totalSessions++;
    }

    private void updateExtendedStats(int errors, long timePlayedMillis, int score, int levelReached) {
        totalErrors += errors;
        totalTimePlayed += timePlayedMillis;
        if (score > highScore) highScore = score;
        if (levelReached > highestLevel) highestLevel = Math.min(levelReached, 10);
    }

    public void updateExtendedStats(int errors, long timePlayedMillis, int score, int levelReached, ModeType modeType) {
        updateExtendedStats(errors, timePlayedMillis, score, levelReached);
        if (modeType == ModeType.NORMAL && score > highScoreNormal) highScoreNormal = score;
        else if (modeType == ModeType.TIMED && score > highScoreTimed) highScoreTimed = score;
        else if (modeType == ModeType.ENDLESS && score > highScoreEndless) highScoreEndless = score;
    }

    /** Resets everything to zero. Called by ParentalControlService. */
    public void resetStats() {
        averageWPM = 0.0; peakWPM = 0.0;
        overallAccuracy = 0.0; totalWordsCorrect = 0; totalSessions = 0;
        totalErrors = 0; totalTimePlayed = 0; highScore = 0;
        highScoreNormal = 0; highScoreTimed = 0; highScoreEndless = 0;
        highestLevel = 1;
    }

    /** @return average WPM */ public double getAverageWPM() { return averageWPM; }
    /** @return peak WPM */ public double getPeakWPM() { return peakWPM; }
    /** @return overall accuracy */ public double getOverallAccuracy() { return overallAccuracy; }
    /** @return total correct words */ public int getTotalWordsCorrect() { return totalWordsCorrect; }
    /** @param v average WPM */ public void setAverageWPM(double v) { averageWPM = v; }
    /** @param v peak WPM */ public void setPeakWPM(double v) { peakWPM = v; }
    /** @param v accuracy */ public void setOverallAccuracy(double v) { overallAccuracy = v; }
    /** @param v total words correct */ public void setTotalWordsCorrect(int v) { totalWordsCorrect = v; }
    /** @return total sessions */ public int getTotalSessions() { return totalSessions; }
    /** @param v total sessions */ public void setTotalSessions(int v) { totalSessions = v; }
    /** @return total errors */ public int getTotalErrors() { return totalErrors; }
    /** @param v total errors */ public void setTotalErrors(int v) { totalErrors = v; }
    /** @return total time played in ms */ public long getTotalTimePlayed() { return totalTimePlayed; }
    /** @param v total time played in ms */ public void setTotalTimePlayed(long v) { totalTimePlayed = v; }
    /** @return high score */ public int getHighScore() { return highScore; }
    /** @param v high score */ public void setHighScore(int v) { highScore = v; }
    /** @return normal mode high score */ public int getHighScoreNormal() { return highScoreNormal; }
    /** @param v normal mode high score */ public void setHighScoreNormal(int v) { highScoreNormal = v; }
    /** @return timed mode high score */ public int getHighScoreTimed() { return highScoreTimed; }
    /** @param v timed mode high score */ public void setHighScoreTimed(int v) { highScoreTimed = v; }
    /** @return endless mode high score */ public int getHighScoreEndless() { return highScoreEndless; }
    /** @param v endless mode high score */ public void setHighScoreEndless(int v) { highScoreEndless = v; }
    public int getHighScoreForMode(ModeType modeType) {
        switch (modeType) {
            case NORMAL: return highScoreNormal;
            case TIMED: return highScoreTimed;
            case ENDLESS: return highScoreEndless;
            default: return highScore;
        }
    }
    /** @return highest level reached */ public int getHighestLevel() { return highestLevel; }
    /** @param v highest level */ public void setHighestLevel(int v) { highestLevel = Math.min(v, 10); }
}

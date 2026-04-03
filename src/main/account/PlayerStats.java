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

    /**
     * Constructs a new {@code PlayerStats} instance with all counters and
     * averages set to zero (or {@code 1} for {@code highestLevel}, reflecting
     * the minimum accessible level). Called automatically by
     * {@link PlayerProfile#PlayerProfile(String, String)} and during
     * {@link #resetStats()}.
     */
    public PlayerStats() {
        averageWPM = 0.0; peakWPM = 0.0;
        overallAccuracy = 0.0; totalWordsCorrect = 0; totalSessions = 0;
        totalErrors = 0; totalTimePlayed = 0; highScore = 0;
        highScoreNormal = 0; highScoreTimed = 0; highScoreEndless = 0;
        highestLevel = 1;
    }

    /**
     * Updates the core rolling statistics after a game session completes.
     * <p>
     * Recalculates {@code averageWPM} and {@code overallAccuracy} as running
     * averages weighted by {@code totalSessions}, updates {@code peakWPM} if
     * the session WPM is a new personal best, and accumulates
     * {@code totalWordsCorrect}. Increments {@code totalSessions} by one.
     * Called by {@code ScreenManager.showGameOver()} after every session,
     * alongside {@link #updateExtendedStats(int, long, int, int, ModeType)}.
     * </p>
     *
     * @param newWPM       the words-per-minute rate achieved in the session
     * @param accuracy     the typing accuracy (0.0–100.0) for the session
     * @param wordsCorrect the number of words typed correctly in the session
     */
    public void updateStats(double newWPM, double accuracy, int wordsCorrect) {
        if (newWPM > peakWPM) peakWPM = newWPM;
        averageWPM = ((averageWPM * totalSessions) + newWPM) / (totalSessions + 1);
        overallAccuracy = ((overallAccuracy * totalSessions) + accuracy) / (totalSessions + 1);
        totalWordsCorrect += wordsCorrect;
        totalSessions++;
    }

    /**
     * Internal helper that updates error totals, cumulative play time, overall
     * high score, and highest level reached without regard to game mode.
     * Delegated to by
     * {@link #updateExtendedStats(int, long, int, int, ModeType)}.
     *
     * @param errors          number of typing errors made during the session
     * @param timePlayedMillis duration of the session in milliseconds
     * @param score           final score earned during the session
     * @param levelReached    the highest level number reached; capped at 10
     */
    private void updateExtendedStats(int errors, long timePlayedMillis, int score, int levelReached) {
        totalErrors += errors;
        totalTimePlayed += timePlayedMillis;
        if (score > highScore) highScore = score;
        if (levelReached > highestLevel) highestLevel = Math.min(levelReached, 10);
    }

    /**
     * Updates extended statistics after a session, routing the score to the
     * correct per-mode high-score field based on {@code modeType}.
     * <p>
     * Delegates core accumulation to the private overload, then conditionally
     * updates {@code highScoreNormal}, {@code highScoreTimed}, or
     * {@code highScoreEndless}. Called by {@code ScreenManager.showGameOver()}
     * alongside {@link #updateStats(double, double, int)}.
     * </p>
     *
     * @param errors           number of typing errors made during the session
     * @param timePlayedMillis duration of the session in milliseconds
     * @param score            final score earned during the session
     * @param levelReached     the highest level number reached; capped at 10
     * @param modeType         the game mode ({@code NORMAL}, {@code TIMED}, or
     *                         {@code ENDLESS}) used to select the per-mode field
     */
    public void updateExtendedStats(int errors, long timePlayedMillis, int score, int levelReached, ModeType modeType) {
        updateExtendedStats(errors, timePlayedMillis, score, levelReached);
        if (modeType == ModeType.NORMAL && score > highScoreNormal) highScoreNormal = score;
        else if (modeType == ModeType.TIMED && score > highScoreTimed) highScoreTimed = score;
        else if (modeType == ModeType.ENDLESS && score > highScoreEndless) highScoreEndless = score;
    }

    /**
     * Resets all statistics to their initial values, identical to a newly
     * created account.
     * <p>
     * Sets all numeric counters and averages to {@code 0} (or {@code 1} for
     * {@code highestLevel}). Called by
     * {@code ParentalControlService#resetPlayerStats(String)} after PIN
     * verification via {@code ResetStatsScreen}, and also consumed by
     * {@code ResetStatsScreen} directly through the profile's stats reference.
     * </p>
     */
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
    /**
     * Returns the high score recorded for the specified game mode.
     * <p>
     * Falls back to the overall {@code highScore} for any unrecognised
     * {@code ModeType}. Used by high-score display screens and
     * {@code ParentalControlService} when presenting per-mode records.
     * </p>
     *
     * @param modeType the game mode whose high score is requested
     * @return the best score ever recorded for that mode, or the overall
     *         high score if the mode is unrecognised
     */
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

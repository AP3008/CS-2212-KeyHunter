package main.account;

/**
 * Keeps track of everything a player has accomplished across all their sessions.
 *
 * <p>Every {@link PlayerProfile} owns exactly one {@code PlayerStats} instance.
 * It stores running averages like WPM and accuracy, plus totals for words
 * typed correctly and sessions completed.</p>
 *
 * @author Jaideep Singh
 * @see PlayerProfile
 */
public class PlayerStats {
    private double averageWPM;
    private double peakWPM;
    private double overallAccuracy;
    private int totalWordsCorrect;
    private int totalSessions;

    /**
     * Creates a fresh {@code PlayerStats} with everything zeroed out.
     *
     * <p>Called automatically when a new {@link PlayerProfile} is created,
     * and again whenever {@link #resetStats()} wipes the slate clean.</p>
     */
    public PlayerStats() {
        averageWPM = 0.0; peakWPM = 0.0;
        overallAccuracy = 0.0; totalWordsCorrect = 0; totalSessions = 0;
    }

    /**
     * Updates the rolling stats after a game session finishes.
     *
     * <p>Recalculates {@code averageWPM} and {@code overallAccuracy} as running
     * averages weighted by the number of sessions played so far. If the session
     * WPM beats the current personal best, {@code peakWPM} is updated too.</p>
     *
     * @param newWPM       the words-per-minute rate the player hit this session
     * @param accuracy     the typing accuracy (0.0-100.0) for this session
     * @param wordsCorrect the number of words typed correctly this session
     */
    public void updateStats(double newWPM, double accuracy, int wordsCorrect) {
        if (newWPM > peakWPM) peakWPM = newWPM;
        averageWPM = ((averageWPM * totalSessions) + newWPM) / (totalSessions + 1);
        overallAccuracy = ((overallAccuracy * totalSessions) + accuracy) / (totalSessions + 1);
        totalWordsCorrect += wordsCorrect;
        totalSessions++;
    }

    /**
     * Wipes all stats back to zero, as if the account were brand new.
     *
     * <p>Called by {@code ParentalControlService} after the parent enters
     * their PIN on the reset stats screen.</p>
     */
    public void resetStats() {
        averageWPM = 0.0; peakWPM = 0.0;
        overallAccuracy = 0.0; totalWordsCorrect = 0; totalSessions = 0;
    }

    /** @return the player's average WPM across all sessions */
    public double getAverageWPM() { return averageWPM; }

    /** @return the highest WPM the player has ever hit in a single session */
    public double getPeakWPM() { return peakWPM; }

    /** @return the player's overall typing accuracy across all sessions */
    public double getOverallAccuracy() { return overallAccuracy; }

    /** @return the total number of words typed correctly across all sessions */
    public int getTotalWordsCorrect() { return totalWordsCorrect; }

    /** @param v the average WPM to set (used when loading from saved data) */
    public void setAverageWPM(double v) { averageWPM = v; }

    /** @param v the peak WPM to set (used when loading from saved data) */
    public void setPeakWPM(double v) { peakWPM = v; }

    /** @param v the overall accuracy to set (used when loading from saved data) */
    public void setOverallAccuracy(double v) { overallAccuracy = v; }

    /** @param v the total words correct to set (used when loading from saved data) */
    public void setTotalWordsCorrect(int v) { totalWordsCorrect = v; }

    /** @return how many game sessions the player has completed */
    public int getTotalSessions() { return totalSessions; }

    /** @param v the session count to set (used when loading from saved data) */
    public void setTotalSessions(int v) { totalSessions = v; }
}

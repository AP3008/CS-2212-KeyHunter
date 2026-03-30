package main.account;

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

    public PlayerStats() {
        averageWPM = 0.0; peakWPM = 0.0;
        overallAccuracy = 0.0; totalWordsCorrect = 0; totalSessions = 0;
    }

    /** @param newWPM wpm this session @param accuracy accuracy this session @param wordsCorrect words typed correctly */
    public void updateStats(double newWPM, double accuracy, int wordsCorrect) {
        if (newWPM > peakWPM) peakWPM = newWPM;
        averageWPM = ((averageWPM * totalSessions) + newWPM) / (totalSessions + 1);
        overallAccuracy = ((overallAccuracy * totalSessions) + accuracy) / (totalSessions + 1);
        totalWordsCorrect += wordsCorrect;
        totalSessions++;
    }

    /** Resets everything to zero. Called by ParentalControlService. */
    public void resetStats() {
        averageWPM = 0.0; peakWPM = 0.0;
        overallAccuracy = 0.0; totalWordsCorrect = 0; totalSessions = 0;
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
}

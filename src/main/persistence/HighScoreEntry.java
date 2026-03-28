package main.persistence;
import main.modes.ModeType;

public class HighScoreEntry {
    private String username;
    private int score;
    private ModeType modeType;
    private long timestampMillis;

    public HighScoreEntry(String username, int score, ModeType modeType, long timestampMillis) {
        this.username = username;
        this.score = score;
        this.modeType = modeType;
        this.timestampMillis = timestampMillis;
    }

    public String getUsername() {
        return username;
    }

    public int getScore() {
        return score;
    }
    
    public ModeType getModeType() {
        return modeType;
    }
    
    public long getTimestampMillis() {
        return timestampMillis;
    }
}
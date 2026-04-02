package main.persistence;
import java.util.ArrayList;
import java.util.List;

import main.modes.ModeType;

public class HighScoreTable {
    private List<HighScoreEntry> entries;

    public HighScoreTable() {
        this.entries = new ArrayList<>();
    }

    public void record(ModeType mode, HighScoreEntry entry) {
        // Only keep one entry per player per mode — replace if new score is higher
        for (int i = 0; i < entries.size(); i++) {
            HighScoreEntry existing = entries.get(i);
            if (existing.getModeType() == mode
                    && existing.getUsername().equals(entry.getUsername())) {
                if (entry.getScore() > existing.getScore()) {
                    entries.set(i, entry);
                }
                return;
            }
        }
        this.entries.add(entry);
    }

    public HighScoreEntry[] getTop(ModeType mode, int limit) {
        // Step 1: Create a temporary list and add only the scores for the requested mode
        ArrayList<HighScoreEntry> matchingScores = new ArrayList<>();
        
        for (HighScoreEntry entry : this.entries) {
            if (entry.getModeType() == mode) {
                matchingScores.add(entry);
            }
        }

        // Step 2: Sort those matching scores from highest to lowest
        for (int i = 0; i < matchingScores.size(); i++) {
            for (int j = i + 1; j < matchingScores.size(); j++) {
                
                // Grab the two scores we are comparing
                int leftScore = matchingScores.get(i).getScore();
                int rightScore = matchingScores.get(j).getScore();
                
                // If the score on the right is BIGGER than the score on the left...
                if (rightScore > leftScore) {
                    
                    // ... swap their positions in the list!
                    HighScoreEntry temp = matchingScores.get(i);
                    matchingScores.set(i, matchingScores.get(j));
                    matchingScores.set(j, temp);
                }
            }
        }

        // Step 3: Figure out how many scores to actually return
        int actualSize = Math.min(limit, matchingScores.size());

        // Step 4: Create the final Array and copy the top scores into it
        HighScoreEntry[] topScores = new HighScoreEntry[actualSize];
        
        for (int i = 0; i < actualSize; i++) {
            topScores[i] = matchingScores.get(i);
        }

        return topScores;
    }

    public List<HighScoreEntry> getAllEntries() {
        return new ArrayList<>(entries);
    }

    public void reset() {
        this.entries.clear();
    }

    public void resetForPlayer(String username) {
        entries.removeIf(e -> e.getUsername().equals(username));
    }
}

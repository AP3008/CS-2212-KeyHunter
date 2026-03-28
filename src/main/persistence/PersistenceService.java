package main.persistence;
import main.account.PlayerProfile;

public class PersistenceService {
    private String playersFilePath;
    private String highScoresFilePath;

    public PersistenceService(String playersFilePath, String highScoresFilePath) {
        this.playersFilePath = playersFilePath;
        this.highScoresFilePath = highScoresFilePath;
    }

    public PlayerProfile[] loadPlayers() {
        // TODO: Read JSON from playersFilePath and translate into PlayerProfile array
        return new PlayerProfile[0]; 
    }

    public void savePlayers(PlayerProfile[] players) {
        // TODO: Translate players array to JSON and save to playersFilePath
    }

    public HighScoreTable loadHighScores() {
        // TODO: Read JSON from highScoresFilePath and translate into HighScoreTable
        return new HighScoreTable(); 
    }

    public void saveHighScores(HighScoreTable table) {
        // TODO: Translate table to JSON and save to highScoresFilePath
    }
}
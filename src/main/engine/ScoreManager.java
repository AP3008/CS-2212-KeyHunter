package main.engine; 

import main.gameplay.Word;
public class ScoreManager {
    private int pointsPerChar; 
    private int mistakePenalty; 
    private boolean doublePointsActive; 
    
    public ScoreManager(int pointsPerChar, int mistakePenaly, boolean doublePointsActive){
        this.pointsPerChar = pointsPerChar; 
        this.mistakePenalty = mistakePenaly; 
        this.doublePointsActive = doublePointsActive; 
    }
    
    public void applyCorrectWord(GameSession session, Word word){
        int points = this.pointsPerChar * word.getText().length();
        if (doublePointsActive) points *= 2;
        session.addScore(points);
    }

    public void applyMistake(GameSession session){
        // Because mistake should be a negative num, we can just add a negative num
        session.addScore(mistakePenalty);
    }

    public void toggleDoublePoints(){
        this.doublePointsActive = !doublePointsActive; 
    }
}
package main.gameplay;

public class WordTarget{
    private Word word;
    private int progressIndex;
    private double speed;
    private boolean escaped;
    
    public WordTarget(Word word, double speed) {
        this.word = word;
        this.speed = speed;
        this.progressIndex = 0;
        this.escaped = false;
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
}
package main.gameplay;
import main.modes.Difficulty;
public class Word{

    private String text;
    private Difficulty difficulty;

    public Word(String text, Difficulty difficulty) {
        this.text = text;
        this.difficulty = difficulty;
    }

    public String getText() {
        return text;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }
}
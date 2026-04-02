package main.gameplay;
import main.modes.Difficulty;
public class Word{

    private String text;

    public Word(String text, Difficulty difficulty) {
        this.text = text;
    }

    public String getText() {
        return text;
    }
}
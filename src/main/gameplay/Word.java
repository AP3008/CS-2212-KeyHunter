package main.gameplay;
import main.modes.Difficulty;

/**
 * Represents a single word in the KeyHunter typing game.
 *
 * <p>A {@code Word} is a simple data object that pairs a text string with a
 * {@link main.modes.Difficulty} level. Words are created by
 * {@link WordRepository#getRandomWord(Difficulty)} and are subsequently wrapped
 * in a {@link WordTarget} when they are spawned on screen by
 * {@code TargetManager.spawnTarget()}.
 *
 * @author
 */
public class Word{

    /** The text that the player must type to complete this word. */
    private String text;

    /**
     * Constructs a new {@code Word} with the given text and difficulty.
     *
     * <p>Instances are created by {@link WordRepository} when loading words from
     * CSV resource files (easy.csv, medium.csv, hard.csv).
     *
     * @param text       the string the player must type; must not be {@code null}
     * @param difficulty the difficulty level associated with this word (used by
     *                   {@link WordRepository} to place the word in the correct list)
     */
    public Word(String text, Difficulty difficulty) {
        this.text = text;
    }

    /**
     * Returns the text of this word.
     *
     * <p>Called by {@link WordTarget#advanceProgress()} and
     * {@link WordTarget#isCompleted()} to determine typing progress, and by
     * {@code GameScreen} / {@code BirdSprite} when rendering the word on screen.
     *
     * @return the non-null text string the player must type
     */
    public String getText() {
        return text;
    }
}
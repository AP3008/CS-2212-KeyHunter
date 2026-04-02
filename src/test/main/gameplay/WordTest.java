package main.gameplay;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import main.modes.Difficulty;

class WordTest {

    @Test
    void constructor_storesTextAndDifficulty() {
        Word word = new Word("hello", Difficulty.EASY);

        assertEquals("hello", word.getText());
        assertEquals(Difficulty.EASY, word.getDifficulty());
    }

    @Test
    void getText_returnsCorrectText() {
        Word word = new Word("keyboard", Difficulty.MEDIUM);

        assertEquals("keyboard", word.getText());
    }

    @Test
    void getDifficulty_returnsCorrectDifficulty() {
        Word easy = new Word("cat", Difficulty.EASY);
        Word medium = new Word("table", Difficulty.MEDIUM);
        Word hard = new Word("ambiguous", Difficulty.HARD);

        assertEquals(Difficulty.EASY, easy.getDifficulty());
        assertEquals(Difficulty.MEDIUM, medium.getDifficulty());
        assertEquals(Difficulty.HARD, hard.getDifficulty());
    }
}

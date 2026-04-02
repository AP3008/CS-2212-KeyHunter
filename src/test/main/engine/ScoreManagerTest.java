package main.engine;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import main.gameplay.Word;
import main.modes.Difficulty;
import main.modes.ModeType;

class ScoreManagerTest {

    @Test
    void applyCorrectWord_addsNormalScore() {
        ScoreManager manager = new ScoreManager(10, -1, false);
        GameSession session = new GameSession(null, ModeType.NORMAL, 1);
        Word word = new Word("hat", Difficulty.EASY);

        manager.applyCorrectWord(session, word);

        assertEquals(30, session.getScore());
    }

    @Test
    void applyCorrectWord_addsDoubleScore() {
        ScoreManager manager = new ScoreManager(10, -1, false);
        GameSession session = new GameSession(null, ModeType.NORMAL, 1);
        Word word = new Word("hat", Difficulty.EASY);

        manager.activateDoublePoints(1000.0);
        manager.applyCorrectWord(session, word);

        assertEquals(60, session.getScore());
    }

    @Test
    void applyMistake_addsPenaltyToScore() {
        ScoreManager manager = new ScoreManager(10, -1, false);
        GameSession session = new GameSession(null, ModeType.NORMAL, 1);

        session.addScore(20);
        manager.applyMistake(session);

        assertEquals(19, session.getScore());
    }

    @Test
    void recordCorrectWord_increasesStreak() {
        ScoreManager manager = new ScoreManager(10, -1, false);

        manager.recordCorrectWord();
        manager.recordCorrectWord();

        assertEquals(2, manager.getStreak());
    }

    @Test
    void recordCorrectWord_atThreshold_activatesDoublePointsAndResetsStreak() {
        ScoreManager manager = new ScoreManager(10, -5, false);

        for (int i = 0; i < 10; i++) {
            manager.recordCorrectWord();
        }

        assertTrue(manager.isDoublePointsActive());
        assertEquals(0, manager.getStreak());
    }

    @Test
    void resetStreak_setsStreakToZero() {
        ScoreManager manager = new ScoreManager(10, -5, false);

        manager.recordCorrectWord();
        manager.recordCorrectWord();
        manager.resetStreak();

        assertEquals(0, manager.getStreak());
    }

    @Test
    void update_whenDoublePointsExpires_turnsItOff() {
        ScoreManager manager = new ScoreManager(10, -5, false);

        manager.activateDoublePoints(1.0);
        manager.update(1.5);

        assertFalse(manager.isDoublePointsActive());
    }

    @Test
    void update_whenDoublePointsStillHasTime_keepsItActive() {
        ScoreManager manager = new ScoreManager(10, -5, false);

        manager.activateDoublePoints(5.0);
        manager.update(1.0);

        assertTrue(manager.isDoublePointsActive());
    }

    @Test
    void activateSlowdown_setsSlowdownActive() {
        ScoreManager manager = new ScoreManager(10, -5, false);

        manager.activateSlowdown();

        assertTrue(manager.isSlowdownActive());
    }

    @Test
    void update_whenSlowdownExpires_turnsItOff() {
        ScoreManager manager = new ScoreManager(10, -5, false);

        manager.activateSlowdown();
        manager.update(6.0); // slowdown lasts 5s

        assertFalse(manager.isSlowdownActive());
    }

    @Test
    void reset_clearsDoublePointsAndStreak() {
        ScoreManager manager = new ScoreManager(10, -5, false);

        manager.activateDoublePoints(5.0);
        manager.activateSlowdown();
        manager.recordCorrectWord();
        manager.reset();

        assertFalse(manager.isDoublePointsActive());
        assertFalse(manager.isSlowdownActive());
        assertEquals(0, manager.getStreak());
    }
}

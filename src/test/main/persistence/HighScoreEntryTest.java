package main.persistence;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import main.modes.ModeType;

class HighScoreEntryTest {

    @Test
    void constructor_storesAllFields() {
        HighScoreEntry entry = new HighScoreEntry("alice", 500, ModeType.NORMAL, 1234567890L);

        assertEquals("alice", entry.getUsername());
        assertEquals(500, entry.getScore());
        assertEquals(ModeType.NORMAL, entry.getModeType());
        assertEquals(1234567890L, entry.getTimestampMillis());
    }

    @Test
    void getUsername_returnsCorrectUsername() {
        HighScoreEntry entry = new HighScoreEntry("bob", 100, ModeType.TIMED, 0L);

        assertEquals("bob", entry.getUsername());
    }

    @Test
    void getScore_returnsCorrectScore() {
        HighScoreEntry entry = new HighScoreEntry("alice", 999, ModeType.ENDLESS, 0L);

        assertEquals(999, entry.getScore());
    }

    @Test
    void getModeType_returnsCorrectMode() {
        HighScoreEntry normal = new HighScoreEntry("a", 0, ModeType.NORMAL, 0L);
        HighScoreEntry timed = new HighScoreEntry("a", 0, ModeType.TIMED, 0L);
        HighScoreEntry endless = new HighScoreEntry("a", 0, ModeType.ENDLESS, 0L);

        assertEquals(ModeType.NORMAL, normal.getModeType());
        assertEquals(ModeType.TIMED, timed.getModeType());
        assertEquals(ModeType.ENDLESS, endless.getModeType());
    }
}

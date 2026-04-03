package main.modes;

/**
 * Classifies the difficulty of a word target in KeyHunter.
 *
 * <p>Difficulty values are produced by {@link GameMode#getDifficultyForLevel(int)} in each mode
 * implementation and consumed by {@code WordRepository.getRandomWord()} to select a word of the
 * appropriate complexity.  The selected {@link main.gameplay.Word} and its associated
 * {@code WordTarget} carry this value throughout the game loop managed by {@code GameEngine}.
 * Higher difficulty levels correspond to longer or less common words.</p>
 *
 * @author
 */
public enum Difficulty {

    /**
     * Short, common words suitable for the early stages of a session.
     * Selected by {@code WordRepository} when an easy word is requested.
     */
    EASY,

    /**
     * Words of moderate length and frequency.  The predominant difficulty tier in
     * {@link EndlessMode} and {@link TimedMode} (45 % probability) and the primary tier in
     * mid-range {@link NormalMode} levels (4–7).
     */
    MEDIUM,

    /**
     * Long or uncommon words that challenge experienced players.  In {@link NormalMode} this
     * tier is introduced from level 4 onward and becomes dominant at level 10.  In
     * {@link EndlessMode} and {@link TimedMode} it has a fixed 20 % probability.
     */
    HARD
}
package main.modes;

import main.engine.GameSession;
import main.gameplay.Word;
import java.util.Random;

/**
 * Implements the ten-level progression game mode for KeyHunter.
 *
 * <p>In Normal mode the player advances through ten discrete levels.  Each level requires a
 * configurable number of words to be typed correctly before the session advances; that threshold
 * grows by a fixed increment per level.  Word difficulty starts heavy on {@link Difficulty#EASY}
 * and progressively shifts toward {@link Difficulty#HARD} by level 10.  Spawn rate tightens with
 * each level (down to a minimum of 1.5 s), and target TTL shrinks as levels increase.</p>
 *
 * <p>The session ends when the player loses all three lives (a life is lost for every missed
 * word).  Level advancement also unlocks the next level via
 * {@code GameSession.getPlayer().unlockLevel()}.</p>
 *
 * <p>This class is instantiated by {@code GameEngine.createMode()} when the session's
 * {@link ModeType} is {@link ModeType#NORMAL}.</p>
 *
 * @author
 * @see GameMode
 * @see EndlessMode
 * @see TimedMode
 */
public class NormalMode implements GameMode {

    /**
     * Tracks how many words have been typed correctly in the current level.
     * Reset to zero whenever {@link #onWordCorrect(GameSession, Word)} triggers a level
     * advance.
     */
    private int wordsClearedThisLevel;

    /**
     * The minimum number of words that must be cleared to complete level 1.
     * Each subsequent level adds {@link #wordsIncrementPerLevel} to this baseline.
     * Must be greater than zero; enforced by the constructor.
     */
    private int baseWordsRequired;

    /**
     * The number of additional words required per level beyond {@link #baseWordsRequired}.
     * A value of zero means every level requires the same number of words.
     * Must be non-negative; enforced by the constructor.
     */
    private int wordsIncrementPerLevel;

    /** Shared {@link Random} instance used for probabilistic difficulty selection. */
    private final Random random = new Random();

    /**
     * Constructs a new {@code NormalMode} with the specified word-count parameters.
     *
     * @param baseWordsRequired      the number of words required to complete level 1;
     *                               must be greater than zero
     * @param wordsIncrementPerLevel additional words required for each level beyond level 1;
     *                               must be zero or greater
     * @throws IllegalArgumentException if {@code baseWordsRequired <= 0} or
     *                                  {@code wordsIncrementPerLevel < 0}
     */
    public NormalMode(int baseWordsRequired, int wordsIncrementPerLevel) {
        if (baseWordsRequired <= 0 || wordsIncrementPerLevel < 0) {
            throw new IllegalArgumentException("baseWordsRequired must be > 0 and wordsIncrementPerLevel must be >= 0");
        }
        this.baseWordsRequired = baseWordsRequired;
        this.wordsIncrementPerLevel = wordsIncrementPerLevel;
        this.wordsClearedThisLevel = 0;
    }

    /**
     * Calculates the total number of words that must be cleared to complete the given level.
     *
     * <p>The formula is {@code baseWordsRequired + (level - 1) * wordsIncrementPerLevel},
     * so level 1 requires exactly {@code baseWordsRequired} words and each subsequent level
     * demands {@code wordsIncrementPerLevel} more.</p>
     *
     * @param level the 1-based level number
     * @return the word count required to advance from {@code level}; always positive
     */
    private int getWordsRequiredForLevel(int level) {
        return baseWordsRequired + (level - 1) * wordsIncrementPerLevel;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@link ModeType#NORMAL}
     */
    public ModeType getType() {
        return ModeType.NORMAL;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Normal mode starts the player with {@code 3} lives.  A life is lost each time a word
     * is missed (see {@link #onWordIncorrect(GameSession, Word)}).</p>
     *
     * @return {@code 3}
     */
    public int getInitialLives() {
        return 3;
    }

    // Returns spawn rate in intervals based of the level, but never goes below 1.5 seconds
    /**
     * {@inheritDoc}
     *
     * <p>The spawn interval decreases linearly with level: {@code 3.0 - (level - 1) * 0.15}
     * seconds, clamped to a minimum of {@code 1.5} seconds.  At level 1 the interval is 3.0 s;
     * at level 11 and beyond it is capped at 1.5 s.</p>
     *
     * @param level the current session level (1-based)
     * @return spawn interval in seconds; in the range [{@code 1.5}, {@code 3.0}]
     */
    public double getSpawnRate(int level) {
        double rate = 3.0 - (level - 1) * 0.15;
        return Math.max(rate, 1.5);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Uses a progressive probability distribution that shifts from {@link Difficulty#EASY}-heavy
     * at level 1 toward {@link Difficulty#HARD}-heavy at level 10:</p>
     * <ul>
     *   <li>EASY chance starts at 100 % and decreases by 20 percentage points per level,
     *       with a floor of 5 %.</li>
     *   <li>HARD chance starts at 0 % and increases by 10 percentage points from level 4
     *       onward, capped at 20 %.</li>
     *   <li>MEDIUM fills the remainder.</li>
     * </ul>
     *
     * <p>The returned value is passed to {@code WordRepository.getRandomWord()} to select a
     * word of matching complexity.</p>
     *
     * @param level the current session level (1-based, expected range 1–10)
     * @return the randomly chosen {@link Difficulty}; never {@code null}
     */
    // Progressive difficulty: starts mostly EASY, by level 10 no EASY words.
    public Difficulty getDifficultyForLevel(int level) {
        int easyChance = Math.max(5, 100 - (level - 1) * 20);
        int hardChance = Math.min(20, Math.max(0, (level - 4) * 10));
        int roll = random.nextInt(100);
        if (roll < easyChance) {
            return Difficulty.EASY;
        } else if (roll < 100 - hardChance) {
            return Difficulty.MEDIUM;
        } else {
            return Difficulty.HARD;
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Increments {@link #wordsClearedThisLevel}.  When the counter reaches the threshold
     * for the current level (calculated by {@link #getWordsRequiredForLevel(int)}),
     * {@code GameSession.advanceLevel()} is called to move to the next level, and if the new
     * level is within bounds (≤ 10) the player's progress is persisted via
     * {@code GameSession.getPlayer().unlockLevel()}.  The per-level counter is then reset to
     * zero.</p>
     *
     * @param session the active {@code GameSession}; must not be {@code null}
     * @param word    the {@code Word} that was correctly typed; must not be {@code null}
     */
    public void onWordCorrect(GameSession session, Word word) {
        wordsClearedThisLevel++;
        if (wordsClearedThisLevel >= getWordsRequiredForLevel(session.getLevel())) {
            session.advanceLevel();
            if (session.getLevel() <= 10) {
                session.getPlayer().unlockLevel(session.getLevel());
            }
            wordsClearedThisLevel = 0;
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Deducts one life from the session via {@code GameSession.loseLife()}.  When all three
     * lives are exhausted {@link #isSessionComplete(GameSession)} will return {@code true} on
     * the next tick, ending the session.</p>
     *
     * @param session the active {@code GameSession}; must not be {@code null}
     * @param word    the {@code Word} whose target expired without a correct response;
     *                must not be {@code null}
     */
    public void onWordIncorrect(GameSession session, Word word) {
        session.loseLife();
    }

    // TTL scales with word length, gets tighter at higher levels
    /**
     * {@inheritDoc}
     *
     * <p>The base TTL is {@code word.getText().length() * 0.8 + 2.0} seconds.  A level-based
     * multiplier — {@code max(0.7, 1.5 - (level - 1) * 0.09)} — shrinks the window as levels
     * increase, reaching its minimum of {@code 0.7×} around level 10.</p>
     *
     * @param word  the spawned {@code Word}; its text length drives the base TTL
     * @param level the current session level (1-based)
     * @return TTL in seconds; always positive
     */
    public double getTargetTTL(Word word, int level) {
        double baseTTL = word.getText().length() * 0.8 + 2.0;
        double multiplier = Math.max(0.7, 1.5 - (level - 1) * 0.09);
        return baseTTL * multiplier;
    }

    /**
     * {@inheritDoc}
     *
     * <p>The session is considered complete once the player has no lives remaining
     * ({@code session.getLives() <= 0}).  Note that successful completion of all ten levels
     * does not itself end the session — it is life exhaustion that triggers termination.</p>
     *
     * @param session the active {@code GameSession}; must not be {@code null}
     * @return {@code true} when {@code session.getLives() <= 0}; {@code false} otherwise
     */
    public boolean isSessionComplete(GameSession session) {
        return session.getLives() <= 0;
    }

}

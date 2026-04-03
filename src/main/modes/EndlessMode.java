package main.modes;

import main.engine.GameSession;
import main.gameplay.Word;
import java.util.Random;

/**
 * Implements the continuous survival game mode for KeyHunter.
 *
 * <p>Endless mode has no predetermined endpoint; the player types words until all three lives
 * are lost.  Unlike {@link NormalMode} there are no discrete levels: difficulty and spawn rate
 * both evolve smoothly based on the cumulative number of words the player has cleared during
 * the session.  Difficulty follows a fixed probability distribution (35 % EASY, 45 % MEDIUM,
 * 20 % HARD) and target TTL tightens gradually as more words are cleared.</p>
 *
 * <p>This class is instantiated by {@code GameEngine.createMode()} when the session's
 * {@link ModeType} is {@link ModeType#ENDLESS}.</p>
 *
 * @author
 * @see GameMode
 * @see NormalMode
 * @see TimedMode
 */
public class EndlessMode implements GameMode {

    /**
     * Running total of words correctly typed since the session began.
     * Used to scale spawn rate and TTL — both become more challenging as this value grows.
     * Incremented in {@link #onWordCorrect(GameSession, Word)}.
     */
    private int wordsCleared;

    /** Shared {@link Random} instance used for probabilistic difficulty selection. */
    private final Random random = new Random();

    /**
     * Constructs a new {@code EndlessMode} session, initialising the words-cleared counter
     * to zero.
     */
    public EndlessMode() {
        this.wordsCleared = 0;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@link ModeType#ENDLESS}
     */
    public ModeType getType() {
        return ModeType.ENDLESS;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Endless mode starts the player with {@code 3} lives.  A life is lost each time a word
     * target expires (see {@link #onWordIncorrect(GameSession, Word)}).</p>
     *
     * @return {@code 3}
     */
    public int getInitialLives() {
        return 3;
    }

    // though the interface takes in a level for endless mode we don't use it.
    // the spawn rate just progressively harder for each word cleared.
    /**
     * {@inheritDoc}
     *
     * <p>The {@code level} parameter is ignored in this implementation.  Instead the spawn
     * interval decreases as {@link #wordsCleared} grows:
     * {@code 3.0 - (wordsCleared / 15.0) * 0.15} seconds, clamped to a minimum of
     * {@code 0.5} seconds.  This creates a smooth, continuous difficulty ramp that is
     * independent of any level structure.</p>
     *
     * @param level ignored; endless mode derives spawn rate from cumulative word count
     * @return spawn interval in seconds; in the range [{@code 0.5}, {@code 3.0}]
     */
    public double getSpawnRate(int level) {
        double rate = 3.0 - (wordsCleared / 15.0) * 0.15;
        return Math.max(rate, 0.5);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Returns a difficulty drawn from a fixed probability distribution regardless of the
     * {@code level} argument:</p>
     * <ul>
     *   <li>35 % — {@link Difficulty#EASY}</li>
     *   <li>45 % — {@link Difficulty#MEDIUM}</li>
     *   <li>20 % — {@link Difficulty#HARD}</li>
     * </ul>
     *
     * <p>The returned value is passed to {@code WordRepository.getRandomWord()} to fetch a
     * word of matching complexity.</p>
     *
     * @param level ignored; endless mode uses a fixed distribution independent of level
     * @return the randomly chosen {@link Difficulty}; never {@code null}
     */
    // 35% EASY, 45% MEDIUM, 20% HARD — fixed distribution
    public Difficulty getDifficultyForLevel(int level) {
        int roll = random.nextInt(100);
        if (roll < 35) {
            return Difficulty.EASY;
        } else if (roll < 80) {
            return Difficulty.MEDIUM;
        } else {
            return Difficulty.HARD;
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Increments {@link #wordsCleared}, which indirectly tightens the spawn rate and
     * reduces target TTL for all subsequently spawned words.  No level advancement occurs;
     * difficulty scaling is purely word-count-driven.</p>
     *
     * @param session the active {@code GameSession}; must not be {@code null}
     * @param word    the {@code Word} that was correctly typed; must not be {@code null}
     */
    public void onWordCorrect(GameSession session, Word word) {
        wordsCleared++;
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

    // TTL scales with word length, gets tighter as more words are cleared
    /**
     * {@inheritDoc}
     *
     * <p>The base TTL is {@code word.getText().length() * 0.8 + 2.0} seconds.  A
     * word-count-based multiplier — {@code max(0.6, 1.3 - (wordsCleared / 30.0) * 0.1)} —
     * gradually reduces the available time as the player clears more words, reaching its
     * minimum of {@code 0.6×} after approximately 90 words.</p>
     *
     * @param word  the spawned {@code Word}; its text length drives the base TTL
     * @param level ignored; endless mode derives TTL scaling from cumulative word count
     * @return TTL in seconds; always positive
     */
    public double getTargetTTL(Word word, int level) {
        double baseTTL = word.getText().length() * 0.8 + 2.0;
        double multiplier = Math.max(0.6, 1.3 - (wordsCleared / 30.0) * 0.1);
        return baseTTL * multiplier;
    }

    /**
     * {@inheritDoc}
     *
     * <p>The session is considered complete once the player has no lives remaining
     * ({@code session.getLives() <= 0}).  Because endless mode has no level cap, survival is
     * the only measure of completion.</p>
     *
     * @param session the active {@code GameSession}; must not be {@code null}
     * @return {@code true} when {@code session.getLives() <= 0}; {@code false} otherwise
     */
    public boolean isSessionComplete(GameSession session) {
        return session.getLives() <= 0;
    }

}

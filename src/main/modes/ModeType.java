package main.modes;

/**
 * Enumerates the three distinct game modes available in KeyHunter.
 *
 * <p>A {@code ModeType} value is stored on every {@code GameSession} and is consulted by
 * {@code GameEngine} when deciding which {@link GameMode} implementation to instantiate via
 * {@code GameEngine.createMode()}.  It is also used by {@code GameModeSelectScreen} to render
 * the mode-selection UI, and by {@code HighScoreEntry}, {@code HighScoreTable}, and
 * {@code ScoreManager} to bucket and display high-score records per mode.</p>
 *
 * @author
 */
public enum ModeType {

    /**
     * A ten-level progression mode.  Word difficulty and spawn rate increase with each level.
     * The session ends when the player exhausts all lives.
     * Implemented by {@link NormalMode}.
     */
    NORMAL,

    /**
     * A continuous survival mode with no fixed endpoint.  The session continues until the
     * player loses all lives.  Difficulty and spawn rate escalate with the total number of
     * words cleared.
     * Implemented by {@link EndlessMode}.
     */
    ENDLESS,

    /**
     * A fixed-duration (60-second) mode.  Missing a word carries no life penalty; the session
     * ends when the elapsed time reaches the configured duration.
     * Implemented by {@link TimedMode}.
     */
    TIMED
}
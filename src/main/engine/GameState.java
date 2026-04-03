package main.engine;

/**
 * Represents the possible states of an active game session in KeyHunter.
 *
 * <p>This enum is used by {@link GameEngine} and {@link GameSession} to track and
 * control the flow of gameplay. {@link GameEngine#pause()} transitions the state
 * from {@code RUNNING} to {@code PAUSED}, {@link GameEngine#resume()} reverses that,
 * and {@link GameEngine#endSession()} or a completed mode condition transitions to
 * {@code GAME_OVER}. {@code GameScreen} reads the session state on every timer tick
 * to decide whether to advance the game loop.</p>
 *
 * @author
 */
public enum GameState{

    /** The game is actively running and accepting keystrokes and timer updates. */
    RUNNING,

    /** The game has been paused; no updates or keystrokes are processed. */
    PAUSED,

    /** The game session has ended; results are ready to be collected via {@link GameSession#createRunResult}. */
    GAME_OVER
}
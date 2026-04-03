package main.ui;

import main.gameplay.WordTarget;

import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * UI-layer object that tracks position, velocity, animation, and visual state
 * for a single bird on the game screen.
 *
 * <p>Each {@code BirdSprite} is paired with a {@link main.gameplay.WordTarget}
 * from the gameplay engine.  The sprite owns all rendering-related state
 * (coordinates, velocity, animation frame, and {@link VisualState}) while the
 * engine's {@code WordTarget} owns the linguistic state (the word to type,
 * whether it has been matched, etc.).  This separation keeps all rendering
 * logic out of the gameplay engine.</p>
 *
 * <p>A sprite progresses through three visual states:</p>
 * <ol>
 *   <li>{@link VisualState#FLYING} — the bird moves according to its initial
 *       velocity vector, cycling through wing-flap animation frames.</li>
 *   <li>{@link VisualState#STRUCK} — the bird freezes on screen for
 *       {@value #STRUCK_DURATION} seconds after {@link #strike()} is called.</li>
 *   <li>{@link VisualState#FALLING} — the bird accelerates downward at
 *       {@value #GRAVITY} px/s² until it leaves the screen.</li>
 * </ol>
 *
 * <p>Spawn direction is chosen by {@code GameScreen} based on the word
 * target's position and determines initial velocity and the flight-direction
 * row used when sampling frames from {@link BirdSpriteSheet}.</p>
 *
 * <p>Created by {@code GameScreen} whenever {@code TargetManager} spawns a
 * new {@link main.gameplay.WordTarget}.  {@link #update(double)} is called
 * every frame by {@code GameScreen}'s render loop, and
 * {@link #getImage(BirdSpriteSheet)} is called immediately afterwards to
 * obtain the image for painting.</p>
 *
 * @author
 */
public class BirdSprite {

    public enum SpawnDirection { LEFT, BOTTOM_LEFT, BOTTOM_CENTER }
    public enum VisualState { FLYING, STRUCK, FALLING }

    private static final double ANIM_FRAME_DURATION = 0.17; // ~6 fps wing cycle
    private static final double STRUCK_DURATION = 0.5;      // seconds before falling
    private static final double GRAVITY = 400;               // px/s^2 while falling

    private double x, y;
    private double vx, vy;
    private int birdType;               // 0=blue, 1=green, 2=red
    private VisualState state;
    private int animFrame;
    private double animTimer;
    private double stateTimer;
    private WordTarget target;
    private int flyingDirection;        // 0=diagonal, 1=upward, 2=horizontal

    /**
     * Constructs a new {@code BirdSprite} and initialises its position and
     * velocity according to the chosen spawn direction.
     *
     * <p>Initial coordinates and velocity components are randomised within
     * fixed ranges for each {@link SpawnDirection} to give each bird a
     * slightly different trajectory:</p>
     * <ul>
     *   <li>{@link SpawnDirection#LEFT} — enters from the left edge at a
     *       mid-screen height, moving right with a small vertical drift
     *       ({@code vx} 80–120 px/s, {@code vy} ±20 px/s).  Uses the
     *       diagonal flight-direction row.</li>
     *   <li>{@link SpawnDirection#BOTTOM_LEFT} — rises from the bottom-left
     *       corner moving up and to the right ({@code vx} 60–100 px/s,
     *       {@code vy} −80 to −120 px/s).  Uses the upward flight-direction
     *       row.</li>
     *   <li>{@link SpawnDirection#BOTTOM_CENTER} — rises from the bottom
     *       centre with a slight horizontal drift ({@code vx} ±10 px/s,
     *       {@code vy} −100 to −140 px/s).  Uses the horizontal flight-direction
     *       row.</li>
     * </ul>
     *
     * @param target    the {@link main.gameplay.WordTarget} this sprite
     *                  represents; used to correlate user input with the visual
     *                  bird via {@link #getTarget()}
     * @param birdType  the bird colour index: {@code 0}=blue, {@code 1}=green,
     *                  {@code 2}=red; must be in the range
     *                  {@code [0, BirdSpriteSheet.BIRD_TYPES)}
     * @param direction the edge of the screen from which the bird spawns;
     *                  determines initial position, velocity, and animation row
     * @param screenW   the current game canvas width in pixels, used to
     *                  compute spawn coordinates for
     *                  {@link SpawnDirection#BOTTOM_CENTER}
     * @param screenH   the current game canvas height in pixels, used to
     *                  compute spawn coordinates for
     *                  {@link SpawnDirection#LEFT} and
     *                  {@link SpawnDirection#BOTTOM_LEFT}
     */
    public BirdSprite(WordTarget target, int birdType, SpawnDirection direction,
                      int screenW, int screenH) {
        this.target = target;
        this.birdType = birdType;

        this.state = VisualState.FLYING;
        this.animFrame = 0;
        this.animTimer = 0;
        this.stateTimer = 0;
        Random rng = new Random();
        switch (direction) {
            case LEFT:
                x = -40;
                y = 100 + rng.nextInt(Math.max(1, screenH / 2 - 100));
                vx = 80 + rng.nextInt(41);   // 80-120 px/s
                vy = -20 + rng.nextInt(41);  // -20 to +20
                flyingDirection = 0; // row 3
                break;
            case BOTTOM_LEFT:
                x = -40;
                y = screenH + 40;
                vx = 60 + rng.nextInt(41);   // 60-100
                vy = -(80 + rng.nextInt(41)); // -80 to -120
                flyingDirection = 1; // row 4
                break;
            case BOTTOM_CENTER:
                x = screenW / 2.0 - 100 + rng.nextInt(201); // center ± 100
                y = screenH + 40;
                vx = -10 + rng.nextInt(21);  // -10 to +10
                vy = -(100 + rng.nextInt(41)); // -100 to -140
                flyingDirection = 2; // row 5
                break;
        }
    }

    /**
     * Advances position, animation frame, and state timers by one frame.
     *
     * <p>Behaviour depends on the current {@link VisualState}:</p>
     * <ul>
     *   <li>{@link VisualState#FLYING} — applies velocity to position and
     *       advances the wing-flap animation at approximately 6 fps
     *       ({@value #ANIM_FRAME_DURATION} s per frame).</li>
     *   <li>{@link VisualState#STRUCK} — keeps the bird frozen for
     *       {@value #STRUCK_DURATION} seconds, then transitions to
     *       {@link VisualState#FALLING}.</li>
     *   <li>{@link VisualState#FALLING} — applies gravitational acceleration
     *       ({@value #GRAVITY} px/s²) and moves the bird downward.</li>
     * </ul>
     *
     * <p>Called every frame by {@code GameScreen}'s render/update loop before
     * painting.</p>
     *
     * @param delta elapsed time since the last update, in seconds; typically a
     *              small fraction such as {@code 0.016} for a 60 fps loop
     */
    public void update(double delta) {
        stateTimer += delta;

        switch (state) {
            case FLYING:
                x += vx * delta;
                y += vy * delta;
                animTimer += delta;
                if (animTimer >= ANIM_FRAME_DURATION) {
                    animTimer -= ANIM_FRAME_DURATION;
                    animFrame = (animFrame + 1) % BirdSpriteSheet.FLYING_FRAMES;
                }
                break;

            case STRUCK:
                // Freeze in place for a moment
                if (stateTimer >= STRUCK_DURATION) {
                    transitionToFalling();
                }
                break;

            case FALLING:
                vy += GRAVITY * delta;
                y += vy * delta;
                break;
        }
    }

    /**
     * Transitions the sprite from {@link VisualState#FLYING} to
     * {@link VisualState#STRUCK}.
     *
     * <p>Velocity is zeroed so the bird freezes at its current position.
     * The state timer is reset to zero; once it exceeds
     * {@value #STRUCK_DURATION} seconds inside {@link #update(double)} the
     * sprite will automatically transition to {@link VisualState#FALLING}.</p>
     *
     * <p>Called by {@code GameScreen} when the player successfully types the
     * word associated with this sprite's {@link main.gameplay.WordTarget}.</p>
     */
    public void strike() {
        state = VisualState.STRUCK;
        stateTimer = 0;
        vx = 0;
        vy = 0;
    }

    private void transitionToFalling() {
        state = VisualState.FALLING;
        stateTimer = 0;
        vx = 0;
        vy = 0; // gravity will accelerate
    }

    /**
     * Returns the correct sprite image for the current visual state, animation
     * frame, and bird type.
     *
     * <p>Delegates to the appropriate method on {@link BirdSpriteSheet}:</p>
     * <ul>
     *   <li>{@link VisualState#FLYING} →
     *       {@link BirdSpriteSheet#getFlying(int, int, int)}</li>
     *   <li>{@link VisualState#STRUCK} →
     *       {@link BirdSpriteSheet#getStruck(int)}</li>
     *   <li>{@link VisualState#FALLING} →
     *       {@link BirdSpriteSheet#getFalling(int)}</li>
     * </ul>
     *
     * <p>Called by {@code GameScreen} during every paint pass to obtain the
     * image to draw at {@link #getX()}, {@link #getY()}.</p>
     *
     * @param sheet the loaded {@link BirdSpriteSheet} from which frames are
     *              sampled; must have had {@link BirdSpriteSheet#load()} called
     *              before this method is invoked
     * @return the {@link BufferedImage} for the current frame, or {@code null}
     *         if the sheet is not loaded or the state is unrecognised
     */
    public BufferedImage getImage(BirdSpriteSheet sheet) {
        switch (state) {
            case FLYING:
                return sheet.getFlying(flyingDirection, birdType, animFrame);
            case STRUCK:
                return sheet.getStruck(birdType);
            case FALLING:
                return sheet.getFalling(birdType);
            default:
                return null;
        }
    }

    /**
     * Returns {@code true} if the sprite has moved outside the visible game
     * canvas and should be removed from the active sprite list.
     *
     * <p>A generous margin (60 px on right/bottom, 100 px on left/top) is
     * used so that birds exiting at speed are fully off-screen before being
     * culled.  Called by {@code GameScreen} after each {@link #update(double)}
     * to decide whether to remove this sprite and clean up its associated
     * {@link main.gameplay.WordTarget}.</p>
     *
     * @param screenW the current game canvas width in pixels
     * @param screenH the current game canvas height in pixels
     * @return {@code true} if the sprite is no longer within (or near) the
     *         canvas bounds
     */
    public boolean isOffScreen(int screenW, int screenH) {
        return y > screenH + 60 || x > screenW + 60 || x < -100 || y < -100;
    }

    // --- Getters ---

    /**
     * Returns the sprite's current horizontal position on the game canvas.
     *
     * @return x-coordinate in pixels (may be negative when the bird is
     *         off-screen to the left)
     */
    public double getX()              { return x; }

    /**
     * Returns the sprite's current vertical position on the game canvas.
     *
     * @return y-coordinate in pixels (may exceed {@code screenH} when the
     *         bird has fallen below the bottom edge)
     */
    public double getY()              { return y; }

    /**
     * Returns the sprite's current {@link VisualState}.
     *
     * <p>Used by {@code GameScreen} to determine when a struck bird has
     * finished its death animation and can be culled from the active list.</p>
     *
     * @return the current {@link VisualState}
     */
    public VisualState getState()     { return state; }

    /**
     * Returns the {@link main.gameplay.WordTarget} paired with this sprite.
     *
     * <p>Used by {@code GameScreen} to correlate keyboard input with the
     * correct sprite.  May return {@code null} after {@link #clearTarget()}
     * has been called.</p>
     *
     * @return the associated {@link main.gameplay.WordTarget}, or {@code null}
     *         if it has been cleared
     */
    public WordTarget getTarget()     { return target; }

    /**
     * Detaches this sprite from its {@link main.gameplay.WordTarget}.
     *
     * <p>Called by {@code GameScreen} after the target is removed from the
     * engine's active list, preventing the sprite from holding a stale
     * reference to a recycled target object.</p>
     */
    public void clearTarget()         { this.target = null; }
}

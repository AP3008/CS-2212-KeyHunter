package main.ui;

import main.gameplay.WordTarget;

import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * UI-layer object that tracks position, velocity, animation, and visual state
 * for a single bird on the game screen.  Keeps all rendering logic out of the
 * gameplay engine.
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
    private SpawnDirection direction;
    private VisualState state;
    private int animFrame;
    private double animTimer;
    private double stateTimer;
    private WordTarget target;
    private boolean useVerticalFrames;  // true → row 4 (upward), false → row 3 (horizontal)
    private boolean flipHorizontal;     // true if bird should be drawn mirrored

    public BirdSprite(WordTarget target, int birdType, SpawnDirection direction,
                      int screenW, int screenH) {
        this.target = target;
        this.birdType = birdType;
        this.direction = direction;
        this.state = VisualState.FLYING;
        this.animFrame = 0;
        this.animTimer = 0;
        this.stateTimer = 0;
        this.flipHorizontal = false;

        Random rng = new Random();
        switch (direction) {
            case LEFT:
                x = -40;
                y = 100 + rng.nextInt(Math.max(1, screenH / 2 - 100));
                vx = 80 + rng.nextInt(41);   // 80-120 px/s
                vy = -20 + rng.nextInt(41);  // -20 to +20
                useVerticalFrames = false;
                break;
            case BOTTOM_LEFT:
                x = -40;
                y = screenH + 40;
                vx = 60 + rng.nextInt(41);   // 60-100
                vy = -(80 + rng.nextInt(41)); // -80 to -120
                useVerticalFrames = false;
                break;
            case BOTTOM_CENTER:
                x = screenW / 2.0 - 100 + rng.nextInt(201); // center ± 100
                y = screenH + 40;
                vx = -10 + rng.nextInt(21);  // -10 to +10
                vy = -(100 + rng.nextInt(41)); // -100 to -140
                useVerticalFrames = true;
                break;
        }
    }

    /** Advance position, animation frame, and state timers. */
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

    /** Move from FLYING → STRUCK. */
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

    /** Get the correct sprite image for current state + frame + bird type. */
    public BufferedImage getImage(BirdSpriteSheet sheet) {
        switch (state) {
            case FLYING:
                if (useVerticalFrames) {
                    return sheet.getFlyingV(birdType, animFrame);
                } else {
                    return sheet.getFlyingH(birdType, animFrame);
                }
            case STRUCK:
                return sheet.getStruck(birdType);
            case FALLING:
                return sheet.getFalling(birdType);
            default:
                return null;
        }
    }

    public boolean isOffScreen(int screenW, int screenH) {
        return y > screenH + 60 || x > screenW + 60 || x < -100 || y < -100;
    }

    // --- Getters ---
    public double getX()              { return x; }
    public double getY()              { return y; }
    public int getBirdType()          { return birdType; }
    public VisualState getState()     { return state; }
    public WordTarget getTarget()     { return target; }
    public SpawnDirection getDirection() { return direction; }
    public boolean shouldFlipH()      { return flipHorizontal; }
    public void clearTarget()         { this.target = null; }
}

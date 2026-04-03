package main.ui;

import java.awt.image.BufferedImage;

/**
 * Extracts and caches individual bird sprite frames from the
 * duckhunt_various_sprites_sheet.png sprite sheet.
 *
 * <p>Layout (rows 1-2 are dog, ignored):</p>
 * <ul>
 *   <li>Row 3 (y=119, h=28): 3 bird types x 3 flying frames (direction 1 — diagonal)</li>
 *   <li>Row 4 (y=157, h=31): 3 bird types x 3 flying frames (direction 2 — upward)</li>
 *   <li>Row 5 (y=197, h=31): 3 bird types x 3 flying frames (direction 3 — horizontal)</li>
 *   <li>Row 6 (y=237, h=30): 3 bird types x 2 frames each (hit + falling)</li>
 * </ul>
 *
 * <p>Bird types: 0=blue, 1=green, 2=red</p>
 *
 * <p>The sheet is loaded through {@link AssetLoader#loadImage(String)} so the
 * underlying PNG is cached and read from disk only once.  {@link #load()} must
 * be called before any of the frame-retrieval methods.</p>
 *
 * <p>Consumed exclusively by {@link BirdSprite}, which calls
 * {@link #getFlying(int, int, int)}, {@link #getStruck(int)}, and
 * {@link #getFalling(int)} every render frame to obtain the correct image for
 * the sprite's current animation state.</p>
 *
 * @author
 */
public class BirdSpriteSheet {

    private static final String SHEET_PATH = "sprites/duckhunt_various_sprites_sheet.png";

    // --- Flying rows (3 frames per bird, 3 bird types) ---
    private static final int[] GROUP_X = {0, 130, 260};
    private static final int GROUP_WIDTH = 113;
    private static final int FRAMES_PER_GROUP = 3;

    private static final int[] ROW3 = {119, 28}; // flying direction 1
    private static final int[] ROW4 = {157, 31}; // flying direction 2
    private static final int[] ROW5 = {197, 31}; // flying direction 3

    // --- Hit/Falling row (2 frames per bird, different layout) ---
    private static final int ROW6_Y = 237;
    private static final int ROW6_H = 30;
    // {hitX, hitW, fallX, fallW} for each bird type
    private static final int[][] HIT_FALL = {
        {1,  31, 48,  18},   // blue
        {131, 31, 178, 18},  // green
        {261, 31, 308, 18},  // red
    };

    public static final int BIRD_TYPES = 3;
    public static final int FLYING_FRAMES = 3;
    private static final int FLYING_DIRS = 3;

    // [birdType][frame]
    private BufferedImage[][][] flying; // [direction][birdType][frame]
    private BufferedImage[] struck;     // [birdType]
    private BufferedImage[] falling;    // [birdType]

    private boolean loaded;

    /**
     * Parses the sprite sheet and populates the internal frame arrays.
     *
     * <p>This method is idempotent — if the sheet has already been loaded
     * successfully the call returns immediately without re-reading the image.
     * The full sprite sheet is loaded via {@link AssetLoader#loadImage(String)};
     * if that call returns {@code null} (file not found or I/O error) a message
     * is printed to {@code System.err} and the object is left in an
     * uninitialised state where all frame-retrieval methods will return
     * {@code null}.</p>
     *
     * <p>Should be called once per game session before the first call to any
     * frame-retrieval method.  Typically invoked by {@code GameScreen} during
     * initialisation.</p>
     */
    public void load() {
        if (loaded) return;

        BufferedImage sheet = AssetLoader.loadImage(SHEET_PATH);
        if (sheet == null) {
            System.err.println("BirdSpriteSheet: failed to load " + SHEET_PATH);
            return;
        }

        flying = new BufferedImage[FLYING_DIRS][][];
        flying[0] = extractFlyingRow(sheet, ROW3);
        flying[1] = extractFlyingRow(sheet, ROW4);
        flying[2] = extractFlyingRow(sheet, ROW5);

        // Extract hit / falling from row 6
        struck = new BufferedImage[BIRD_TYPES];
        falling = new BufferedImage[BIRD_TYPES];
        for (int b = 0; b < BIRD_TYPES; b++) {
            int hx = HIT_FALL[b][0], hw = HIT_FALL[b][1];
            int fx = HIT_FALL[b][2], fw = HIT_FALL[b][3];
            struck[b]  = sheet.getSubimage(hx, ROW6_Y, hw, ROW6_H);
            falling[b] = sheet.getSubimage(fx, ROW6_Y, fw, ROW6_H);
        }

        loaded = true;
    }

    /**
     * Extracts all bird-type and animation-frame sub-images from a single
     * horizontal row of the sprite sheet.
     *
     * <p>Each row contains {@link #BIRD_TYPES} groups of
     * {@link #FLYING_FRAMES} frames arranged left-to-right.  The method slices
     * each cell using {@link BufferedImage#getSubimage} and handles edge cases
     * where the last cell in a group is slightly narrower than the others due
     * to pixel rounding.</p>
     *
     * @param sheet  the full sprite sheet image as loaded by
     *               {@link AssetLoader#loadImage(String)}
     * @param rowDef a two-element array {@code {y, height}} describing the
     *               vertical position and pixel height of the row to extract
     * @return a {@code [BIRD_TYPES][FLYING_FRAMES]} array of sub-images;
     *         individual entries may be {@code null} if the computed crop
     *         rectangle falls outside the sheet bounds
     */
    private BufferedImage[][] extractFlyingRow(BufferedImage sheet, int[] rowDef) {
        int y = rowDef[0];
        int h = rowDef[1];
        int cellW = GROUP_WIDTH / FRAMES_PER_GROUP;

        BufferedImage[][] frames = new BufferedImage[BIRD_TYPES][FLYING_FRAMES];
        for (int b = 0; b < BIRD_TYPES; b++) {
            for (int f = 0; f < FRAMES_PER_GROUP; f++) {
                int x = GROUP_X[b] + f * cellW;
                int w = (f < FRAMES_PER_GROUP - 1) ? cellW : (GROUP_WIDTH - f * cellW);
                w = Math.min(w, sheet.getWidth() - x);
                int ch = Math.min(h, sheet.getHeight() - y);
                if (x >= 0 && y >= 0 && w > 0 && ch > 0) {
                    frames[b][f] = sheet.getSubimage(x, y, w, ch);
                }
            }
        }
        return frames;
    }

    /**
     * Returns a single animation frame for a flying bird.
     *
     * <p>The {@code frame} index is wrapped modulo {@link #FLYING_FRAMES} so
     * callers can pass a monotonically increasing counter without bounds
     * checking.</p>
     *
     * <p>Called every render tick by {@link BirdSprite#getImage(BirdSpriteSheet)}
     * when the sprite is in the {@link BirdSprite.VisualState#FLYING} state.</p>
     *
     * @param direction the flight-direction row: {@code 0}=diagonal,
     *                  {@code 1}=upward, {@code 2}=horizontal
     * @param birdType  the bird colour: {@code 0}=blue, {@code 1}=green,
     *                  {@code 2}=red
     * @param frame     the animation frame index (automatically wrapped)
     * @return the corresponding sub-image, or {@code null} if
     *         {@link #load()} has not been called or failed
     */
    public BufferedImage getFlying(int direction, int birdType, int frame) {
        if (flying == null) return null;
        return flying[direction][birdType][frame % FLYING_FRAMES];
    }

    /**
     * Returns the "struck" (hit) frame for the given bird type.
     *
     * <p>This is the static image displayed during the brief pause after the
     * player correctly types the associated word and before the bird begins
     * falling.  Called by {@link BirdSprite#getImage(BirdSpriteSheet)} when
     * the sprite is in the {@link BirdSprite.VisualState#STRUCK} state.</p>
     *
     * @param birdType the bird colour: {@code 0}=blue, {@code 1}=green,
     *                 {@code 2}=red
     * @return the hit-frame sub-image, or {@code null} if {@link #load()} has
     *         not been called or failed
     */
    public BufferedImage getStruck(int birdType) {
        if (struck == null) return null;
        return struck[birdType];
    }

    /**
     * Returns the "falling" frame for the given bird type.
     *
     * <p>Displayed while the bird descends off-screen under gravity after
     * being struck.  Called by {@link BirdSprite#getImage(BirdSpriteSheet)}
     * when the sprite is in the {@link BirdSprite.VisualState#FALLING}
     * state.</p>
     *
     * @param birdType the bird colour: {@code 0}=blue, {@code 1}=green,
     *                 {@code 2}=red
     * @return the falling-frame sub-image, or {@code null} if {@link #load()}
     *         has not been called or failed
     */
    public BufferedImage getFalling(int birdType) {
        if (falling == null) return null;
        return falling[birdType];
    }

}

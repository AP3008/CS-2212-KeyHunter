package main.ui;

import java.awt.image.BufferedImage;

/**
 * Extracts and caches individual bird sprite frames from the
 * duckhunt_various_sprites_sheet.png sprite sheet.
 *
 * Layout (rows 1-2 are dog, ignored):
 *   Row 3 (y=119, h=28): 3 bird types x 3 flying frames (direction 1 — diagonal)
 *   Row 4 (y=157, h=31): 3 bird types x 3 flying frames (direction 2 — upward)
 *   Row 5 (y=197, h=31): 3 bird types x 3 flying frames (direction 3 — horizontal)
 *   Row 6 (y=237, h=30): 3 bird types x 2 frames each (hit + falling)
 *
 * Bird types: 0=blue, 1=green, 2=red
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
    public static final int FLYING_DIRS = 3;

    // [birdType][frame]
    private BufferedImage[][][] flying; // [direction][birdType][frame]
    private BufferedImage[] struck;     // [birdType]
    private BufferedImage[] falling;    // [birdType]

    private boolean loaded;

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

    /** Get a flying frame. direction: 0=diagonal, 1=upward, 2=horizontal */
    public BufferedImage getFlying(int direction, int birdType, int frame) {
        if (flying == null) return null;
        return flying[direction][birdType][frame % FLYING_FRAMES];
    }

    public BufferedImage getStruck(int birdType) {
        if (struck == null) return null;
        return struck[birdType];
    }

    public BufferedImage getFalling(int birdType) {
        if (falling == null) return null;
        return falling[birdType];
    }

    public boolean isLoaded() {
        return loaded;
    }
}

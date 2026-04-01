package main.ui;

import java.awt.image.BufferedImage;

/**
 * Extracts and caches individual bird sprite frames from the
 * duckhunt_various_sprites_sheet.png sprite sheet.
 *
 * Layout (rows 1-2 are dog, ignored):
 *   Row 3 (y=119, h=28): 3 bird types x 3 horizontal-flight frames
 *   Row 4 (y=157, h=31): 3 bird types x 3 upward-flight frames
 *   Row 5 (y=197, h=31): 3 bird types x 3 frames (struck, falling, extra)
 *
 * Bird types: 0=blue, 1=green, 2=red
 */
public class BirdSpriteSheet {

    private static final String SHEET_PATH = "sprites/duckhunt_various_sprites_sheet.png";

    // X-start of each bird-type group
    private static final int[] GROUP_X = {0, 130, 260};
    private static final int GROUP_WIDTH = 113;
    private static final int FRAMES_PER_GROUP = 3;

    // Row definitions: {yStart, height}
    private static final int[] ROW3 = {119, 28}; // horizontal flight
    private static final int[] ROW4 = {157, 31}; // upward flight
    private static final int[] ROW5 = {197, 31}; // struck / falling

    public static final int BIRD_TYPES = 3;
    public static final int FLYING_FRAMES = 3;

    // [birdType][frame]
    private BufferedImage[][] flyingH; // horizontal flight (row 3)
    private BufferedImage[][] flyingV; // upward flight (row 4)
    private BufferedImage[] struck;    // [birdType]
    private BufferedImage[] falling;   // [birdType]

    private boolean loaded;

    public void load() {
        if (loaded) return;

        BufferedImage sheet = AssetLoader.loadImage(SHEET_PATH);
        if (sheet == null) {
            System.err.println("BirdSpriteSheet: failed to load " + SHEET_PATH);
            return;
        }

        flyingH = extractRow(sheet, ROW3);
        flyingV = extractRow(sheet, ROW4);

        BufferedImage[][] row5 = extractRow(sheet, ROW5);
        struck = new BufferedImage[BIRD_TYPES];
        falling = new BufferedImage[BIRD_TYPES];
        for (int b = 0; b < BIRD_TYPES; b++) {
            struck[b] = row5[b][0];
            falling[b] = row5[b][1];
        }

        loaded = true;
    }

    private BufferedImage[][] extractRow(BufferedImage sheet, int[] rowDef) {
        int y = rowDef[0];
        int h = rowDef[1];
        int cellW = GROUP_WIDTH / FRAMES_PER_GROUP; // ~37

        BufferedImage[][] frames = new BufferedImage[BIRD_TYPES][FLYING_FRAMES];
        for (int b = 0; b < BIRD_TYPES; b++) {
            for (int f = 0; f < FRAMES_PER_GROUP; f++) {
                int x = GROUP_X[b] + f * cellW;
                int w = (f < FRAMES_PER_GROUP - 1) ? cellW : (GROUP_WIDTH - f * cellW);
                // Clamp to sheet bounds
                w = Math.min(w, sheet.getWidth() - x);
                h = Math.min(h, sheet.getHeight() - y);
                if (x >= 0 && y >= 0 && w > 0 && h > 0) {
                    frames[b][f] = sheet.getSubimage(x, y, w, h);
                }
            }
        }
        return frames;
    }

    public BufferedImage getFlyingH(int birdType, int frame) {
        if (flyingH == null) return null;
        return flyingH[birdType][frame % FLYING_FRAMES];
    }

    public BufferedImage getFlyingV(int birdType, int frame) {
        if (flyingV == null) return null;
        return flyingV[birdType][frame % FLYING_FRAMES];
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

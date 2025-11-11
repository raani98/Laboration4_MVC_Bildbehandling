package model.processors;

/**
 * This class changes brightness and contrast of an image
 * using Window/Level.
 *
 * Window = how wide the intensity range is
 * Level = the center (starting point) of the range
 *
 * It makes pixels inside the range brighter and
 * pixels outside the range either black or white.
 */
public class WindowLevelProcessor implements IPixelProcessor {

    private final int level;
    private final int window;

    public WindowLevelProcessor(int level, int window) {
        this.level = level;
        this.window = window;
    }

    /**
     * Applies window/level to the image.
     * Pixels below the window become black, above become white,
     * and inside the window they are scaled linearly to 0-255.
     *
     * @param src the original image as ARGB matrix
     * @return new matrix with adjusted brightness/contrast
     */
    @Override
    public int[][] processImage(int[][] src) {
        int width = src.length;
        int height = src[0].length;
        int[][] result = new int[width][height];

        double lower = level;
        double upper = level + window;

        if (upper <= lower) upper = lower + 1;

        double k = 255.0 / (upper - lower);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int argb = src[x][y];
                int a = (argb >> 24) & 0xFF;

                int r = (argb >> 16) & 0xFF;

                int newVal;
                if (r <= lower)
                    newVal = 0;
                else if (r >= upper)
                    newVal = 255;
                else
                    newVal = (int) ((r - lower) * k);

                newVal = Math.max(0, Math.min(255, newVal));

                result[x][y] = (a << 24) | (newVal << 16) | (newVal << 8) | newVal;
            }
        }

        return result;
    }
}

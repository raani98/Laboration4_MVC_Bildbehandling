package model.processors;

import model.converters.PixelConverter;

/**
 * This class sharpens an image by first doing a Gaussian blur
 * and then adding the difference between the original and the blurred image.
 *
 * The formula is basically: Sharpen = Original + (Original - Blur)
 * This makes edges more clear because blur "softens" the image,
 * so the difference is bigger around edges.
 */
public class SharpenProcessor implements IPixelProcessor {
    //We reuse BlurProcessor instead of copying the code

    private final BlurProcessor blurProcessor = new BlurProcessor();
    /**
     * Applies the sharpen logic on every pixel.
     *
     * @param src the original image as ARGB matrix
     * @return a new matrix where the image is sharpened
     */
    @Override
    public int[][] processImage(int[][] src) {
        int width = src.length;
        int height = src[0].length;
        int[][] blurred = blurProcessor.processImage(src);
        int[][] out = new int[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int orig = src[x][y];
                int blur = blurred[x][y];
                int a = PixelConverter.getAlpha(orig);

                int r = clamp(PixelConverter.getRed(orig) + (PixelConverter.getRed(orig) - PixelConverter.getRed(blur)));
                int g = clamp(PixelConverter.getGreen(orig) + (PixelConverter.getGreen(orig) - PixelConverter.getGreen(blur)));
                int b = clamp(PixelConverter.getBlue(orig) + (PixelConverter.getBlue(orig) - PixelConverter.getBlue(blur)));

                out[x][y] = PixelConverter.toArgbPixel(a, r, g, b);
            }
        }
        return out;
    }

    /**
     * Makes sure the values stay in 0-255 range,
     * because color channels must be in this range.
     *
     * @param val a color value that might be out of range
     * @return the value "clamped" to 0-255
     */
    private int clamp(int val) {
        return Math.max(0, Math.min(255, val));
    }
}

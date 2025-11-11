package model.processors;

import model.converters.PixelConverter;

/**
 * This class inverts the colors of an image.
 * Example: if a pixel has r=10, after invert it becomes 255-10 = 245.
 *
 * This class implements IPixelProcessor so we can use it
 * like other filters in the program.
 */

public class InvertProcessor implements IPixelProcessor {

    /**
     * Loops through the whole image matrix and makes a new matrix
     * where every pixel is inverted in R, G, B (alpha stays the same).
     *
     * @param src the image as a 2D array of ARGB pixels
     * @return a new 2D array with inverted pixels
     */
    @Override
    public int[][] processImage(int[][] src) {
        int width = src.length;
        int height = src[0].length;
        int[][] out = new int[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int p = src[x][y];
                int a = PixelConverter.getAlpha(p);
                int r = 255 - PixelConverter.getRed(p);
                int g = 255 - PixelConverter.getGreen(p);
                int b = 255 - PixelConverter.getBlue(p);
                out[x][y] = PixelConverter.toArgbPixel(a, r, g, b);
            }
        }
        return out;
    }
}
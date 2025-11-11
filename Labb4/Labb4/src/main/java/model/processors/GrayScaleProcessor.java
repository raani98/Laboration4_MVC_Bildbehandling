package model.processors;

import model.converters.PixelConverter;

/**
 * A simple image processor that turns a color image into grayscale.
 * It calculates the average of R, G, and B for each pixel
 * and sets all three channels to that value.
 *
 * This class implements IPixelProcessor so we can use it
 * like other filters/processors in the program.
 */
public class GrayScaleProcessor implements IPixelProcessor {

    /**
     * Takes a 2D array of ARGB pixels and returns a new image
     * where all color information is turned into gray.
     *
     * @param src the original image as a matrix of ARGB pixels
     * @return a new 2D array of same size but all pixels are gray
     */
    @Override
    public int[][] processImage(int[][] src) {
        int width = src.length;
        int height = src[0].length;
        int[][] dst = new int[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int p = src[x][y];
                int a = PixelConverter.getAlpha(p);
                int r = PixelConverter.getRed(p);
                int g = PixelConverter.getGreen(p);
                int b = PixelConverter.getBlue(p);

                int gray = (int) ((r + g + b) / 3.0);

                dst[x][y] = PixelConverter.toArgbPixel(a, gray, gray, gray);
            }
        }
        return dst;
    }
}

package model.converters;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

/**
 * ImagePixelsConverter is a helper class used to convert
 * between JavaFX Images and 2D pixel arrays (ARGB).
 * It also contains some simple image processing methods
 * like invert, blur, sharpen, window/level and grayscale.
 *
 * All methods are static and the class stores no data.
 * It is mainly used by the model or processor classes
 * to work with the image pixels.
 */
public class ImagePixelsConverter {

    /**
     * Converts a JavaFX Image into a 2D array of ARGB pixels.
     *
     * @param image the image to convert
     * @return a 2D array where each int is one ARGB pixel
     */
    public static int[][] imageToPixels(Image image) {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        int[][] pixels = new int[width][height];

        PixelReader reader = image.getPixelReader();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                pixels[x][y] = reader.getArgb(x, y);
            }
        }
        return pixels;
    }

    /**
     * Converts a 2D array of ARGB pixels into a JavaFX WritableImage.
     *
     * @param matrix the 2D ARGB pixel array
     * @return a new WritableImage built from the matrix
     */
    public static WritableImage pixelsToImage(int[][] matrix) {
        int width = matrix.length;
        int height = matrix[0].length;
        WritableImage output = new WritableImage(width, height);

        PixelWriter writer = output.getPixelWriter();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                writer.setArgb(x, y, matrix[x][y]);
            }
        }
        return output;
    }

    /**
     * Inverts all colors in a pixel matrix.
     *
     * @param src the original pixel matrix
     * @return a new matrix with inverted colors
     */
    public static int[][] invertMatrix(int[][] src) {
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

    /**
     * Applies a simple weighted blur (like Gaussian blur).
     *
     * @param src the original pixel matrix
     * @return a blurred matrix
     */
    public static int[][] blurMatrix(int[][] src) {
        int width = src.length;
        int height = src[0].length;
        int[][] out = new int[width][height];


        int[][] weights = {
                {1, 2, 1},
                {2, 4, 2},
                {1, 2, 1}
        };
        int weightSum = 16;

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                double r = 0, g = 0, b = 0;
                int a = PixelConverter.getAlpha(src[x][y]);

                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        int nx = x + dx;
                        int ny = y + dy;
                        if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                            int weight = weights[dx + 1][dy + 1];
                            int p = src[nx][ny];
                            r += PixelConverter.getRed(p) * weight;
                            g += PixelConverter.getGreen(p) * weight;
                            b += PixelConverter.getBlue(p) * weight;
                        }
                    }
                }

                int rr = (int) Math.round(r / weightSum);
                int gg = (int) Math.round(g / weightSum);
                int bb = (int) Math.round(b / weightSum);

                out[x][y] = PixelConverter.toArgbPixel(a, rr, gg, bb);
            }
        }
        return out;
    }

    /**
     * Sharpens the image by subtracting a blurred version from the original.
     *
     * @param src the original pixel matrix
     * @return a sharpened matrix
     */
    public static int[][] sharpenMatrix(int[][] src) {
        int width = src.length;
        int height = src[0].length;
        int[][] blurred = blurMatrix(src);
        int[][] out = new int[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int p = src[x][y];
                int b = blurred[x][y];

                int a = PixelConverter.getAlpha(p);
                int r = clamp(PixelConverter.getRed(p) + (PixelConverter.getRed(p) - PixelConverter.getRed(b)));
                int g = clamp(PixelConverter.getGreen(p) + (PixelConverter.getGreen(p) - PixelConverter.getGreen(b)));
                int bl = clamp(PixelConverter.getBlue(p) + (PixelConverter.getBlue(p) - PixelConverter.getBlue(b)));

                out[x][y] = PixelConverter.toArgbPixel(a, r, g, bl);
            }
        }
        return out;
    }

    /**
     * Applies window/level to adjust contrast and brightness.
     * Also converts to grayscale at the same time.
     *
     * @param src original pixel matrix
     * @param level the center of the intensity range
     * @param window the width of the intensity range
     * @return an adjusted grayscale matrix
     */
    public static int[][] applyWindowLevel(int[][] src, int level, int window) {
        int width = src.length;
        int height = src[0].length;
        int[][] out = new int[width][height];

        double slope = 255.0 / window;

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int p = src[x][y];
                int a = PixelConverter.getAlpha(p);


                int intensity = PixelConverter.getRed(p);

                int newVal;
                if (intensity < level) newVal = 0;
                else if (intensity > level + window) newVal = 255;
                else newVal = (int) ((intensity - level) * slope);

                newVal = clamp(newVal);
                out[x][y] = PixelConverter.toArgbPixel(a, newVal, newVal, newVal);
            }
        }
        return out;
    }

    /**
     * Converts an RGB image into grayscale by averaging the 3 color channels.
     *
     * @param src original pixel matrix
     * @return a grayscale pixel matrix
     */
    public static int[][] toGrayscale(int[][] src) {
        int width = src.length;
        int height = src[0].length;
        int[][] dst = new int[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int rgb = src[x][y];
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8)  & 0xFF;
                int b = rgb & 0xFF;

                int gray = (int)((r + g + b) / 3.0);

                dst[x][y] = (0xFF << 24) | (gray << 16) | (gray << 8) | gray;
            }
        }
        return dst;
    }

    /**
     * Clamps a value into the 0-255 range.
     *
     * @param val value to clamp
     * @return the clamped value
     */
    private static int clamp(int val) {
        return Math.max(0, Math.min(255, val));
    }
}

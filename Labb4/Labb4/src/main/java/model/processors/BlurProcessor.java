package model.processors;

import model.converters.PixelConverter;

/**
 * This is a image processor that makes a blur effect.
 * It uses a 3x3 Gaussian kernel (1,2,1 / 2,4,2 / 1,2,1)
 * so the blur looks smoother than a normal box blur.
 *
 * This class implements IPixelProcessor so we can use it
 * the same way as other processors in the system.
 */
public class BlurProcessor implements IPixelProcessor {

    /**
     * Takes a 2D array of ARGB pixels and returns a new array
     * where every pixel is blurred using the Gaussian kernel.
     *
     * @param src the original pixel array (ARGB)
     * @return a new 2D array with the blurred image
     */
    @Override
    public int[][] processImage(int[][] src) {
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
}

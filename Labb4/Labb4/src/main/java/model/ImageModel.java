package model;

/**
 * This class stores the image data as a 2D ARGB array.
 * It also keeps the original image so we can reset it.
 * You can also get a histogram of the image.
 */
public class ImageModel {
    private int[][] imageMatrix;
    private int[][] originalMatrix;

    /**
     * Creates an empty image model (no image yet).
     */
    public ImageModel() {
        imageMatrix = null;
        originalMatrix = null;
    }

    /**
     * Sets a new image. Also saves a copy as the original.
     *
     * @param matrix 2D ARGB array of the new image
     */
    public void setNewImageMatrix(int[][] matrix) {
        this.imageMatrix = copyMatrix(matrix);
        this.originalMatrix = copyMatrix(matrix);
    }

    /**
     * Updates the current image (for filters like blur or invert).
     *
     * @param matrix new 2D ARGB array
     */
    public void setImageMatrix(int[][] matrix) {
        this.imageMatrix = copyMatrix(matrix);
    }

    /**
     * Returns the current image as a 2D ARGB array.
     *
     * @return current image matrix
     */
    public int[][] getImageMatrix() {
        return imageMatrix;
    }

    /**
     * Resets the image back to the original version.
     */
    public void resetToOriginal() {
        if (originalMatrix != null) {
            imageMatrix = copyMatrix(originalMatrix);
        }
    }

    /**
     * Calculates a simple RGB histogram for the image.
     *
     * @return 2D array [256][3] with counts for R,G,B channels
     */
    public int[][] calculateHistogram() {
        if (imageMatrix == null) return new int[256][3];

        int width = imageMatrix.length;
        int height = imageMatrix[0].length;
        int[][] histogram = new int[256][3];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int pixel = imageMatrix[x][y];
                int r = (pixel >> 16) & 0xFF;
                int g = (pixel >> 8) & 0xFF;
                int b = pixel & 0xFF;
                histogram[r][0]++;
                histogram[g][1]++;
                histogram[b][2]++;
            }
        }
        return histogram;
    }

    /**
     * Makes a deep copy of a 2D array.
     *
     * @param matrix the matrix to copy
     * @return a new copy of the matrix
     */
    private int[][] copyMatrix(int[][] matrix) {
        int width = matrix.length;
        int height = matrix[0].length;
        int[][] copy = new int[width][height];
        for (int x = 0; x < width; x++) {
            System.arraycopy(matrix[x], 0, copy[x], 0, height);
        }
        return copy;
    }
}

package model;

import javafx.scene.image.Image;
import model.converters.ImagePixelsConverter;
import model.processors.IPixelProcessor;

/**
 * This class is a simple facade for the image model.
 * It lets you load images, apply filters, get histograms,
 * and convert between Image and pixel matrix.
 */
public class ImageFacade {

    private final ImageModel imageModel = new ImageModel();

    /**
     * Loads a new JavaFX Image and saves it as a matrix in the model.
     *
     * @param fxImage the image to load
     */
    public void loadNewImage(Image fxImage) {
        int[][] matrix = ImagePixelsConverter.imageToPixels(fxImage);
        imageModel.setNewImageMatrix(matrix);
    }

    /**
     * Applies a filter (processor) to the current image.
     *
     * @param processor any class that implements IPixelProcessor
     */
    public void applyProcessor(IPixelProcessor processor) {
        int[][] current = imageModel.getImageMatrix();
        int[][] result = processor.processImage(current);
        imageModel.setImageMatrix(result);
    }

    /**
     * Gets the current pixel matrix.
     *
     * @return the current image as a 2D ARGB array
     */
    public int[][] getCurrentImageMatrix() {
        return imageModel.getImageMatrix();
    }

    /**
     * Resets the image to its original version.
     */
    public void resetImage() {
        imageModel.resetToOriginal();
    }

    /**
     * Returns the current image as a JavaFX Image.
     *
     * @return the current image
     */
    public Image getCurrentImage() {
        return ImagePixelsConverter.pixelsToImage(imageModel.getImageMatrix());
    }

    /**
     * Gets histogram data for the current image.
     *
     * @return a 2D array with histogram values
     */
    public int[][] getHistogram() {
        return imageModel.calculateHistogram();
    }

    /**
     * Checks if there is a loaded image.
     *
     * @return true if an image is loaded, false otherwise
     */
    public boolean hasImage() {
        return imageModel.getImageMatrix() != null;
    }

}

package controller;

import javafx.scene.image.Image;
import javafx.scene.control.Alert;

import model.ImageFacade;
import model.io.FileIO.ImageFileHandler;
import model.processors.*;
import view.MainView;

/**
 * This class works as the "middle-man" between the View (GUI) and the Model (ImageFacade).
 * It listens to user actions in the menu and toolbar, and then calls the right functions
 * in the model to load, save or process the image. After that, it updates the view.
 *
 * In short:
 *  - View → user clicks something
 *  - Controller → decides what to do
 *  - Model (Facade) → actually does the work
 *  - Controller → tells View to show the result
 */
public class MainController {

    private final ImageFacade facade;
    private final MainView view;

    /**
     * Connects the controller with the view and the model (facade),
     * and also sets up all the menu actions so they call the right methods.
     *
     * @param f the facade that handles image logic
     * @param v the main view that draws the UI
     */
    public MainController(ImageFacade f, MainView v) {
        this.facade = f;
        this.view = v;

        view.getOpenItem().setOnAction(e -> openImage());
        view.getSaveItem().setOnAction(e -> saveImage());
        view.getInvertItem().setOnAction(e -> applyProcessor(new InvertProcessor()));
        view.getBlurItem().setOnAction(e -> applyProcessor(new BlurProcessor()));
        view.getSharpenItem().setOnAction(e -> applyProcessor(new SharpenProcessor()));
        view.getWindowItem().setOnAction(e -> applyProcessor(
                new WindowLevelProcessor(
                        (int) view.getLevelSlider().getValue(),
                        (int) view.getWindowSlider().getValue()
                )
        ));
        view.getResetItem().setOnAction(e -> resetImage());
        view.getGrayscaleItem().setOnAction(e -> applyProcessor(new GrayScaleProcessor()));

        view.getLevelSlider().valueProperty().addListener((obs, oldVal, newVal) -> applyWindowLevel());
        view.getWindowSlider().valueProperty().addListener((obs, oldVal, newVal) -> applyWindowLevel());
    }

    /** Opens an image from file and loads it into the model. */
    private void openImage() {
        Image fxImage = ImageFileHandler.openImageFile();
        if (fxImage == null) return;

        facade.loadNewImage(fxImage);
        updateView();
        view.setStatusText("Loaded new image");
    }

    /** Saves the current image to file if available. */
    private void saveImage() {
        if (!facade.hasImage()) {
            showError("Ingen bild att spara.");
            return;
        }

        boolean success = ImageFileHandler.saveImageFile(facade.getCurrentImage());
        if (success)
            view.setStatusText("Bild sparad");
        else
            showError("Kunde inte spara bilden.");
    }

    /**
     * Applies a given processor to the image if one is loaded.
     * @param processor processor to apply
     */
    private void applyProcessor(IPixelProcessor processor) {
        if (!facade.hasImage()) {
            showError("Ingen bild är inläst.");
            return;
        }
        facade.applyProcessor(processor);
        updateView();
        view.setStatusText("Applied: " + processor.getClass().getSimpleName());
    }

    /** Resets image to original if one is loaded. */
    private void resetImage() {
        if (!facade.hasImage()) {
            showError("Ingen bild är inläst.");
            return;
        }
        facade.resetImage();
        updateView();
        view.setStatusText("Återställd till originalbild");
    }

    /** Refreshes the view with current image and histogram. */
    private void updateView() {
        if (!facade.hasImage()) {
            view.showImage(null);
            view.updateHistogram(new int[256][3]);
            return;
        }
        view.showImage(facade.getCurrentImage());
        view.updateHistogram(facade.getHistogram());
    }

    /**
     * Shows an error popup and writes error to status bar.
     * @param msg message to show
     */
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
        view.setStatusText("Error: " + msg);
    }

    /** Applies window/level change when sliders move. */
    private void applyWindowLevel() {
        if (!facade.hasImage()) return;

        int level = (int) view.getLevelSlider().getValue();
        int window = (int) view.getWindowSlider().getValue();

        facade.applyProcessor(new WindowLevelProcessor(level, window));
        updateView();
        view.setStatusText("Window=" + window + " Level=" + level);
    }

}


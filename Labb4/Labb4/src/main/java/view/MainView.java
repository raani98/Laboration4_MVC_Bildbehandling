package view;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Slider;

/**
 * This class makes the main GUI for the image program.
 * It has menus, image view, histogram, sliders for window/level,
 * and a status bar with save button.
 * <p>
 * Only view code here, no image processing logic.
 * Controller can get components using getters.
 */
public class MainView {

    private final BorderPane root;
    private final ImageView imageView;
    private final HistogramView histogramView;

    private final Button saveButton;
    private final Label statusLabel;

    private final MenuItem openItem;
    private final MenuItem saveItem;
    private final MenuItem invertItem;
    private final MenuItem blurItem;
    private final MenuItem sharpenItem;
    private final MenuItem windowItem;
    private final MenuItem resetItem;
    private final MenuItem grayscaleItem;

    private final Slider windowSlider;
    private final Slider levelSlider;

    /**
     * Creates the GUI and adds all components to a BorderPane.
     * Builds menus, left panel (histogram + sliders),
     * image view and bottom status bar with save button.
     */
    public MainView() {
        root = new BorderPane();

        MenuBar menuBar = new MenuBar();

        Menu fileMenu = new Menu("File");
        openItem = new MenuItem("Open Image");
        saveItem = new MenuItem("Save Image");

        fileMenu.getItems().addAll(openItem, saveItem);

        Menu processMenu = new Menu("Process");
        invertItem = new MenuItem("Invert colors");
        blurItem = new MenuItem("Blur");
        sharpenItem = new MenuItem("Sharpen");
        windowItem = new MenuItem("Window/Level");
        resetItem = new MenuItem("Restore original");
        grayscaleItem = new MenuItem("Grayscale");
        processMenu.getItems().addAll(invertItem, grayscaleItem, blurItem, sharpenItem, windowItem, resetItem);

        Menu helpMenu = new Menu("Help");
        helpMenu.getItems().add(new MenuItem("About"));

        menuBar.getMenus().addAll(fileMenu, processMenu, helpMenu);
        root.setTop(menuBar);

        imageView = new ImageView();
        imageView.setPreserveRatio(true);
        ScrollPane imagePane = new ScrollPane(imageView);
        imagePane.setFitToWidth(true);
        imagePane.setFitToHeight(true);

        histogramView = new HistogramView();
        histogramView.setPrefHeight(300);

        windowSlider = new Slider(0, 255, 35);
        levelSlider = new Slider(0, 255, 75);

        VBox slidersBox = new VBox(5);
        slidersBox.setAlignment(Pos.CENTER);
        slidersBox.getChildren().addAll(
                new Label("Window"), windowSlider,
                new Label("Level"), levelSlider
        );

        VBox leftPanel = new VBox(10);
        leftPanel.getChildren().addAll(histogramView, slidersBox);
        leftPanel.setPrefWidth(300);
        leftPanel.setAlignment(Pos.CENTER);

        SplitPane splitPane = new SplitPane();
        splitPane.setDividerPositions(0.3);
        splitPane.getItems().addAll(leftPanel, imagePane);
        root.setCenter(splitPane);

        saveButton = new Button("Save Image");
        statusLabel = new Label("Ready");
        BorderPane bottomPane = new BorderPane();
        bottomPane.setLeft(saveButton);
        bottomPane.setCenter(statusLabel);
        root.setBottom(bottomPane);
    }

    /**
     * @return the main root panel for the scene
     */
    public BorderPane getRoot() {
        return root;
    }

    /**
     * @return menu item to open an image
     */
    public MenuItem getOpenItem() {
        return openItem;
    }

    /**
     * @return menu item to save an image
     */
    public MenuItem getSaveItem() {
        return saveItem;
    }

    /**
     * @return menu item to invert colors
     */
    public MenuItem getInvertItem() {
        return invertItem;
    }

    /**
     * @return menu item to blur the image
     */
    public MenuItem getBlurItem() {
        return blurItem;
    }

    /**
     * @return menu item to sharpen the image
     */
    public MenuItem getSharpenItem() {
        return sharpenItem;
    }

    /**
     * @return menu item for window/level process
     */
    public MenuItem getWindowItem() {
        return windowItem;
    }

    /**
     * @return menu item to restore original image
     */
    public MenuItem getResetItem() {
        return resetItem;
    }

    /**
     * @return menu item to convert image to grayscale
     */
    public MenuItem getGrayscaleItem() {
        return grayscaleItem;
    }

    /**
     * @return slider for Window value
     */
    public Slider getWindowSlider() {
        return windowSlider;
    }

    /**
     * @return slider for Level value
     */
    public Slider getLevelSlider() {
        return levelSlider;
    }

    /**
     * @return ImageView where image is shown
     */
    public ImageView getImageView() {
        return imageView;
    }

    /**
     * @return save button
     */
    public Button getSaveButton() {
        return saveButton;
    }

    /**
     * Update histogram view in GUI.
     *
     * @param histogramValues R,G,B counts from 0-255
     */
    public void updateHistogram(int[][] histogramValues) {
        histogramView.updateView(histogramValues);
    }

    /**
     * Shows a new image in the ImageView.
     *
     * @param img JavaFX Image to show
     */
    public void showImage(Image img) {
        imageView.setImage(img);
    }

    /**
     * Update text in the status bar at bottom.
     *
     * @param text text to show
     */
    public void setStatusText(String text) {
        statusLabel.setText(text);
    }
}

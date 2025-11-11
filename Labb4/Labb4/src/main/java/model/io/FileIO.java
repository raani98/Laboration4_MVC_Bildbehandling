package model.io;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.io.File;

public class FileIO {

    /**
     * ImageFileHandler is used to open and save images from/to disk.
     * It uses FileChooser and also converts between files and Image objects.
     */
    public class ImageFileHandler {

        /**
         * Opens an image file using a FileChooser and returns it as a JavaFX Image.
         * Returns null if the user cancels the dialog.
         */
        public static Image openImageFile() {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Öppna bild");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Image files", "*.png", "*.jpg", "*.bmp")
            );
            File file = chooser.showOpenDialog(null);
            if (file == null) return null;

            return new Image(file.toURI().toString());
        }

        /**
         * Saves a given JavaFX Image to a file using a FileChooser.
         * Returns true if the save was successful, false otherwise.
         */
        public static boolean saveImageFile(Image image) {
            try {
                FileChooser chooser = new FileChooser();
                chooser.setTitle("Spara bild som");
                chooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter("PNG-bilder", "*.png")
                );
                File file = chooser.showSaveDialog(null);
                if (file == null) return false;

                WritableImage writable = (WritableImage) image;
                ImageIO.write(SwingFXUtils.fromFXImage(writable, null), "png", file);
                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }
    }

}

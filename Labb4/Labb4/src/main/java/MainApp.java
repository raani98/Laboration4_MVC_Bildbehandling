package app;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import model.ImageFacade;
import view.MainView;
import controller.MainController;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {

        ImageFacade facade = new ImageFacade();
        MainView view = new MainView();
        MainController controller = new MainController(facade, view);


        primaryStage.setScene(new Scene(view.getRoot(), 900, 700));
        primaryStage.setTitle("Image Processor");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}

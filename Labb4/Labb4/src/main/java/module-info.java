module se.kth.vanessalm.labb4 {
    requires javafx.controls;
    requires javafx.fxml;

    requires javafx.swing;
    requires javafx.graphics;
    requires java.desktop;

    opens se.kth.vanessalm.labb4 to javafx.fxml;
    //exports se.kth.vanessalm.labb4;
    exports app;
}
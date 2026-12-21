module ma.wasla {
    requires javafx.controls;
    requires javafx.fxml;

    opens ma.wasla.ui to javafx.fxml;
    exports ma.wasla.ui;
}
module ma.wasla {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires io.github.cdimascio.dotenv.java;

    opens ma.wasla.ui to javafx.fxml;
    exports ma.wasla.ui;
}
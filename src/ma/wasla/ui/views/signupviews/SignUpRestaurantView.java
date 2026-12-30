package ma.wasla.ui.views.signupviews;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import ma.wasla.demo.ReadnWrite;
import ma.wasla.modele.Position;
import ma.wasla.modele.commande.Restaurant;
import ma.wasla.modele.utilisateurs.Restaurateur;
import ma.wasla.service.PlateformeWasla;
import ma.wasla.ui.App;

public class SignUpRestaurantView {

    private final App app;

    private TextField ownerNomField;
    private TextField ownerUsernameField;
    private TextField restaurantNomField;
    private TextField posXField;
    private TextField posYField;
    private PasswordField passwordField;
    private PasswordField confirmPasswordField;
    private Label messageLabel;

    PlateformeWasla platform;

    public SignUpRestaurantView(App app, PlateformeWasla platform) {
        this.app = app;
        this.platform = platform;
    }

    public Scene getSignupRestaurantScene() {
        Label title = new Label("Inscription Restaurant");
        title.setFont(Font.font(null, FontWeight.BOLD, 22));

        Label ownerSection = new Label("Informations du restaurateur");
        ownerSection.setFont(Font.font(null, FontWeight.BOLD, 14));

        ownerNomField = new TextField();
        ownerNomField.setPromptText("Nom complet du restaurateur");
        ownerNomField.setPrefWidth(220);

        ownerUsernameField = new TextField();
        ownerUsernameField.setPromptText("Username");
        ownerUsernameField.setPrefWidth(220);

        Label restaurantSection = new Label("Informations du restaurant");
        restaurantSection.setFont(Font.font(null, FontWeight.BOLD, 14));
        GridPane.setMargin(restaurantSection, new Insets(8, 0, 0, 0));

        restaurantNomField = new TextField();
        restaurantNomField.setPromptText("Nom du restaurant");
        restaurantNomField.setPrefWidth(220);

        posXField = new TextField();
        posXField.setPromptText("X");
        posXField.setPrefWidth(105);

        posYField = new TextField();
        posYField.setPromptText("Y");
        posYField.setPrefWidth(105);

        HBox positionBox = new HBox(10, posXField, posYField);

        passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");
        passwordField.setPrefWidth(220);

        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirmer le mot de passe");
        confirmPasswordField.setPrefWidth(220);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);

        form.add(ownerSection, 0, 0, 2, 1);

        form.add(new Label("Nom :"), 0, 1);
        form.add(ownerNomField, 1, 1);

        form.add(new Label("Username :"), 0, 2);
        form.add(ownerUsernameField, 1, 2);

        form.add(restaurantSection, 0, 3, 2, 1);

        form.add(new Label("Nom :"), 0, 4);
        form.add(restaurantNomField, 1, 4);

        form.add(new Label("Position :"), 0, 5);
        form.add(positionBox, 1, 5);

        form.add(new Label("Mot de passe :"), 0, 6);
        form.add(passwordField, 1, 6);

        form.add(new Label("Confirmer :"), 0, 7);
        form.add(confirmPasswordField, 1, 7);

        messageLabel = new Label();
        messageLabel.setTextFill(Color.RED);

        Button signupButton = new Button("S'inscrire");
        signupButton.setPrefWidth(120);
        signupButton.setOnAction(e -> handleSignup());

        Button backButton = new Button("Retour");
        backButton.setPrefWidth(90);
        backButton.setOnAction(e -> app.showSecondScene()); 

        HBox buttons = new HBox(12, backButton, signupButton);
        buttons.setAlignment(Pos.CENTER);

        VBox root = new VBox(18, title, form, messageLabel, buttons);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        return new Scene(root, 460, 530);
    }

    private void handleSignup() {
        messageLabel.setTextFill(Color.RED);

        String ownerNom = ownerNomField.getText().trim();
        String ownerUsername = ownerUsernameField.getText().trim();
        String restaurantNom = restaurantNomField.getText().trim();
        String xText = posXField.getText().trim();
        String yText = posYField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (ownerNom.isEmpty() || ownerUsername.isEmpty() || restaurantNom.isEmpty()
                || xText.isEmpty() || yText.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Veuillez remplir tous les champs.");
            return;
        }
        if (platform.usernameExiste(ownerUsername)) {
            messageLabel.setText("Ce username existe déjà.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            messageLabel.setText("Les mots de passe ne correspondent pas.");
            return;
        }

        try {
            double x = Double.parseDouble(xText);
            double y = Double.parseDouble(yText);

            Position position = new Position(x, y);
            Restaurateur owner = new Restaurateur(ownerNom, ownerUsername, password);
            Restaurant newRestaurant = new Restaurant(position, owner, restaurantNom);

            platform.ajouter(newRestaurant);
            ReadnWrite.write(platform);

            messageLabel.setTextFill(Color.GREEN);
            messageLabel.setText("Compte restaurant créé avec succès !");
            app.showLoginRestaurantScene();

        } catch (NumberFormatException ex) {
            messageLabel.setText("La position (X, Y) doit contenir des nombres valides.");
        }
    }
}
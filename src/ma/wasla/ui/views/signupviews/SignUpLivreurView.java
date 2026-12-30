package ma.wasla.ui.views.signupviews;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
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
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.modele.vehicules.Scooter;
import ma.wasla.modele.vehicules.Vehicule;
import ma.wasla.modele.vehicules.Velo;
import ma.wasla.modele.vehicules.Voiture;
import ma.wasla.service.PlateformeWasla;
import ma.wasla.ui.App;

public class SignUpLivreurView {

    private final App app;

    private TextField nomField;
    private TextField usernameField;
    private ComboBox<String> vehiculeComboBox;
    private TextField posXField;
    private TextField posYField;
    private PasswordField passwordField;
    private PasswordField confirmPasswordField;
    private Label messageLabel;

    PlateformeWasla plateform;

    public SignUpLivreurView(App app, PlateformeWasla plateform) {
        this.app = app;
        this.plateform = plateform;
    }

    public Scene getSignupLivreurScene() {
        Label title = new Label("Inscription Livreur");
        title.setFont(Font.font(null, FontWeight.BOLD, 22));

        nomField = new TextField();
        nomField.setPromptText("Nom complet");
        nomField.setPrefWidth(220);

        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setPrefWidth(220);

        vehiculeComboBox = new ComboBox<>();
        vehiculeComboBox.getItems().addAll("Vélo", "Scooter", "Voiture");
        vehiculeComboBox.setPromptText("Choisir un véhicule");
        vehiculeComboBox.setPrefWidth(220);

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

        form.add(new Label("Nom :"), 0, 0);
        form.add(nomField, 1, 0);

        form.add(new Label("Username :"), 0, 1);
        form.add(usernameField, 1, 1);

        form.add(new Label("Véhicule :"), 0, 2);
        form.add(vehiculeComboBox, 1, 2);

        form.add(new Label("Position :"), 0, 3);
        form.add(positionBox, 1, 3);

        form.add(new Label("Mot de passe :"), 0, 4);
        form.add(passwordField, 1, 4);

        form.add(new Label("Confirmer :"), 0, 5);
        form.add(confirmPasswordField, 1, 5);

        messageLabel = new Label();
        messageLabel.setTextFill(Color.RED);

        Button signupButton = new Button("S'inscrire");
        signupButton.setPrefWidth(120);
        signupButton.setOnAction(e -> handleSignup());

        Button backButton = new Button("Retour");
        backButton.setPrefWidth(90);
        backButton.setOnAction(e -> app.showSecondScene()); // Adaptez le nom si besoin

        HBox buttons = new HBox(12, backButton, signupButton);
        buttons.setAlignment(Pos.CENTER);

        VBox root = new VBox(18, title, form, messageLabel, buttons);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        return new Scene(root, 450, 460);
    }

    private void handleSignup() {
        messageLabel.setTextFill(Color.RED);

        String nom = nomField.getText().trim();
        String username = usernameField.getText().trim();
        String vehiculeType = vehiculeComboBox.getValue();
        String xText = posXField.getText().trim();
        String yText = posYField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (nom.isEmpty() || username.isEmpty() || vehiculeType == null
                || xText.isEmpty() || yText.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Veuillez remplir tous les champs.");
            return;
        }
        if (plateform.usernameExiste(username)) {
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

            Vehicule vehicule = createVehicule(vehiculeType);
            Position position = new Position(x, y);
            Livreur newLivreur = new Livreur(nom, username, vehicule, position, password);

            plateform.ajouter(newLivreur);
            ReadnWrite.write(plateform);

            messageLabel.setTextFill(Color.GREEN);
            messageLabel.setText("Compte livreur créé avec succès !");
            app.showLoginLivreurScene();

        } catch (NumberFormatException ex) {
            messageLabel.setText("La position (X, Y) doit contenir des nombres valides.");
        }
    }

    private Vehicule createVehicule(String type) {
        switch (type) {
            case "Vélo":
                return new Velo();
            case "Scooter":
                return new Scooter();
            case "Voiture":
                return new Voiture();
            default:
                throw new IllegalArgumentException("Type de véhicule invalide : " + type);
        }
    }
}
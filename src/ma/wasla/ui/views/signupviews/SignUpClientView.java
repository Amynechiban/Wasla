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
import ma.wasla.modele.commande.Plat;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.service.PlateformeWasla;
import ma.wasla.ui.App;

public class SignUpClientView {

    private final App app;

    private TextField nomField;
    private TextField usernameField;
    private TextField posXField;
    private TextField posYField;
    private PasswordField passwordField;
    private PasswordField confirmPasswordField;
    private Label messageLabel;
    PlateformeWasla plateform;

    public SignUpClientView(App app, PlateformeWasla plateform) {
        this.app = app;
        this.plateform = plateform;
    }

    public Scene getSignupClientScene() {
        Label title = new Label("Inscription Client");
        title.setFont(Font.font(null, FontWeight.BOLD, 22));

        nomField = new TextField();
        nomField.setPromptText("Nom complet");
        nomField.setPrefWidth(220);

        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setPrefWidth(220);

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

        form.add(new Label("Position :"), 0, 2);
        form.add(positionBox, 1, 2);

        form.add(new Label("Mot de passe :"), 0, 3);
        form.add(passwordField, 1, 3);

        form.add(new Label("Confirmer :"), 0, 4);
        form.add(confirmPasswordField, 1, 4);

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

        return new Scene(root, 450, 420);
    }

    private void handleSignup() {
        messageLabel.setTextFill(Color.RED);

        String nom = nomField.getText().trim();
        String username = usernameField.getText().trim();
        String xText = posXField.getText().trim();
        String yText = posYField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (nom.isEmpty() || username.isEmpty() || xText.isEmpty() || yText.isEmpty() || password.isEmpty()) {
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

            Position position = new Position(x, y);
            Client newClient = new Client(nom, username, position, password);
            plateform.ajouter(newClient);
            ReadnWrite.write(plateform);

            messageLabel.setTextFill(Color.GREEN);
            messageLabel.setText("Compte créé avec succès !");
            app.showLoginClientScene();

        } catch (NumberFormatException ex) {
            messageLabel.setText("La position (X, Y) doit contenir des nombres valides.");
        }
    }
}

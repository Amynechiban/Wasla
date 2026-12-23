package ma.wasla.ui.views.loginviews;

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
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import ma.wasla.ui.App;

public class LoginView {
    private final App app;
    private TextField userNameField;
    private PasswordField passwordField;

    public LoginView(App app) {
        this.app = app;

    }

    public Scene getLoginScene(String role) {
        Label title = new Label(String.format("Connexion %s", role));
        title.setFont(Font.font(null, FontWeight.BOLD, 22));

        userNameField = new TextField();
        userNameField.setPromptText("Username");
        userNameField.setPrefWidth(220);

        passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");
        passwordField.setPrefWidth(220);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);

        form.add(new Label("Username :"), 0, 0);
        form.add(userNameField, 1, 0);

        form.add(new Label("Mot de passe :"), 0, 1);
        form.add(passwordField, 1, 1);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #c0392b;");

        Button retourBtn = new Button("Retour");
        Button loginBtn = new Button("Se connecter");
        loginBtn.setDefaultButton(true); // permet de valider avec la touche Entrée

        HBox buttons = new HBox(15, retourBtn, loginBtn);
        buttons.setAlignment(Pos.CENTER);

        retourBtn.setOnAction(e -> app.showSecondScene());

        loginBtn.setOnAction(e -> {
            String username = userNameField.getText().trim();
            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setStyle("-fx-text-fill: #c0392b;");
                messageLabel.setText("Veuillez remplir tous les champs.");
                return;
            }

            // TODO : appeler ta vraie méthode de connexion dans `plateforme` ou `Identification`
            // Exemple (avec import ma.wasla.modele.utilisateurs.Client;) :
            // Client client = plateforme.chercherClient(username, password);
            // if (client != null) {
            //     app.showClientDashboard(client);
            // } else {
            //     messageLabel.setStyle("-fx-text-fill: #c0392b;");
            //     messageLabel.setText("Username ou mot de passe incorrect.");
            //     passwordField.clear();
            // }

            messageLabel.setStyle("-fx-text-fill: #27ae60;");
            messageLabel.setText("Connexion envoyée pour : " + username);
        });

        VBox root = new VBox(18, title, form, messageLabel, buttons);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);

        return new Scene(root, 400, 260);
    }

    public String getUserName(){
        return this.userNameField.getText();
    }
    public String getPassword(){
        return this.passwordField.getText();
    }
}

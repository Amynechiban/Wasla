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
import ma.wasla.modele.commande.Restaurant;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.ui.App;
import ma.wasla.demo.ReadnWrite;

import ma.wasla.service.PlateformeWasla;
import ma.wasla.ui.MenuConsole;

public class LoginView {
    private final App app;
    private TextField userNameField;
    private PasswordField passwordField;
    private String role;
    PlateformeWasla plateforme;
    public LoginView(App app, String role, PlateformeWasla plateforme) {
        this.app = app;
        this.role = role;
        this.plateforme = plateforme;


    }

    public Scene getLoginScene() {
        Label title = new Label(String.format("Connexion %s", this.role));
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

            switch (role){
                case "Client":
                    Client client = plateforme.trouverClient(username, password);
                    if (client == null){
                        messageLabel.setStyle("-fx-text-fill: #c0392b;");
                        messageLabel.setText("Utilisateur ou mot de passe incorrect");
                        return;
                    }
                    else {
                        app.getStage().close();
                        new Thread(() -> {
                            new MenuConsole().sessionClient(client, plateforme);
                            ReadnWrite.write(plateforme);
                        }).start();
                        return;
                    }
                case "Restaurant":
                    Restaurant restaurant = plateforme.trouverRestaurant(username, password);
                    if (restaurant == null){
                        messageLabel.setStyle("-fx-text-fill: #c0392b;");
                        messageLabel.setText("Utilisateur ou mot de passe incorrect");
                        return;
                    }
                    else {
                        app.getStage().close();
                        new Thread(() -> {
                            new MenuConsole().sessionRestaurant(restaurant, plateforme);
                            ReadnWrite.write(plateforme);
                        }).start();
                        return;
                    }
                case "Livreur":
                    Livreur livreur = plateforme.trouverLivreur(username, password);
                    if (livreur == null){
                        messageLabel.setStyle("-fx-text-fill: #c0392b;");
                        messageLabel.setText("Utilisateur ou mot de passe incorrect");
                        return;
                    }
                    else {
                        app.getStage().close();
                        new Thread(() -> {
                            new MenuConsole().sessionLivreur(livreur, plateforme);
                            ReadnWrite.write(plateforme);
                        }).start();
                        return;
                    }
            }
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

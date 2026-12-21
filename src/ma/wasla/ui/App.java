package ma.wasla.ui;




import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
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
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Wasla");
        stage.setScene(firstScene(stage));
        stage.setHeight(280);
        stage.setWidth(420);
        stage.show();
    }

    private Scene buildLoginScene() {
        

        Label Username = new Label("Email :");
        TextField usernameField = new TextField();
        usernameField.setPromptText("exemple@wasla.ma");

        Label passwordLabel = new Label("Mot de passe :");
        PasswordField passwordField = new PasswordField();

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #c0392b;");

        Button loginBtn = new Button("Se connecter");
        Button signupBtn = new Button("Créer un compte");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);
        form.add(Username, 0, 0);
        form.add(usernameField, 1, 0);
        form.add(passwordLabel, 0, 1);
        form.add(passwordField, 1, 1);

        HBox buttons = new HBox(10, signupBtn, loginBtn);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        form.add(buttons, 1, 2);

        loginBtn.setOnAction(e -> {
            String email = usernameField.getText().trim();
            String password = passwordField.getText();
            if (email.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Veuillez remplir tous les champs.");
                return;
            }
            // Connect your PlateformeWasla / Identification login logic here
            
        });

        signupBtn.setOnAction(e -> {
            // Switch to a buildSignupScene(stage) method when you create it
            messageLabel.setStyle("-fx-text-fill: #2c3e50;");
            messageLabel.setText("Écran d'inscription à brancher ici.");
        });

        VBox root = new VBox(15, form, messageLabel);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);

        return new Scene(root);
    }

    
    private Scene firstScene(Stage stage){
        Label title = new Label("Bienvenue chez Wasla");
        title.setFont(Font.font(null, FontWeight.BOLD, 22));

        Button clientbtn = new Button("1-Client");
        Button restaurateurbtn = new Button("2-Restaurateur");
        Button livreurbtn = new Button("3-Livreur");

        VBox vbox = new VBox(10, title ,clientbtn, restaurateurbtn, livreurbtn );
        vbox.setAlignment(Pos.CENTER);
        
        clientbtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override 
            public void handle(ActionEvent e){
                stage.setScene(buildLoginScene());
            }
        });
        restaurateurbtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override 
            public void handle(ActionEvent e){
                stage.setScene(buildLoginScene());
            }
        });
        livreurbtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override 
            public void handle(ActionEvent e){
                stage.setScene(buildLoginScene());
            }
        });



        return new Scene(vbox);


    }

    public static void main(String[] args) {
        launch(args);
    }
}



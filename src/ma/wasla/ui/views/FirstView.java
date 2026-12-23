package ma.wasla.ui.views;




import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import ma.wasla.ui.App;

public class FirstView{
    private App app;

    public FirstView(App app){
        this.app = app;
    }

    public  Scene getFirstScene(){
        Label title = new Label("Bienvenue chez Wasla");
        title.setFont(Font.font(null, FontWeight.BOLD, 22));

        Button login = new Button("Login");
        Button signup = new Button("Sign Up");

        login.setOnAction(new EventHandler<ActionEvent>() {
            @Override 
            public void handle(ActionEvent e){
                app.setAction("login");
               app.showSecondScene();
            }
        });
        signup.setOnAction(new EventHandler<ActionEvent>() {
            @Override 
            public void handle(ActionEvent e){
                app.setAction("signup");
                app.showSecondScene();
            }
        });
        
        HBox buttons = new HBox(20, login, signup);
        buttons.setAlignment(Pos.CENTER);

        VBox root = new VBox(10, title, buttons);
        root.setAlignment(Pos.CENTER);

        return new Scene(root);
        
    }
}
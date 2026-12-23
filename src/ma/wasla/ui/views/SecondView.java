package ma.wasla.ui.views;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import ma.wasla.ui.App;

public class SecondView {
    private App app ;

    public SecondView(App app){
        this.app = app;
    }


    public Scene getSecondScene(){
        Label title = new Label("Bienvenue chez Wasla");
        Label session = new Label("");
       
        if(app.getAction().equals("login")){
            session.setText("Login");
        }
        else{session.setText("SignUp");}

        title.setFont(Font.font(null, FontWeight.BOLD, 22));
        session.setFont(Font.font(null, FontWeight.BOLD, 20));

        Button clientbtn = new Button("1-Client");
        Button restaurateurbtn = new Button("2-Restaurant");
        Button livreurbtn = new Button("3-Livreur");

        Button backbutton = new Button("Retour");

        VBox vbox = new VBox(10, title, session, clientbtn, restaurateurbtn, livreurbtn);
        vbox.setAlignment(Pos.CENTER);

        BorderPane root = new BorderPane();
        root.setCenter(vbox);
        root.setBottom(backbutton);
        root.setPadding(new Insets(30));
        BorderPane.setAlignment(backbutton, Pos.CENTER_RIGHT);
        
        clientbtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override 
            public void handle(ActionEvent e){
                if (app.getAction().equals("login")){
                app.showLoginClientScene();
            }
                else{ app.showSignUpClientScene();}
        }
        });
        restaurateurbtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override 
            public void handle(ActionEvent e){
                if (app.getAction().equals("login")){
                app.showLoginRestaurantScene();
            } else{app.showSignUpRestaurantScene();}}
        });
        livreurbtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override 
            public void handle(ActionEvent e){
                if (app.getAction().equals("login")){
                app.showLoginLivreurScene();
            }   else{app.showSignUpLivreurScene();}}
                
        });

        backbutton.setOnAction(e -> {
            app.showFirstScene();
        });

        return new Scene(root);
    }
}

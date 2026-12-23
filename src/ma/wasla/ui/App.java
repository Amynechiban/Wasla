package ma.wasla.ui;

import javafx.application.Application;
import javafx.stage.Stage;
import ma.wasla.service.PlateformeWasla;
import ma.wasla.ui.views.FirstView;
import ma.wasla.ui.views.SecondView;
import ma.wasla.ui.views.loginviews.LoginView;
import ma.wasla.ui.views.signupviews.SignUpClientView;
import ma.wasla.ui.views.signupviews.SignUpLivreurView;
import ma.wasla.ui.views.signupviews.SignUpRestaurantView;

public class App extends Application {
    private Stage stage;
    private PlateformeWasla platforme ;
    private String action;
    

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Wasla");
        stage.setHeight(480);
        stage.setWidth(520);
        showFirstScene();
        stage.show();
    }

    public void showFirstScene(){
        FirstView firstscene = new FirstView(this);
        stage.setScene(firstscene.getFirstScene());
    }
    
    public void showSecondScene(){
        SecondView secondScene = new SecondView(this);
        stage.setScene(secondScene.getSecondScene());
    }
    
    public void showLoginClientScene(){
        LoginView loginClientView = new LoginView(this);
        stage.setScene(loginClientView.getLoginScene("Client"));
    }
    public void showLoginRestaurantScene(){
        LoginView loginClientView = new LoginView(this);
        stage.setScene(loginClientView.getLoginScene("Restaurant"));
    }
    public void showLoginLivreurScene(){
        LoginView loginClientView = new LoginView(this);
        stage.setScene(loginClientView.getLoginScene("Livreur"));
    }
    public void showSignUpClientScene(){
        SignUpClientView signUpClientView = new SignUpClientView(this);
        stage.setScene(signUpClientView.getSignupClientScene());
    }
    public void showSignUpLivreurScene(){
        SignUpLivreurView signUpLivreurView = new SignUpLivreurView(this);
        stage.setScene(signUpLivreurView.getSignupLivreurScene());
    }
    public void showSignUpRestaurantScene(){
        SignUpRestaurantView signUpRestaurantView = new SignUpRestaurantView(this);
        stage.setScene(signUpRestaurantView.getSignupRestaurantScene());
    }

    public void setAction(String action){
        this.action= action;
    }
    public Stage getStage(){
        return this.stage;
    }
    public String getAction(){
        return this.action;
    }
    

    public static void main(String[] args) {
        launch(args);
    }
}



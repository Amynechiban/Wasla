package ma.wasla.ui;

import javafx.application.Application;
import javafx.stage.Stage;
import ma.wasla.modele.Position;
import ma.wasla.modele.commande.Plat;
import ma.wasla.modele.commande.Restaurant;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.modele.utilisateurs.Restaurateur;
import ma.wasla.modele.vehicules.Scooter;
import ma.wasla.modele.vehicules.Velo;
import ma.wasla.modele.vehicules.Voiture;
import ma.wasla.service.PlateformeWasla;
import ma.wasla.ui.views.FirstView;
import ma.wasla.ui.views.SecondView;
import ma.wasla.ui.views.loginviews.LoginView;
import ma.wasla.ui.views.signupviews.SignUpClientView;
import ma.wasla.ui.views.signupviews.SignUpLivreurView;
import ma.wasla.ui.views.signupviews.SignUpRestaurantView;
import ma.wasla.Main;
import ma.wasla.service.PlateformeWasla;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class App extends Application {
    private Stage stage;
    private PlateformeWasla platforme = read();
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
        LoginView loginClientView = new LoginView(this, "Client", platforme);
        stage.setScene(loginClientView.getLoginScene());
    }
    public void showLoginRestaurantScene(){
        LoginView loginClientView = new LoginView(this,"Restaurant", platforme);
        stage.setScene(loginClientView.getLoginScene());
    }
    public void showLoginLivreurScene(){
        LoginView loginClientView = new LoginView(this,"Livreur", platforme);
        stage.setScene(loginClientView.getLoginScene());
    }
    public void showSignUpClientScene(){
        SignUpClientView signUpClientView = new SignUpClientView(this, platforme);
        stage.setScene(signUpClientView.getSignupClientScene());
    }
    public void showSignUpLivreurScene(){
        SignUpLivreurView signUpLivreurView = new SignUpLivreurView(this, platforme);
        stage.setScene(signUpLivreurView.getSignupLivreurScene());
    }
    public void showSignUpRestaurantScene(){
        SignUpRestaurantView signUpRestaurantView = new SignUpRestaurantView(this, platforme);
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

    public static void write(PlateformeWasla app) {
        File file = new File("wasla.saae");
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(app);
        } catch (IOException e) {
            IO.println("Erreur de sauvegarde : " + e.getMessage());
        }
    }


    static PlateformeWasla donneesDemo() {
        Restaurateur hassan = new Restaurateur("Hassan", "hassan", "hassan123");
        Restaurateur leila = new Restaurateur("Leila", "leila", "leila123");
        Restaurant darTajine = new Restaurant(new Position(2, 3), hassan, "Dar Tajine");
        Restaurant pizzaMedina = new Restaurant(new Position(8, 1), leila, "Pizza Medina");

        darTajine.ajouterPlat(new Plat(60, "Tajine poulet", 1.2, darTajine));
        darTajine.ajouterPlat(new Plat(75, "Couscous royal", 1.5, darTajine));
        darTajine.ajouterPlat(new Plat(15, "Harira", darTajine));
        pizzaMedina.ajouterPlat(new Plat(55, "Pizza margherita", 0.8, pizzaMedina));
        pizzaMedina.ajouterPlat(new Plat(70, "Pizza 4 fromages", 0.9, pizzaMedina));

        List<Client> clients = new ArrayList<>();
        clients.add(new Client("Amine", "amine", new Position(0, 0), "amine123"));
        clients.add(new Client("Sara", "sara", new Position(5, 5), "sara123"));

        List<Restaurant> restaurants = new ArrayList<>();
        restaurants.add(darTajine);
        restaurants.add(pizzaMedina);

        List<Livreur> livreurs = new ArrayList<>();
        livreurs.add(new Livreur("Youssef", "youssef", new Velo(), new Position(1, 1), "youssef123"));
        livreurs.add(new Livreur("Karim", "karim", new Scooter(), new Position(4, 2), "karim123"));
        livreurs.add(new Livreur("Omar", "omar", new Voiture(), new Position(6, 6), "omar123"));
        return new PlateformeWasla(clients, restaurants, livreurs);
    }
    static PlateformeWasla read() {
        File file = new File("wasla.saae");
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            PlateformeWasla app = (PlateformeWasla) in.readObject();
            app.reprendreCompteurs();
            return app;
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            IO.println("Fichier wasla.saae absent ou illisible : donnees de demo.");
            return donneesDemo();
        }
    }

    

    public static void main(String[] args) {
        launch(args);
    }
}



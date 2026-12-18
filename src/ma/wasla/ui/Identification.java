package ma.wasla.ui;
import ma.wasla.service.PlateformeWasla;
import ma.wasla.modele.Position;
import ma.wasla.modele.commande.Restaurant;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.modele.utilisateurs.Restaurateur;
import ma.wasla.modele.vehicules.Scooter;
import ma.wasla.modele.vehicules.Vehicule;
import ma.wasla.modele.vehicules.Velo;
import ma.wasla.modele.vehicules.Voiture;

import java.util.Scanner;
public class Identification {
    PlateformeWasla app;

    public Identification(PlateformeWasla app){
        this.app = app;
    }

    private String lireUsername(){
        while (true){
            String username = MenuConsole.lireTexte("Entrez votre nom d'utilisateur : ");
            if (!app.usernameExiste(username)) return username;
            IO.println("Ce nom d'utilisateur existe deja");
        }
    }

    private Position lirePosition(){
        double x = MenuConsole.lireDouble("Coordonnee X : ");
        double y = MenuConsole.lireDouble("Coordonnee Y : ");
        return new Position(x, y);
    }
    public  void creerClient(){
        String nomClient = MenuConsole.lireTexte("Entrez votre nom : ");
        String username = lireUsername();
        Position position = lirePosition();
        Client client = new Client(nomClient, username,position);
        app.ajouter(client);
    }
    public void creerRestaurant(){
        String nomRestaurant = MenuConsole.lireTexte("Entrer le nom de restaurant: ");
        String nomRestaurateur = MenuConsole.lireTexte("Entrer le nom du restaurateur: ");
        String username = lireUsername();

        Restaurateur restaurateur = new Restaurateur(nomRestaurateur, username);
        Position position = lirePosition();
        Restaurant restaurant = new Restaurant(position, restaurateur, nomRestaurant);
        app.ajouter(restaurant);
    }
    public void creerLivreur(){
        String nomLivreur = MenuConsole.lireTexte("Entrez votre nom : ");
        String username = lireUsername();
        Position position = lirePosition();
        Vehicule vehicule = new Velo();

        System.out.println("Veuiller choisir un Vehicule");
        System.out.print("""

                1- Voiture
                2- Scooter
                3- Velo

                """);
        int choix = MenuConsole.lireEntier(1, 3);
        if (choix == 1){
            vehicule = new Voiture();
        }
        if (choix == 2){
            vehicule = new Scooter();
        }
        if (choix == 3){
            vehicule = new Velo();
        }
        Livreur livreur = new Livreur(nomLivreur, username,vehicule, position);
        app.ajouter(livreur);
    }

    public void loginClient(){
        String nomClient = sc.nextLine();
        String password = sc.nextLine();
        
    }
}

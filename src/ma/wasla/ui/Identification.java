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
    static final Scanner sc = new Scanner(System.in);

    public Identification(PlateformeWasla app){
        this.app = app;
    }
    public void creerClient(){
        String nomClient = sc.nextLine();
        String p = sc.nextLine();
        String[] coordonnees = p.split("");
        Position position = new Position(Double.parseDouble(coordonnees[0]),Double.parseDouble(coordonnees[1]));
        Client client = new Client(nomClient, position);
        app.ajouter(client);
    }
    public void creerRestaurant(){
        String nomRestaurant = sc.nextLine();
        String nomRestaurateur = sc.nextLine();
        Restaurateur restaurateur = new Restaurateur(nomRestaurateur);
        String p = sc.nextLine();
        String[] coordonnees = p.split("");
        Position position = new Position(Double.parseDouble(coordonnees[0]),Double.parseDouble(coordonnees[1]));
        Restaurant restaurant = new Restaurant(position, restaurateur, nomRestaurant);
        app.ajouter(restaurant);
    }
    public void creerLivreur(){
        String nomLivreur = sc.nextLine();
        String p = sc.nextLine();
        String[] coordonnees = p.split("");
        Position position = new Position(Double.parseDouble(coordonnees[0]),Double.parseDouble(coordonnees[1]));
        Vehicule vehicule = new Velo();
        System.out.println("Veuiller choisir un Vehicule");
        System.out.print("""

                1- Voiture
                2- Scooter
                3- Velo

                """);
        int choix = sc.nextInt();
        if (choix == 1){
            vehicule = new Voiture();
        }
        if (choix == 2){
            vehicule = new Scooter();
        }
        if (choix == 3){
            vehicule = new Velo();
        }
        Livreur livreur = new Livreur(nomLivreur, vehicule, position);
        app.ajouter(livreur);
    }

    public void loginClient(){
        String nomClient = sc.nextLine();
        String password = sc.nextLine();
        
    }
}

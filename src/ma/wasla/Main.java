package ma.wasla;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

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
import ma.wasla.ui.Identification;
import ma.wasla.ui.MenuConsole;

public class Main {

    public static void main(String[] args) {
       // write(donneesDemo());


        PlateformeWasla app = read();

        int choix;

        IO.println("-----Bienvenu chez Wasla-----");
        IO.println("-----Connectez vous en tant que-----");
        do {
            System.out.print("""
                1- Login
                2- Signup
                0- Quitter
                """);
            IO.print(':');
            choix = MenuConsole.lireEntier(0,2);
            switch (choix){
                case 0:break;
                case 1:
                    System.out.print("""
                1- Client
                2- Restaurateur
                3- Livreur
                0- Quitter
                """);
                    IO.print(':');
                    int role = MenuConsole.lireEntier(0,3);
                    if (role == 0) break;
                    String username = MenuConsole.lireTexte("Nom d'utilisateur : ");
                    String password = MenuConsole.lireTexte("Entrer votre mot de passe : ");
                    switch (role){
                        case 1:
                            Client client = app.trouverClient(username, password);
                            if (client == null) IO.println("Utilisateur ou mot de passe incorrect");
                            else new MenuConsole().sessionClient(client, app);
                            break;
                        case 2:
                            Restaurant restaurant = app.trouverRestaurant(username, password);
                            if (restaurant == null) IO.println("Utilisateur ou mot de passe incorrect");
                            else new MenuConsole().sessionRestaurant(restaurant, app);
                            break;
                        case 3:
                            Livreur livreur = app.trouverLivreur(username, password);
                            if (livreur == null) IO.println("Utilisateur ou mot de passe incorrect");
                            else new MenuConsole().sessionLivreur(livreur, app);
                            break;
                    }
                    break;
                case 2:
                    Identification identification = new Identification(app);
                    System.out.print("""
                1- Client
                2- Restaurateur
                3- Livreur
                0- Quitter
                """);
                    IO.print(':');
                    int RoleSignup = MenuConsole.lireEntier(0,3);
                    switch (RoleSignup){
                        case 0:break;
                        case 1:
                            Client client = identification.creerClient();
                            new MenuConsole().sessionClient(client, app);
                            break;
                        case 2:
                            Restaurant restaurant = identification.creerRestaurant();
                            new MenuConsole().sessionRestaurant(restaurant, app);
                            break;
                        case 3:
                            Livreur livreur = identification.creerLivreur();
                            new MenuConsole().sessionLivreur(livreur, app);
                            break;
                    }

            }

        }while(choix != 0);

        write(app);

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

    static void write(PlateformeWasla app) {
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
}

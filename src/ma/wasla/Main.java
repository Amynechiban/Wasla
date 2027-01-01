package ma.wasla;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

import ma.wasla.exceptions.BaseDeDonneeException;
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

import static ma.wasla.demo.ReadnWrite.read;
import static ma.wasla.demo.ReadnWrite.write;

public class Main {

    public static void main(String[] args) {
        try {
            //write(donneesDemo());
            PlateformeWasla app = read();
            app.enregistrerComptes();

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
                        write(app);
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
                                write(app);
                                new MenuConsole().sessionClient(client, app);
                                break;
                            case 2:
                                Restaurant restaurant = identification.creerRestaurant();
                                write(app);
                                new MenuConsole().sessionRestaurant(restaurant, app);
                                break;
                            case 3:
                                Livreur livreur = identification.creerLivreur();
                                write(app);
                                new MenuConsole().sessionLivreur(livreur, app);
                                break;
                        }
                        write(app);

                }

            }while(choix != 0);

            write(app);

        }catch (BaseDeDonneeException e) {
            IO.println(e.getMessage());
        }

    }

}

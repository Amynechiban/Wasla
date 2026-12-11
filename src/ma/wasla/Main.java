package ma.wasla;

import ma.wasla.modele.Position;
import ma.wasla.modele.commande.Commande;
import ma.wasla.modele.commande.Panier;
import ma.wasla.modele.commande.Plat;
import ma.wasla.modele.commande.Restaurant;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.modele.utilisateurs.Restaurateur;
import ma.wasla.modele.vehicules.Scooter;
import ma.wasla.modele.vehicules.Velo;
import ma.wasla.modele.vehicules.Voiture;
import ma.wasla.service.PlateformeWasla;
import ma.wasla.ui.MenuConsole;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        PlateformeWasla app = read();

        Client client = app.getClients().getFirst();
        Restaurant restaurant = app.getRestaurants().getFirst();
        Livreur livreur = app.getLivreurs().getFirst();

        IO.println(restaurant.getMenu());
        String role = "Restaurant";

        if (role.equals("Client")){
            new MenuConsole().sessionClient(client, app);
        }
        if (role.equals("Restaurant")){
            new MenuConsole().sessionRestaurant(restaurant, app);
        }

        //write(app);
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
        return null;
    }
}

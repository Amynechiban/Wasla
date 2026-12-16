package ma.wasla;

import java.io.*;
import java.util.Scanner;
import ma.wasla.modele.commande.Commande;
import ma.wasla.modele.commande.Restaurant;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.service.PlateformeWasla;
import ma.wasla.ui.MenuConsole;

public class Main {

    public static void main(String[] args) {
        PlateformeWasla app = read();

        Client client = app.getClients().getFirst();
        Restaurant restaurant = app.getRestaurants().getFirst();
        Livreur livreur = app.getLivreurs().getFirst();
        System.out.print("""
                1- Client
                2- Restaurateur
                3- Livreur
                0- Quitter
                """);
        Scanner sc = new Scanner(System.in);

        int role = sc.nextInt();
        
        if (role == 1){
            
            new MenuConsole().sessionClient(client, app);
        }
        if (role == 2){
            new MenuConsole().sessionRestaurant(restaurant, app);
        }
        if (role == 3){
            new MenuConsole().sessionLivreur(livreur, app);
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

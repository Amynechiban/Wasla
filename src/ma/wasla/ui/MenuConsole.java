package ma.wasla.ui;

import ma.wasla.PlatformeWasla;
import ma.wasla.exceptions.WaslaException;
import ma.wasla.modele.Position;
import ma.wasla.modele.commande.Commande;
import ma.wasla.modele.commande.Plat;
import ma.wasla.modele.commande.Restaurant;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.modele.utilisateurs.Restaurateur;
import ma.wasla.modele.vehicules.Scooter;
import ma.wasla.tarifications.StrategieTarification;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MenuConsole {

    void main() throws IOException, ClassNotFoundException {
        PlatformeWasla app = read();

        Client client = app.clients.getFirst();
        Restaurant restaurant = app.restaurants.getFirst();
        Livreur livreur = app.livreurs.getFirst();

        String role = "";
        IO.println(client);
        IO.println(restaurant);
        if (role.equals("Client")){
            //sessionClient(client);
        }

    }
    void listPlat(){

    }

    void menuClient(){
        IO.println("""
                1- Commander
                2- Voir mes commande
                3- Annuler commande
                0- Quitter
                """);
    }
    void sessionClient(Client client){
        Scanner sc = new Scanner(System.in);
        int choix;
        do {
            menuClient();
            choix = sc.nextInt();
            switch (choix){
                case 1:

                case 2:
                case 3:
            }


        }while(choix != 0);
    }

    PlatformeWasla read() throws IOException, ClassNotFoundException {
        File file = new File("wasla.saae");
        ObjectInputStream in = new ObjectInputStream(new FileInputStream(file));

        PlatformeWasla app = (PlatformeWasla) in.readObject();
        in.close();

        return app;
    }

    void write() throws IOException, ClassNotFoundException{
        Client client = new Client("Salah Eddine", new Position(0,0));
        Livreur livreur = new Livreur("Livreur1", new Scooter(), new Position(100,-300));
        Restaurateur restaurateur = new Restaurateur("Restaurateur1");

        Restaurant restaurant = new Restaurant(new Position(500,-700), restaurateur);
        Plat plat = new Plat(25,"Pizza", restaurant);

        restaurant.addPlat(plat);


        List<Client> clients = new ArrayList<>();
        List<Restaurant> restaurants= new ArrayList<>();
        List<Livreur> livreurs = new ArrayList<>();

        clients.add(client);
        livreurs.add(livreur);
        restaurants.add(restaurant);

        PlatformeWasla app = new PlatformeWasla(clients,restaurants,livreurs);

        File file = new File("wasla.saae");
        ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file));
        out.writeObject(app);
        out.close();
    }



}

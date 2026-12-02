package ma.wasla;


import ma.wasla.modele.commande.Commande;
import ma.wasla.modele.commande.Panier;
import ma.wasla.modele.commande.Restaurant;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.tarifications.StrategieTarification;
import ma.wasla.tarifications.TarifStandard;

import java.util.ArrayList;
import java.util.List;

public class PlatformeWasla{
    List<Client> clients = new ArrayList<>();
    List<Restaurant> restaurants = new ArrayList<>();
    List<Livreur> livreurs = new ArrayList<>();
    List<Commande> commandes = new ArrayList<>();
    StrategieTarification tarifActif = new TarifStandard();

    public void ajouter(Client client){
        clients.add(client);
    }
    public void ajouter(Restaurant restaurant){
        restaurants.add(restaurant);
    }
    public void ajouter(Livreur livreur){
        livreurs.add(livreur);
    }

    public Commande creerCommande(Client client, Panier panier){

    }



}

package ma.wasla;


import ma.wasla.exceptions.LivreurIndisponibleException;
import ma.wasla.exceptions.TransitionEtatInvalideException;
import ma.wasla.modele.EtatCommande;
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
        Commande commande = new Commande(panier,client,tarifActif);
        commandes.add(commande);
        return commande;
    }

    public void marquerPrete(Commande commande){
        commande.changerEtat(EtatCommande.EN_LIVRAISON);
        this.trouverLivreur(commande);
    }

    private void trouverLivreur(Commande commande){
        for(Livreur livreur: livreurs){
            if (livreur.peutTransporter(commande.))
        }
    }



}

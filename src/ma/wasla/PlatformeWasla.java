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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PlatformeWasla implements Serializable {
    private static final long serialVersionUID = 1L;

    public List<Client> clients;
    public List<Restaurant> restaurants;
    public List<Livreur> livreurs;
    public List<Commande> commandes;
    public StrategieTarification tarifActif = new TarifStandard();

    public PlatformeWasla(
            List<Client> clients,
            List<Restaurant> restaurants,
            List<Livreur> livreurs
    ){
        this.clients = clients;
        this.restaurants = restaurants;
        this.livreurs = livreurs;
    }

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

    private Livreur trouverLivreur(Commande commande) throws LivreurIndisponibleException{
        List<Livreur> candidats = new ArrayList<>();
        for(Livreur livreur: livreurs){
            if (livreur.peutTransporter(commande.panier.poidsTotal())){
                candidats.add(livreur);
            }
        }
        Livreur lePlusProche = candidats.getFirst();
        for (Livreur candidat: candidats){
            if (candidat.getPosition().distanceVers(commande.getRestaurant().getPosition())
                    < lePlusProche.getPosition().distanceVers(commande.getRestaurant().getPosition())
            ){
              lePlusProche = candidat;
            }
        }
        if (candidats.isEmpty()) throw new LivreurIndisponibleException(String.valueOf(commande.getId()));
        return lePlusProche;

    }
    public void setTarifActif(StrategieTarification s){
        this.tarifActif = s;
    }





}

package ma.wasla.service;


import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.wasla.db.CompteDAO;
import ma.wasla.exceptions.LivreurIndisponibleException;
import ma.wasla.exceptions.TransitionEtatInvalideException;
import ma.wasla.modele.commande.Commande;
import ma.wasla.modele.commande.Panier;
import ma.wasla.modele.commande.Restaurant;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.modele.utilisateurs.Utilisateur;
import ma.wasla.tarifications.StrategieTarification;
import ma.wasla.tarifications.TarifStandard;

public class PlateformeWasla implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Client> clients;
    private List<Restaurant> restaurants;
    private List<Livreur> livreurs;
    private List<Commande> commandes;
    private StrategieTarification tarifActif = new TarifStandard();

    public PlateformeWasla(
            List<Client> clients,
            List<Restaurant> restaurants,
            List<Livreur> livreurs
    ){
        this.clients = clients;
        this.restaurants = restaurants;
        this.livreurs = livreurs;
        commandes = new ArrayList<>();
    }

    public void ajouter(Client client){
        clients.add(client);
        enregistrerCompte(client);
    }
    public void ajouter(Livreur livreur){
        livreurs.add(livreur);
        enregistrerCompte(livreur);
    }
    public void ajouter(Restaurant restaurant){
        restaurants.add(restaurant);
        enregistrerCompte(restaurant.getOwner());
    }

    private void enregistrerCompte(Utilisateur u){
        CompteDAO.ajouterCompte(u.getUsername(), u.getPassword(), u.getRole(), u.getNom());
    }

    public Commande creerCommande(Client client, Panier panier){
        Commande commande = new Commande(panier,client,tarifActif);
        commandes.add(commande);
        return commande;
    }

    public void marquerPrete(Commande commande) throws TransitionEtatInvalideException{
        commande.marquerPrete();
    }

    public void prendreCommande(Livreur livreur, Commande commande) throws LivreurIndisponibleException, TransitionEtatInvalideException{
        if (!livreur.peutTransporter(commande)){
            throw new LivreurIndisponibleException(String.valueOf(commande.getId()));
        }
        commande.demarrerLivraison(livreur);
    }
    public void setTarifActif(StrategieTarification s){
        this.tarifActif = s;
    }

    public Client trouverClient(String username, String password){
        if (!CompteDAO.verifierCompte(username,password,"Client")){
            return null;
        }
        for (Client client : clients){
            if (username.equals(client.getUsername())) return client;
        }
        return null;
    }
    public Livreur trouverLivreur(String username, String password){
        if (!CompteDAO.verifierCompte(username,password,"Livreur")){
            return null;
        }
        for (Livreur livreur : livreurs){
            if (username.equals(livreur.getUsername())) return livreur;
        }
        return null;
    }
    public Restaurant trouverRestaurant(String username, String password){
        if (!CompteDAO.verifierCompte(username,password,"Restaurateur")){
            return null;
        }
        for (Restaurant restaurant : restaurants){
            if (username.equals(restaurant.getOwner().getUsername())) return restaurant;
        }
        return null;
    }
    public boolean usernameExiste(String username){
        return CompteDAO.usernameExiste(username);
    }

    public void reprendreCompteurs(){
        for (Client client : clients) Utilisateur.reprendreCompteur(client.getId());
        for (Livreur livreur : livreurs) Utilisateur.reprendreCompteur(livreur.getId());
        for (Restaurant restaurant : restaurants){
            Restaurant.reprendreCompteur(restaurant.getId());
            Utilisateur.reprendreCompteur(restaurant.getOwner().getId());
        }
        for (Commande commande : commandes) Commande.reprendreCompteur(commande.getId());
    }
    public void enregistrerComptes(){
        for (Client client: clients){
            enregistrerCompte(client);
        }
        for (Livreur livreur:livreurs){
            enregistrerCompte(livreur);
        }
        for (Restaurant restaurant: restaurants){
            enregistrerCompte(restaurant.getOwner());
        }
    }

    public List<Client> getClients(){
        return Collections.unmodifiableList(clients);
    }
    public List<Restaurant> getRestaurants(){
        return Collections.unmodifiableList(restaurants);
    }
    public List<Livreur> getLivreurs(){
        return Collections.unmodifiableList(livreurs);
    }
    public List<Commande> getCommandes(){
        return Collections.unmodifiableList(commandes);
    }

}

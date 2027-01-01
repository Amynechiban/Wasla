package ma.wasla.service;


import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Predicate;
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
    private Deque<Commande> commandesPretes = new ArrayDeque<>();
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
        commandesPretes.addLast(commande);
    }

    public void prendreCommande(Livreur livreur, Commande commande) throws LivreurIndisponibleException, TransitionEtatInvalideException{
        if (!livreur.peutTransporter(commande)){
            throw new LivreurIndisponibleException(String.valueOf(commande.getId()));
        }
        commande.demarrerLivraison(livreur);
        commandesPretes.remove(commande);
    }
    public void setTarifActif(StrategieTarification s){
        this.tarifActif = s;
    }
    private <T> T chercher(List<T> liste, Predicate<T> condition){
        for (T element: liste){
            if (condition.test(element)){
                return element;
            }
        }return null;
    }

    public Client trouverClient(String username, String password){
        if (!CompteDAO.verifierCompte(username,password,"Client")){
            return null;
        }
        return chercher(clients, c -> c.getUsername().equals(username));
    }
    public Livreur trouverLivreur(String username, String password){
        if (!CompteDAO.verifierCompte(username,password,"Livreur")){
            return null;
        }
        return chercher(livreurs, l -> l.getUsername().equals(username));

    }
    public Restaurant trouverRestaurant(String username, String password){
        if (!CompteDAO.verifierCompte(username,password,"Restaurateur")){
            return null;
        }
        return chercher(restaurants, r -> r.getOwner().getUsername().equals(username));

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
    // un ancien wasla.saae n'a pas ce champ : il serait null apres le chargement
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        if (commandesPretes == null) commandesPretes = new ArrayDeque<>();
    }

    public List<Commande> getCommandesPretes(){
        return List.copyOf(commandesPretes);
    }

}

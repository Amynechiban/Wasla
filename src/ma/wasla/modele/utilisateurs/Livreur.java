package ma.wasla.modele.utilisateurs;

import ma.wasla.interfaces.Localisable;
import ma.wasla.modele.Position;
import ma.wasla.modele.commande.Commande;
import ma.wasla.modele.vehicules.Vehicule;

public class Livreur extends Utilisateur implements Localisable {
    private static final long serialVersionUID = 1L;
    private Vehicule vehicule;
    private Position position;
    private boolean disponible = true;
    private double gains = 0;


    public Livreur(String nom, String username, Vehicule v, Position p){
        super(nom, username);
        this.vehicule = v;
        this.position = p;
    }

    public Livreur(String nom, String username, Vehicule v, Position p, String password){
        this(nom, username, v, p);
        this.setPassword(password);
    }
    @Override
    public String getRole(){
        return "Livreur";
    }

    @Override
    public Position getPosition(){
        return this.position;
    }

    public boolean peutTransporter(Commande commande){
        double capacite = this.vehicule.getCapacite();
        if (commande.getPoids() <= capacite && disponible) return true;
        return false;
    }
    public void commencerLivraison(){
        this.disponible = false;
    }

    public void terminerLivraison(Position arrivee, double gain){
        this.gains += gain;
        this.disponible = true;
        this.position = arrivee;

    }

    @Override
    public String toString(){
        String statut = disponible ? "disponible" : "en livraison";
        return String.format("%s | %s | %s | gains : %.2f MAD", super.toString(), vehicule, statut, gains);}
    public double getGain(){
        return this.gains;
    }
}

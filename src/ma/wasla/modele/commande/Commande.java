package ma.wasla.modele.commande;

import ma.wasla.exceptions.DonneesInvalide;
import ma.wasla.exceptions.TransitionEtatInvalideException;
import ma.wasla.interfaces.Identifiable;
import ma.wasla.modele.EtatCommande;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.tarifications.StrategieTarification;

import java.io.Serializable;

public class Commande implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;
    static int compteur=0;
    int id;
    public Panier panier;
    Client client;
    StrategieTarification tarif;
    Livreur livreur = null;
    EtatCommande etat = EtatCommande.CREE;
    Panier panierCopie;


    public Commande(Panier panier, Client client, StrategieTarification tarif) throws DonneesInvalide {
        if(panier == null ) throw new DonneesInvalide();
        else{
            this.id = compteur;
            Commande.compteur++;
            this.panier = panier;
            this.client = client;
            this.tarif = tarif;
            this.panierCopie = panier;
        }
    }
    @Override
    public int getId(){
        return id;
    }

    public void changerEtat(EtatCommande e) throws  TransitionEtatInvalideException{
        if(etat.peutPasserA(e)){
            etat = e;
        }
        else{throw new TransitionEtatInvalideException(e.toString());}
    }
    public void annuler(){
        this.changerEtat(EtatCommande.ANNULEE);
    }
    public void accepter(){
        this.changerEtat(EtatCommande.CREE);
    }
    public void demarrerLivraison(Livreur livreur){
            this.changerEtat(EtatCommande.EN_LIVRAISON);
            this.livreur = livreur;
            this.livreur.commencerLivraison();
            
        }
    public double calculerFrais(){
        double distance = this.panier.getRestaurant().getPosition().distanceVers(this.client.getPosition());
        return tarif.calculerFrais(distance);
        
    }
    public void livrer(){
        this.changerEtat(EtatCommande.LIVREE);
        double gain = calculerFrais();
        this.livreur.terminerLivraison(this.client.getPosition(), gain);
    }
    public double calculerTotal(){
        return this.panier.total()+calculerFrais();
    }
    public double getPoids(){
        return this.panier.poidsTotal();
    }
    public Restaurant getRestaurant(){
        return this.panier.getRestaurant();
    }
    @Override
    public String toString(){
        return ("Commande id: "+ this.id +" ,+"+this.client.toString()+" , etat: "+this.etat+" ,prix de commande: "+this.calculerFrais()+" ,Total: "+this.calculerTotal());
    }

}

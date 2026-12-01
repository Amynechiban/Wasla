package ma.wasla.modele.commande;

import ma.wasla.exceptions.TransitionEtatInvalideException;
import ma.wasla.interfaces.Identifiable;
import ma.wasla.modele.EtatCommande;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.modele.utilisateurs.Utilisateur;
import ma.wasla.tarifications.StrategieTarification;

public class Commande implements Identifiable { 
    static int compteur=0;
    int id;
    Panier panier;
    Utilisateur utilisateur;
    double distance;
    StrategieTarification tarif;
    Livreur livreur;
    EtatCommande etat;


    public Commande(Panier panier, Utilisateur utilisateur, double distance, EtatCommande etat, StrategieTarification tarif, Livreur livreur){
        this.id = compteur;
        Commande.compteur++;
        this.panier = panier;
        this.utilisateur = utilisateur;
        this.distance = distance;
        this.etat = etat;
        this.tarif = tarif;
        this.livreur = livreur;
    }
    @Override
    public int getId(){
        return id;
    }

    public void changeretat(EtatCommande e) throws  TransitionEtatInvalideException{
        if(etat.peutPasserA(e)){
            etat = e;
        }
        else{throw new TransitionEtatInvalideException(e);}
    }
    public void annuler(){
        if(etat == EtatCommande.CREE){
            etat = EtatCommande.ANNULEE;
        }
    }
    
}

package ma.wasla.modele.commande;

import ma.wasla.exceptions.DonneesInvalide;
import ma.wasla.exceptions.TransitionEtatInvalideException;
import ma.wasla.interfaces.Identifiable;
import ma.wasla.modele.EtatCommande;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.tarifications.StrategieTarification;

public class Commande implements Identifiable { 
    static int compteur=0;
    int id;
    Panier panier;
    Client client;
    StrategieTarification tarif;
    Livreur livreur;
    EtatCommande etat = EtatCommande.CREE;
    Panier panierCopie;


    public Commande(Panier panier,
                    Client client,
                    StrategieTarification tarif
    ) throws DonneesInvalide {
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
    
}

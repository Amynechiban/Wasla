package ma.wasla.modele.commande;

import java.io.Serializable;
import ma.wasla.exceptions.DonneesInvalide;
import ma.wasla.exceptions.TransitionEtatInvalideException;
import ma.wasla.interfaces.Identifiable;
import ma.wasla.modele.EtatCommande;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.tarifications.StrategieTarification;

public class Commande implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;
    private static int compteur=0;
    private int id;
    private Panier panier;
    private Client client;
    private StrategieTarification tarif;
    private Livreur livreur = null;
    private EtatCommande etat = EtatCommande.CREE;
    



    public Commande(Panier panier, Client client, StrategieTarification tarif) throws DonneesInvalide {
        if(panier == null || panier.estVide() ) throw new DonneesInvalide();
        else{
            this.id = compteur;
            Commande.compteur++;
            this.panier = panier.copie();
            this.client = client;
            this.tarif = tarif;
        }
    }
    @Override
    public int getId(){
        return id;
    }

    // apres le chargement du fichier : id = compteur puis compteur++, donc le prochain id est le plus grand + 1
    public static void reprendreCompteur(int id){
        if (id + 1 > compteur) compteur = id + 1;
    }

    private void changerEtat(EtatCommande e) throws  TransitionEtatInvalideException{
        if(etat.peutPasserA(e)){
            etat = e;
            client.notifier("Commande peut passer a l'etat "+ e.toString());
            getRestaurant().getOwner().notifier("Commande peut passer a l'etat "+ e.toString());
            if (livreur != null) livreur.notifier("Commande peut passer a l'etat "+ e.toString());
        }
        else{throw new TransitionEtatInvalideException(etat, e);}
    }
    public void annuler(){
        this.changerEtat(EtatCommande.ANNULEE);
    }
    public void accepter(){
        this.changerEtat(EtatCommande.EN_PREPARATION);
    }
    public void marquerPrete(){
        this.changerEtat(EtatCommande.PRETE);
    }
    public void demarrerLivraison(Livreur livreur) throws TransitionEtatInvalideException{
            // on verifie AVANT de bloquer le livreur, et on change l'etat APRES pour que le livreur soit notifie
            if (!etat.peutPasserA(EtatCommande.EN_LIVRAISON)){
                throw new TransitionEtatInvalideException(etat, EtatCommande.EN_LIVRAISON);
            }
            this.livreur = livreur;
            this.livreur.commencerLivraison();
            this.changerEtat(EtatCommande.EN_LIVRAISON);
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
    public Panier getPanier(){
        return panier;
    }
    public Client getClient(){
        return client;
    }
    public Livreur getLivreur(){
        return livreur;
    }
    public EtatCommande getEtat(){
        return etat;
    }
    @Override
    public String toString(){
        return ("Commande id: "+ this.id +" ,"+ this.client.toString()+" , etat: "+this.etat+String.format(" ,prix de livraison: %.2f ,Total: %.2f", this.calculerFrais(),this.calculerTotal()));
    }

}

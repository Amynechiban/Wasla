package ma.wasla.exceptions;

import ma.wasla.modele.EtatCommande;

public class TransitionEtatInvalideException extends WaslaException {
    public TransitionEtatInvalideException(String etat){
        super("Transition de l'etat actual vers l'etat "+ etat + "est impossible");
    }
}

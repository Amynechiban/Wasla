package ma.wasla.exceptions;

import ma.wasla.modele.EtatCommande;

public class TransitionEtatInvalideException extends WaslaException {
    public TransitionEtatInvalideException(EtatCommande actuel, EtatCommande demande){
        super("Transition de l'etat "+ actuel + " vers l'etat "+ demande + " est impossible");
    }
}

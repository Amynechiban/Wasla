package ma.wasla.modele;

public enum EtatCommande {
    CREE,
    EN_PREPARATION,
    EN_LIVRAISON,
    PRETE,
    LIVREE,
    ANNULEE;

    public boolean peutPasserA(EtatCommande e){
        if (this == CREE && (e == EN_PREPARATION || e == ANNULEE))return true;
        if (this == EN_PREPARATION && e == PRETE) return true;
        if (this == PRETE && e == EN_LIVRAISON) return true;
        if (this == EN_LIVRAISON && e == LIVREE) return true;
        if (this == LIVREE || this == ANNULEE)return false;
        else return false;
    }
}

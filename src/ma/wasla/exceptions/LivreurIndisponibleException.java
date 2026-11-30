package ma.wasla.exceptions;

public class LivreurIndisponibleException extends WaslaException{
    public LivreurIndisponibleException(String idCommande){
        super("Aucun livreur n'est dispoonible pour la commande: "+idCommande);
    }
}

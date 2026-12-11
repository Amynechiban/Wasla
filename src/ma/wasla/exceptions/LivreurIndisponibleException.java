package ma.wasla.exceptions;

public class LivreurIndisponibleException extends WaslaException{
    public LivreurIndisponibleException(String idCommande){
        super("Aucun livreur n'est disponible pour la commande: "+idCommande);
    }
}

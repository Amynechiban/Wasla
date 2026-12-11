package ma.wasla.exceptions;

public class RestaurantDifferentException extends WaslaException {
    public RestaurantDifferentException(String attendu, String recu){
        super("Le restaurant "+recu+" est inattendu : le panier contient des plats de "+attendu);
    }
}

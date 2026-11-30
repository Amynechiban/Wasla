package ma.wasla.exceptions;

public class RestaurantDifferentException extends WaslaException {
    public RestaurantDifferentException(String nomRestaurant){
        super("Le nom de restaurant "+nomRestaurant+" est inattendue");
    }
}

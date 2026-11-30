package ma.wasla.interfaces;
import ma.wasla.modele.Position;

public interface Localisable {
    public Position getPosition();
    public default double distanceVers(Localisable autre){
        return this.getPosition().distanceVers(autre.getPosition());
    }
}

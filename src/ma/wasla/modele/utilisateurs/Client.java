package ma.wasla.modele.utilisateurs;

import ma.wasla.interfaces.Localisable;
import ma.wasla.modele.Position;

public class Client extends Utilisateur implements Localisable {
    private Position position;
    private static final long serialVersionUID = 1L;

    public Client(String nom, Position p){
        super(nom);
        this.position = p;
    }

    @Override
    public String getRole(){
        return "Client";
    }

    @Override
    public Position getPosition(){
        return position;
    }
}

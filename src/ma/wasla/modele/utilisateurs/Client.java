package ma.wasla.modele.utilisateurs;

import ma.wasla.interfaces.Localisable;
import ma.wasla.modele.Position;

public class Client extends Utilisateur implements Localisable {
    Position position;

    public Client(int id, String nom, Position p){
        super(id,nom);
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

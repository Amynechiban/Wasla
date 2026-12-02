package ma.wasla.modele.utilisateurs;


public class Restaurateur extends Utilisateur{

    public Restaurateur(int id, String nom){
        super(id,nom);
    }
    @Override
    public String getRole(){
        return "Restaurateur";
    }
}

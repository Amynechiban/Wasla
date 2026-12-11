package ma.wasla.modele.utilisateurs;


public class Restaurateur extends Utilisateur{

    public Restaurateur(String nom){
        super(nom);
    }
    @Override
    public String getRole(){
        return "Restaurateur";
    }
}

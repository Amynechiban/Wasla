package ma.wasla.modele.utilisateurs;


public class Restaurateur extends Utilisateur{
    private static final long serialVersionUID = 1L;


    public Restaurateur(String nom, String username){
        super(nom, username);
    }
    @Override
    public String getRole(){
        return "Restaurateur";
    }
}

package ma.wasla.modele.utilisateurs;


public class Restaurateur extends Utilisateur{
    private static final long serialVersionUID = 1L;


    public Restaurateur(String nom, String username, String password){
        super(nom, username, password);
    }
    @Override
    public String getRole(){
        return "Restaurateur";
    }
}

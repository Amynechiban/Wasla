package ma.wasla.modele.utilisateurs;

import java.io.Serializable;
import ma.wasla.exceptions.DonneesInvalide;
import ma.wasla.interfaces.Identifiable;
import ma.wasla.interfaces.Notifiable;

public abstract class Utilisateur implements Identifiable, Notifiable, Serializable {
    private static final long serialVersionUID = 1L;
    private String password;
    private static int counter;
    private int id;
    private String nom;
    private String username;

    public Utilisateur(String nom, String username, String password) throws DonneesInvalide {
        if (nom == null || username == null) throw new DonneesInvalide();
        else {
            this.id = ++counter;
            this.nom = nom;
            this.username = username;
            this.password = password;
        }

    }
    public String getUsername(){
        return username;
    }
    @Override
    public void notifier(String message){
        System.out.printf("  >> [%s] %s : %s%n", getRole(), this.nom, message);
    }

    public abstract String getRole();

    @Override
    public int getId(){
        return this.id;

    }
    public String getNom(){
        return nom;
    }

    // apres le chargement du fichier : le compteur static n'est pas sauvegarde
    public static void reprendreCompteur(int id){
        if (id > counter) counter = id;
    }

    @Override
    public String toString(){
        return String.format("%s #%d - %s", getRole(), getId(), this.nom);
    }
    
    public void setPassword(String password){
        this.password = password;
    }
    public String getPassword(){
        return this.password;
    }
}
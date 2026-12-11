package ma.wasla.modele.utilisateurs;

import ma.wasla.exceptions.DonneesInvalide;
import ma.wasla.interfaces.Identifiable;
import ma.wasla.interfaces.Notifiable;

import java.io.Serializable;

public abstract class Utilisateur implements Identifiable, Notifiable, Serializable {
    private static final long serialVersionUID = 1L;

    static int counter;
    int id;
    String nom;

    public Utilisateur(String nom) throws DonneesInvalide {
        if (nom == null) throw new DonneesInvalide();
        else {
            this.id = ++counter;
            this.nom = nom;
        }

    }
    @Override
    public void notifier(String message){
        System.out.printf("%s %s", this, message);
    }

    public abstract String getRole();

    @Override
    public int getId(){
        return this.id;

    }
    @Override
    public String toString(){
        return String.format("[%s: %s](id=%d)", getRole(),this.nom ,getId());
    }
}

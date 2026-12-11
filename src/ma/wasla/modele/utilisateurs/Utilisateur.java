package ma.wasla.modele.utilisateurs;

import ma.wasla.exceptions.DonneesInvalide;
import ma.wasla.interfaces.Identifiable;
import ma.wasla.interfaces.Notifiable;

import java.io.Serializable;

public abstract class Utilisateur implements Identifiable, Notifiable, Serializable {
    int id;
    String nom;

    public Utilisateur(int id, String nom) throws DonneesInvalide {
        if (id < 0 || nom == null) throw new DonneesInvalide();
        else {
            this.id = id;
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

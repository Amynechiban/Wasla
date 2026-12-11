package ma.wasla.modele.commande;

import ma.wasla.exceptions.DonneesInvalide;
import ma.wasla.tarifications.StrategieTarification;

import java.io.Serializable;
import java.util.Objects;

public class Plat implements  Comparable<Plat>, Serializable {
    private static final long serialVersionUID = 1L;
    double prix;
    String nom;
    double poids;
    Restaurant restaurant;

    public Plat(double prix, String nom, double poids, Restaurant restaurant) throws DonneesInvalide {
        if (!(prix > 0 && nom != null && poids > 0)){
            throw new DonneesInvalide();
        }else{
            this.poids = poids;
            this.prix = prix;
            this.nom = nom;
        }
    }
    public Plat(double prix, String nom, Restaurant restaurant){
        new Plat(prix,nom,0.5, restaurant);
    }


    @Override 
    public int compareTo(Plat p){
        if (this.prix < p.prix){
            return -1;
        }
        if (this.prix == p.prix){
            return this.nom.compareTo(p.nom);
        }
        else return 1;
    }
    @Override
    public boolean equals(Object o){
        if(o == this) return true;
        if(!(o instanceof Plat) || o == null) return false;

        Plat p = (Plat) o;
        if (this.nom.equals(p.nom) && this.restaurant.id == p.restaurant.id)return true;
        return false;

    }
    @Override
    public int hashCode(){
        return Objects.hash(this. nom, this.restaurant.id);
    }

    @Override
    public String toString(){
        return String.format("%s:%d MAD", this.nom, this.prix);
    }
}

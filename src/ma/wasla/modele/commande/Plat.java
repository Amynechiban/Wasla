package ma.wasla.modele.commande;

import ma.wasla.exceptions.DonneesInvalide;
import ma.wasla.tarifications.StrategieTarification;

import java.io.Serializable;
import java.util.Objects;

public class Plat implements  Comparable<Plat>, Serializable {
    private static final long serialVersionUID = 1L;
    private double prix;
    private String nom;
    private double poids;
    private Restaurant restaurant;

    public String getNom() {
        return nom;
    }
    public double getPrix() {
        return prix;
    }
    public double getPoids() {
        return poids;
    }
    public Restaurant getRestaurant() {
        return restaurant;
    }

    public Plat(double prix, String nom, double poids, Restaurant restaurant) throws DonneesInvalide {
        if (!(prix > 0 && nom != null && poids > 0)){
            throw new DonneesInvalide();
        }else{
            this.poids = poids;
            this.prix = prix;
            this.nom = nom;
            this.restaurant = restaurant;
        }
    }
    public Plat(double prix, String nom, Restaurant restaurant){
        this(prix,nom,0.5, restaurant);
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
        if (this.nom.equals(p.nom) && this.restaurant.getId() == p.restaurant.getId())return true;
        return false;

    }
    @Override
    public int hashCode(){
        return Objects.hash(this. nom, this.restaurant.getId());
    }

    @Override
    public String toString(){
        return String.format("%s:%.2f MAD", this.nom, this.prix);
    }
}

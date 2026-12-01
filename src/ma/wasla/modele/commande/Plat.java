package ma.wasla.modele.commande;

public class Plat implements  Comparable<Plat> {
    double prix;
    String nom;
    double poids;
    Restaurant restaurant;
    @Override 
    public int compareTo(Plat p){
        if (this.prix < p.prix){
            return -1;
        }
        if (this.prix == p.prix){return 0;}
        else{return 1;}
    }
    
}

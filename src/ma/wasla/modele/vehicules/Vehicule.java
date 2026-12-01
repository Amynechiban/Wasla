package ma.wasla.modele.vehicules;

public abstract class Vehicule {
    

    public abstract double getCapacite();
    public abstract double getVitessMoyenne();
    public double tempsTrajet(double distance){
        return  distance/getVitessMoyenne() ;
    } 

}


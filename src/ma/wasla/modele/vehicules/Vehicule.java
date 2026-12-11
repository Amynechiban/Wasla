package ma.wasla.modele.vehicules;

import java.io.Serializable;

public abstract class Vehicule implements Serializable {
    

    public abstract double getCapacite();
    public abstract double getVitessMoyenne();
    public double tempsTrajet(double distance){
        return  distance/getVitessMoyenne() ;
    } 

}


package ma.wasla.modele.vehicules;

import java.io.Serializable;

public abstract class Vehicule implements Serializable {
    private static final long serialVersionUID = 1L;


    public abstract double getCapacite();
    public abstract double getVitesseMoyenne();
    public double tempsTrajet(double distance){
        return  distance/getVitesseMoyenne() * 60;   // en minutes
    } 

}


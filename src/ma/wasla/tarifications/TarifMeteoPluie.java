package ma.wasla.tarifications;


import java.io.Serializable;

public class TarifMeteoPluie implements StrategieTarification, Serializable {

    @Override
    public double calculerFrais(double distance){
        return 18 + 2*distance;

}
}

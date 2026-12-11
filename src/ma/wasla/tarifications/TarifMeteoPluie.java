package ma.wasla.tarifications;


import java.io.Serializable;

public class TarifMeteoPluie implements StrategieTarification, Serializable {
    private static final long serialVersionUID = 1L;

    @Override
    public double calculerFrais(double distance){
        return 18 + 2*distance;

}
}

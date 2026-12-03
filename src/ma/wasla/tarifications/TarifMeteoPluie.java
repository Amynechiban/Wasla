package ma.wasla.tarifications;


    
public class TarifMeteoPluie implements StrategieTarification {

    @Override
    public double calculerFrais(double distance){
        return 18 + 2*distance;

}

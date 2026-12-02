package ma.wasla.tarifications;

<<<<<<< HEAD
public class TarifMeteoPluie {
    
=======
public class TarifMeteoPluie implements StrategieTarification {

    @Override
    public double calculerFrais(double distance){
        return 18 + 2*distance;
    }
>>>>>>> f0ae2ddd01aa1a4ec18f23e0a25b959ee6e2c1ca
}

package ma.wasla.tarifications;

public class TarifStandard implements StrategieTarification {
    @Override
    public double calculerFrais(double distance){
        return 10 + 2*distance;
    }
}

package ma.wasla.tarifications;

import java.io.Serializable;

public class TarifStandard implements StrategieTarification, Serializable {
    @Override
    public double calculerFrais(double distance){
        return 10 + 2*distance;
    }
}

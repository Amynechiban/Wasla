package ma.wasla.tarifications;

import java.io.Serializable;

public class TarifStandard implements StrategieTarification, Serializable {
    private static final long serialVersionUID = 1L;

    @Override
    public double calculerFrais(double distance){
        return 10 + 2*distance;
    }
}

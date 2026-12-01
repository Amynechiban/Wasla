package ma.wasla.exceptions;

public class PlatIntrouvableException extends WaslaException {
    public PlatIntrouvableException(String plat){
        super("Ce "+ plat +" est introuvable");
    }
    
}

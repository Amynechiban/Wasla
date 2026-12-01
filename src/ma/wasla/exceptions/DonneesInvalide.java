package ma.wasla.exceptions;

public class DonneesInvalide extends WaslaException {
    public DonneesInvalide() {
        super("Une ou plusieurs donnee(s) sont de format invalide");
    }
}

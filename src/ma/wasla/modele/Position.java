package ma.wasla.modele;


public record Position(double x, double y) {
    public double distanceVers(Position p){
        double distance = Math.sqrt(Math.pow(this.x - p.x,2)+Math.pow(this.y- p.y,2));
        return distance;
    }

}

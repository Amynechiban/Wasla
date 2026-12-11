package ma.wasla.modele;


import java.io.Serializable;

public record Position(double x, double y) implements Serializable {
    public double distanceVers(Position p){
        double distance = Math.sqrt(Math.pow(this.x - p.x,2)+Math.pow(this.y- p.y,2));
        return distance;
    }

}

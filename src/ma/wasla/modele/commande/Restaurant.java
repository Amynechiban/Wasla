package ma.wasla.modele.commande;

import java.util.List;
import javax.swing.text.Position;

import ma.wasla.exceptions.PlatIntrouvableException;
import ma.wasla.interfaces.Identifiable;
import ma.wasla.interfaces.Localisable;

public class Restaurant implements  Localisable, Identifiable {
    List<Plat> menu;
    int id;
    Position position;
    static int compteur=0;
    public Restaurant(Position position, List<Plat> menu){
        this.id = compteur;
        compteur++;
        this.position = position;
        this.menu = menu;
    }
    int tempsPreparationMin;
    public Plat trouverPlat(String nom) throws PlatIntrouvableException{
        for (Plat p: menu){
            if (p.nom==nom){
                return p;
            }
        }
        throw new PlatIntrouvableException(nom);
    }
    public void ajouterPlat(Plat p){
        menu.add(p);
    }
    public int getId(){
        return this.id;
    }
    public Position gePosition(){
        return this.position;
    }
    public void supprimerPlat(Plat p){
        menu.remove(p);
    }
    
}

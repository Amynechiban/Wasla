package ma.wasla.modele.commande;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import ma.wasla.modele.Position;

import ma.wasla.exceptions.PlatIntrouvableException;
import ma.wasla.interfaces.Identifiable;
import ma.wasla.interfaces.Localisable;
import ma.wasla.modele.utilisateurs.Restaurateur;

public class Restaurant implements  Localisable, Identifiable, Serializable {
    List<Plat> menu = new ArrayList<>();
    int id;
    Position position;
    String nom;
    Restaurateur owner;
    static int compteur=0;
    private static final long serialVersionUID = 1L;
    public Restaurant(Position position, List<Plat> menu, Restaurateur owner){
        this.id = compteur;
        this.owner = owner;
        compteur++;
        this.position = position;
        this.menu = menu;
    }

    public List<Plat> getMenu() {
        return menu;
    }

    public void addPlat(Plat plat){
        menu.add(plat);
    }
    public Restaurant(Position position,Restaurateur owner){
        this.id = compteur;
        this.owner = owner;
        compteur++;
        this.position = position;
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
    @Override
    public int getId(){
        return this.id;
    }

    @Override
    public Position getPosition(){
        return this.position;
    }

    public void supprimerPlat(Plat p){
        menu.remove(p);
    }
    
}

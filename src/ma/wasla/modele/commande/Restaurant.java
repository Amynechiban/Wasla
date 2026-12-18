package ma.wasla.modele.commande;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.wasla.exceptions.PlatIntrouvableException;
import ma.wasla.interfaces.Identifiable;
import ma.wasla.interfaces.Localisable;
import ma.wasla.modele.Position;
import ma.wasla.modele.utilisateurs.Restaurateur;

public class Restaurant implements  Localisable, Identifiable, Serializable {
    private List<Plat> menu = new ArrayList<>();
    private int id;
    private String password ="" ;
    private Position position;
    private String nom;
    private Restaurateur owner;
    private static int compteur=0;
    private static final long serialVersionUID = 1L;

    public String getNom() {
        return nom;
    }
    public Restaurateur getOwner(){
        return owner;
    }

    public List<Plat> getMenu() {
        return Collections.unmodifiableList(menu);
    }

    public Restaurant(Position position,Restaurateur owner, String nom){
        this.id = compteur;
        this.owner = owner;
        compteur++;
        this.position = position;
        this.nom = nom;
    }
    public Restaurant(Position position, Restaurateur owner, String nom, String password){
        this(position, owner, nom);
        this.setPassword(password);
    }

    // apres le chargement du fichier : id = compteur puis compteur++, donc le prochain id est le plus grand + 1
    public static void reprendreCompteur(int id){
        if (id + 1 > compteur) compteur = id + 1;
    }
    public Plat trouverPlat(String nom) throws PlatIntrouvableException{
        for (Plat p: menu){
            if (p.getNom().equals(nom)){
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
    @Override
    public String toString(){
        return String.format("[%s: %s](id=%d)",this.nom, this.owner ,getId());
    }

    public void supprimerPlat(Plat p){
        menu.remove(p);
    }
    @Override
    public String getPassword(){
        return this.password;
    }
    @Override
    public void setPassword(String password){
        this.password = password;
    }
}

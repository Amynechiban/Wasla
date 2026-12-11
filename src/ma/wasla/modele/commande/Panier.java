package ma.wasla.modele.commande;

import ma.wasla.exceptions.DonneesInvalide;
import ma.wasla.exceptions.RestaurantDifferentException;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Panier implements Serializable {
    private final Map<Plat, Integer> plat_quant = new HashMap<>();
    private static final long serialVersionUID = 1L;
    public void ajouter(Plat plat, int quantite){
        Plat p = this.getPlatAleatoire();

        if (quantite <= 0){
            throw new DonneesInvalide();
        }
        if (p != null && plat.getRestaurant().getId() != p.getRestaurant().getId()) {
            throw new RestaurantDifferentException(p.getRestaurant().getNom(), plat.getRestaurant().getNom());
        }
        if (plat_quant.containsKey(plat)){
            plat_quant.put(plat, plat_quant.get(plat) + quantite);
        }else plat_quant.put(plat, quantite);


    }
    public void ajouter(Plat plat){
        ajouter(plat,1);

    }
    public void retirer(Plat plat){
        plat_quant.remove(plat);
    }

    private Plat getPlatAleatoire(){
        int i = 0;
        Plat p = null;
        for (Plat dummy: plat_quant.keySet()){
            if (i == 1) break;
            i++;
            p = dummy;
        }
        return p;
    }

    public double total(){
        double somme = 0;
        for (Plat plat : plat_quant.keySet()){
            somme += plat_quant.get(plat)*plat.getPrix();
        }
        return somme;
    }
    public boolean estVide(){
        return plat_quant.isEmpty();
    }
    public double poidsTotal(){
        double poids = 0;
        for (Plat plat : plat_quant.keySet()){
            poids += plat_quant.get(plat)*plat.getPoids();
        }
        return poids;
    }
    public Restaurant getRestaurant(){
        if(plat_quant.isEmpty()){
            return null;
        }
        Plat p = this.getPlatAleatoire();
        return p.getRestaurant();
    }
    public String getMap(){
        return plat_quant.toString();
    }
    // lecture seule : on ne modifie le panier qu'avec ajouter / retirer
    public Map<Plat, Integer> getLignes(){
        return Collections.unmodifiableMap(plat_quant);
    }
    public Panier copie(){
        Panier copie = new Panier();
        copie.plat_quant.putAll(this.plat_quant);
        return copie;
    }
}

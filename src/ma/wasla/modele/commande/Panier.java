package ma.wasla.modele.commande;

import ma.wasla.exceptions.DonneesInvalide;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Panier implements Serializable {
    private final Map<Plat, Integer> plat_quant = new HashMap<>();
    private static final long serialVersionUID = 1L;
    public void ajouter(Plat plat, int quantite){
        if (plat_quant.containsKey(plat)){
            if (quantite <= 0){
                throw new DonneesInvalide();
            }
            boolean flag = true;
            int i = 0;
            Plat p = this.getPlatAleatoire();
            if (plat.restaurant != p.restaurant) {
                throw new DonneesInvalide();
            }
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
            somme += plat_quant.get(plat)*plat.prix;
        }
        return somme;
    }
    public boolean estVide(){
        return plat_quant.isEmpty();
    }
    public double poidsTotal(){
        double poids = 0;
        for (Plat plat : plat_quant.keySet()){
            poids += plat_quant.get(plat)*plat.poids;
        }
        return poids;
    }
    public Restaurant getRestaurant(){
        if(plat_quant.isEmpty()){
            return null;
        }
        Plat p = this.getPlatAleatoire();
        return p.restaurant;
    }
    public String getMap(){
        return plat_quant.toString();
    }
    public Panier copie(){
        return this;
    }
}

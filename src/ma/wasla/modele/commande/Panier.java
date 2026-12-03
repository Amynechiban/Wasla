package ma.wasla.modele.commande;

import java.util.Map;

public class Panier {
    private final Map<Plat, Integer> plat_quant;
    Restaurant restaurant;
    public Panier(Restaurant restaurant,Map<Plat, Integer> map){
        this.plat_quant = map;
        this.restaurant = restaurant;

    }
    public void ajouter(Plat plat, int quantite){
        if (quantite <= 0){
            System.out.println("Veuiller choisir une quantité valide");
        }
        if (plat.restaurant != this.restaurant){
            System.out.println("Veuiller choisir du meme restaurant");
        }
        plat_quant.put(plat, plat_quant.get(plat) + quantite);

    }
    public void ajouter(Plat plat){
        ajouter(plat,1);
    }
    public void retirer(Plat plat){
        plat_quant.remove(plat);
    }
    public double total(){
        double somme = 0;
        for(Map.Entry<Plat, Integer> item : plat_quant.entrySet()){
            somme += (item.getKey().prix)*item.getValue();
        }
        return somme;
    }
    public double poidsTotal(){
        double poids = 0;
        for(Map.Entry<Plat, Integer> item : plat_quant.entrySet()){
            poids += (item.getKey().poids)*item.getValue();
        }
        return poids;
    }
    public Restaurant getRestaurant(){
        if(plat_quant.isEmpty()){
            return null;
        }
        return this.restaurant;
    }
    public String getmap(){
        return plat_quant.toString();
    }
    public Panier copie(){
        return new Panier(this.restaurant,this.plat_quant);
    }
}

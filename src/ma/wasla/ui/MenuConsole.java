package ma.wasla.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;
import ma.wasla.exceptions.WaslaException;
import ma.wasla.interfaces.Identifiable;
import ma.wasla.modele.EtatCommande;
import ma.wasla.modele.commande.Commande;
import ma.wasla.modele.commande.Panier;
import ma.wasla.modele.commande.Plat;
import ma.wasla.modele.commande.Restaurant;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.service.PlateformeWasla;

public class MenuConsole {
    private final Scanner sc = new Scanner(System.in);

    void listPlat(Restaurant restaurant){
        for (int i = 0; i < restaurant.getMenu().size(); i++){
            System.out.printf("%d- %s%n",i+1,restaurant.getMenu().get(i));
        }
        System.out.println("0- Quitter");
    }

    void listRestaurant(PlateformeWasla app){
        for (int i = 0; i < app.getRestaurants().size(); i++){
            System.out.printf("%d- %s%n",i+1,app.getRestaurants().get(i));
        }
        System.out.println("0- Quitter");
    }

    void menuClient(){
        IO.println("""
                1- Commander
                2- Voir mes commande
                3- Annuler commande
                0- Quitter
                0- Quitter
                """);
    }
    void menuRestaurant(){
        IO.print("""
                1- Voir mes plats
                2- Voir mes commandes
                3- Accepter une commandes
                4- Marquer une commande prête
                5- Ajouteur un plat
                0- Quitter
                """);
        IO.print(":");
    }
    void menuLivreur(){
        IO.print("""

                1- Voir la commande en cours de livraison
                2- Voir les commandes prêtes
                3- Choisir une commande à livrer
                4- Marquer livrée
                5- Voir mes gains
                0- Quitter
                """);
            IO.print(":");
    }




    <T extends Identifiable> List<Commande> commandesDe(T entite, PlateformeWasla app){
        List<Commande> resultat = new ArrayList<>();
        List<Commande> commandes = app.getCommandes();
        for (Commande cmd: commandes){
            if (entite instanceof Client){
                if (cmd.getClient().getId() == entite.getId()){
                    resultat.add(cmd);
                }
            }if (entite instanceof Restaurant){
                if (cmd.getRestaurant().getId() == entite.getId()){
                    resultat.add(cmd);
                }
            }
            if (entite instanceof Livreur){
                if (cmd.getLivreur()!= null){
                    if (cmd.getLivreur().getId() == entite.getId()){
                        resultat.add(cmd);
                }}
            }

        }
        return resultat;
    }

    void listCommande(List<Commande> commandes){
        for (Commande cmd: commandes){
            String s = "";
            for (Plat plat:cmd.getPanier().getLignes().keySet()){
                s += String.format("plat: %s quantite: %d", plat.getNom(),cmd.getPanier().getLignes().get(plat));
            }
            System.out.printf("id: %d contenu: %s%n, Etat:%s\n", cmd.getId(), s, cmd.getEtat());

        }
    }

    public void sessionClient(Client client, PlateformeWasla app){
        int choix;
        do {
            menuClient();
            choix = lireEntier(0, 3);
            try {
                switch (choix){
                    case 1:
                        listRestaurant(app);
                        int numRestaurant = lireEntier(0, app.getRestaurants().size());
                        if (numRestaurant == 0) break;
                        Restaurant restaurant = app.getRestaurants().get(numRestaurant - 1);
                        listPlat(restaurant);
                        int numPlat = lireEntier(0, restaurant.getMenu().size());
                        if (numPlat == 0) break;
                        Panier panier = new Panier();
                        panier.ajouter(restaurant.getMenu().get(numPlat - 1));
                        app.creerCommande(client,panier);
                        IO.println("Order created successfully");
                        break;
                    case 2:
                        listCommande(commandesDe(client, app));
                        break;
                    case 3:
                        List<Commande> mesCommandes = commandesDe(client, app);
                        if (mesCommandes.isEmpty()){
                            IO.println("Commande non trouvee");
                            break;
                        }
                        for (int i = 0; i < mesCommandes.size(); i++){
                            System.out.printf("%d- %s%n", i+1, mesCommandes.get(i));
                        }
                        System.out.println("0- Quitter");
                        int numCommande = lireEntier(0, mesCommandes.size());
                        if (numCommande == 0) break;
                        mesCommandes.get(numCommande - 1).annuler();
                        IO.println("Commande annulee");
                        break;
                }
            } catch (WaslaException e){
                IO.println("Erreur : " + e.getMessage());
            }


        }while(choix != 0);
    }

    public void sessionRestaurant(Restaurant restaurant, PlateformeWasla app){
        IO.println(restaurant.getOwner().toString());
        List<Commande> commandes = commandesDe(restaurant, app);
        int choix;
        do {
            menuRestaurant();
            choix = lireEntier(0, 5);
            switch (choix){
                case 1:
                    List<Plat> plats = restaurant.getMenu();
                    for (int i = 1; i<= plats.size(); i++){
                        System.out.println(i+"- "+plats.get(i-1).toString());
                    }
                    break;
                case 2:
                    
                    listCommande(commandes);
                    break;
                case 3:
                    
                    int numCommandeAccepte = lireEntier(0, commandes.size());
                    if (commandes.get(numCommandeAccepte-1).getEtat()== EtatCommande.CREE){
                            commandes.get(numCommandeAccepte-1).accepter();
                            
                        }
                    
                    System.out.println("Commande accepté");
                    break;
                case 4: 
                
                    int numCommandePret = lireEntier(0, commandesDe(restaurant, app).size());
                    if(commandes.get(numCommandePret-1).getEtat() == EtatCommande.EN_PREPARATION){
                        commandes.get(numCommandePret-1).marquerPrete();
                    }
                    System.out.println("Commande prête");
                    break;
                case 5:
                    Scanner sc4 = new Scanner(System.in);
                    String nomplat = sc4.nextLine();
                    Scanner sc5 = new Scanner(System.in);
                    int prixplat = sc5.nextInt();
                    Plat plat = new Plat(prixplat, nomplat, restaurant);
                  
                    if (!restaurant.getMenu().contains(plat)){
                        restaurant.ajouterPlat(plat);
                        System.out.println("Plat ajouté");
                    }
                    break;

            }

        }while(choix != 0);
    }
    public void sessionLivreur(Livreur livreur,PlateformeWasla app){
        Scanner sc = new Scanner(System.in);
        int choix ;
        Commande commandeLivree= null;
        
        List<Commande> commandesPretes = new ArrayList<>();
        for (Commande cmd : app.getCommandes()){
            if (cmd.getEtat()== EtatCommande.PRETE){
                commandesPretes.add(cmd);
            }
        }

        do {
            List<Commande> commandes = commandesDe(livreur, app);
            menuLivreur();
            choix = sc.nextInt();
            switch (choix){
                case 1:
                    int compteur1 = 0;
                    for (Commande commande : commandes){
                        if (commande.getEtat()==EtatCommande.EN_LIVRAISON){
                            compteur1++;
                            IO.println(compteur1+"- "+commande);
                        }
                    }
                    break;
                case 2:
                   for (int i = 0; i < commandesPretes.size();i++){
                    System.out.println(i+1 +"- "+ commandesPretes.get(i));
                   }
                    break;
                case 3:
                    int numCommandeChoisie = lireEntier(0, app.getCommandes().size())-1;
                    Commande commandeChoisie = commandesPretes.get(numCommandeChoisie);
                    if (livreur.peutTransporter(commandeChoisie)){app.prendreCommande(livreur, commandeChoisie);
                        commandeLivree = commandeChoisie;
                    }
                    else{System.out.println("Opération invalide");}
                    break;
                case 4: 
                    if(commandeLivree != null){commandeLivree.livrer();}
                    else{System.out.println("Veuiller choisir une commande");}
                    break;
                case 5:
                    System.out.println(livreur.getGain());
                    break;
            }
        }while(choix != 0);
    }

    private int lireEntier(int min, int max){
        while (true){
            try {
                int n = Integer.parseInt(sc.nextLine().trim());
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException e){
            }
            IO.println("Entrez un nombre entre " + min + " et " + max);
        }
    }

}

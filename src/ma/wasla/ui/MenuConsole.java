package ma.wasla.ui;

import java.util.ArrayList;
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
    private static final Scanner sc = new Scanner(System.in);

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
        System.out.println("0- Quitter\n");
    }
    void listCommande(List<Commande> commandes){
        if (commandes.isEmpty()){
            IO.println("Aucune commande");
            return;
        }
        for (int i = 0; i < commandes.size(); i++){
            Commande cmd = commandes.get(i);
            String s = "";
            for (Plat plat : cmd.getPanier().getLignes().keySet()){
                s += String.format("%s x%d, ", plat.getNom(), cmd.getPanier().getLignes().get(plat));
            }
            System.out.printf("%d- Commande #%d | %s| Etat : %s%n", i + 1, cmd.getId(), s, cmd.getEtat());
        }
    }

    void menuClient(){
        IO.println("""
                1- Commander
                2- Voir mes commande
                3- Annuler une commande
                0- Quitter
                """);
        IO.print(":");

    }
    void menuRestaurant(){
        IO.print("""
                1- Voir mes plats
                2- Voir mes commandes
                3- Accepter une commandes
                4- Marquer une commande prête
                5- Ajouteur un plat
                6- Supprimer plat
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

                        IO.println("Commande crée avec succès");
                        break;
                    case 2:
                        listCommande(commandesDe(client, app));
                        break;
                    case 3:
                        List<Commande> mesCommandes = commandesDe(client, app);
                        if (mesCommandes.isEmpty()){
                            IO.println("Commande non trouvée");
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
        List<Plat> plats = restaurant.getMenu();
        int choix;
        do {
            menuRestaurant();
            choix = lireEntier(0, 5);
            try {
                switch (choix) {
                    case 1:
                        for (int i = 1; i <= plats.size(); i++) {
                            System.out.println(i + "- " + plats.get(i - 1).toString());
                        }
                        break;
                    case 2:
                        listCommande(commandes);
                        break;
                    case 3:
                        listCommande(commandes);
                        IO.println("0- Retour");
                        int numCommandeAccepte = lireEntier(0, commandes.size());
                        if (numCommandeAccepte == 0) break;
                        commandes.get(numCommandeAccepte - 1).accepter();
                        IO.println("Commande acceptee");
                        break;
                    case 4:
                        listCommande(commandes);
                        IO.println("0- Retour");
                        int numCommandePret = lireEntier(0, commandes.size());
                        if (numCommandePret == 0) break;
                        commandes.get(numCommandePret - 1).marquerPrete();
                        IO.println("Commande prete");
                        break;
                    case 5:
                        String nomplat = lireTexte("Nom du plat : ");
                        double prixplat = lireDouble("Prix : ");
                        Plat plat = new Plat(prixplat, nomplat, restaurant);
                        if (!restaurant.getMenu().contains(plat)) {
                            restaurant.ajouterPlat(plat);
                            System.out.println("Plat ajouté");
                        }
                        break;
                    case 6:
                        for (int i = 1; i <= plats.size(); i++) {
                            System.out.println(i + "- " + plats.get(i - 1));
                        }
                        IO.println("0- Retour");
                        int platAsupprimer = lireEntier(0, plats.size());
                        if (platAsupprimer == 0) break;
                        restaurant.supprimerPlat(plats.get(platAsupprimer - 1));
                        IO.println("Plat supprime");
                        break;

                }
            }catch (WaslaException e){
                IO.println("Erreur : " + e.getMessage());
            }

        }while(choix != 0);
    }

    public void sessionLivreur(Livreur livreur,PlateformeWasla app){
        int choix ;
        do {
            List<Commande> commandes = commandesDe(livreur, app);
            List<Commande> commandesPretes = new ArrayList<>();
            for (Commande cmd : app.getCommandes()){
                if (cmd.getEtat() == EtatCommande.PRETE){
                    commandesPretes.add(cmd);
                }
            }
            Commande enCours = null;
            for (Commande cmd : commandes){
                if (cmd.getEtat() == EtatCommande.EN_LIVRAISON){
                    enCours = cmd;
                }
            }

            menuLivreur();
            choix = lireEntier(0, 5);

            try {
                switch (choix) {
                    case 1:
                        if (enCours == null) IO.println("Aucune livraison en cours");
                        else IO.println(enCours);
                        break;
                    case 2:
                        listCommande(commandesPretes);
                        break;
                    case 3:
                        if (commandesPretes.isEmpty()) {
                            IO.println("Aucune commande n'est disponible");
                            break;
                        }
                        listCommande(commandesPretes);
                        IO.println("0- Retour");
                        int numCommandeChoisie = lireEntier(0, commandesPretes.size());
                        if (numCommandeChoisie == 0) break;
                        app.prendreCommande(livreur, commandesPretes.get(numCommandeChoisie - 1));
                        IO.println("Livraison commencee");
                        break;
                    case 4:
                        if (enCours == null) {
                            IO.println("Aucune livraison en cours");
                            break;
                        }
                        enCours.livrer();
                        IO.println("Commande livree");
                        break;
                    case 5:
                        System.out.printf("Vos gains : %.2f MAD%n", livreur.getGain());
                        break;
                }
            }catch (WaslaException e){
                IO.println("Erreur : " + e.getMessage());
            }
        }while(choix != 0);
    }
    public static int lireEntier(int min, int max){
        while (true){
            try {
                int n = Integer.parseInt(sc.nextLine().trim());
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException e){
            }
            IO.println("Entrez un nombre entre " + min + " et " + max);
        }
    }
    public static String lireTexte(String question){
        while (true){
            IO.print(question);
            String texte = sc.nextLine().trim();
            if (!texte.isEmpty()) return texte;
        }
    }
    public static String lireNom(String question){
        while (true){
            String nom = lireTexte(question);
            try {
                Double.parseDouble(nom);
                IO.println("Veuillez entrer un nom valide");
            } catch (NumberFormatException e){
                return nom;
            }
        }
    }

    public static double lireDouble(String question){
        while (true){
            IO.print(question);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e){
                IO.println("Entrez un nombre (exemple : 12.5)");
            }
        }
    }

}

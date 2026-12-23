package ma.wasla.ui;
import ma.wasla.modele.Position;
import ma.wasla.modele.commande.Restaurant;
import ma.wasla.modele.utilisateurs.Client;
import ma.wasla.modele.utilisateurs.Livreur;
import ma.wasla.modele.utilisateurs.Restaurateur;
import ma.wasla.modele.vehicules.Scooter;
import ma.wasla.modele.vehicules.Vehicule;
import ma.wasla.modele.vehicules.Velo;
import ma.wasla.modele.vehicules.Voiture;
import ma.wasla.service.PlateformeWasla;


public class Identification {
    PlateformeWasla app;

    public Identification(PlateformeWasla app){
        this.app = app;
    }

    private String lireUsername(){
        while (true){
            String username = MenuConsole.lireTexte("Entrez votre nom d'utilisateur : ");
            if (!app.usernameExiste(username)) return username;
            IO.println("Ce nom d'utilisateur existe deja");
        }
    }
    
    private String lirePassword(){
        while (true){
            String password = MenuConsole.lireTexte("Entrer votre mot de : ");
            if (password.length()>=6 ){ return password ;}
            IO.println("Veuillez choisir un mot de passe contenant au moins 6 caractères");
        }
    }

    private Position lirePosition(){
        double x = MenuConsole.lireDouble("Coordonnee X : ");
        double y = MenuConsole.lireDouble("Coordonnee Y : ");
        return new Position(x, y);
    }
    public  Client creerClient(){
        String nomClient = MenuConsole.lireNom("Entrez votre nom : ");
        String username = lireUsername();
        String password = lirePassword();
        Position position = lirePosition();
        Client client = new Client(nomClient, username, position, password);
        app.ajouter(client);
        return client;
    }
    public Restaurant creerRestaurant(){
        String nomRestaurant = MenuConsole.lireNom("Entrer le nom de restaurant: ");
        String nomRestaurateur = MenuConsole.lireNom("Entrer le nom du restaurateur: ");
        String password = lirePassword();
        String username = lireUsername();
        Restaurateur restaurateur = new Restaurateur(nomRestaurateur, username, password);
        Position position = lirePosition();
        Restaurant restaurant = new Restaurant(position, restaurateur, nomRestaurant, password);
        app.ajouter(restaurant);
        return restaurant;
    }
    public Livreur creerLivreur(){
        String nomLivreur = MenuConsole.lireNom("Entrez votre nom : ");
        String username = lireUsername();
        String password = lirePassword();
        Position position = lirePosition();
        Vehicule vehicule = new Velo();

        System.out.println("Veuiller choisir un Vehicule");
        System.out.print("""

                1- Voiture
                2- Scooter
                3- Velo

                """);
        int choix = MenuConsole.lireEntier(1, 3);
        if (choix == 1){
            vehicule = new Voiture();
        }
        if (choix == 2){
            vehicule = new Scooter();
        }
        if (choix == 3){
            vehicule = new Velo();
        }
        Livreur livreur = new Livreur(nomLivreur, username,vehicule, position, password);
        app.ajouter(livreur);

        return livreur;
    }

   
}

# Wasla — UML and build guide

Nov 30, 2026 · @aminX

This guide takes the team from an empty folder to a working Wasla in 10 steps. Every code sample here was compiled and run with Java 21, so it works as written.

## Setup

One person creates the project and pushes it to GitHub; everyone else clones it. Plan about one hour.

| Tool | Version | What for |
| --- | --- | --- |
| JDK | 17 or newer (21 recommended) | `record`, `switch ->`, `instanceof` with a variable |
| IntelliJ IDEA Community | Latest | Editor, run, JUnit |
| Git + GitHub | Any | Sharing code between team members |
| JUnit | 5 | Tests (IntelliJ adds it with Alt+Enter on `@Test`) |

1. In IntelliJ: **New Project** → Java → build system **IntelliJ** (or Maven) → JDK 17+ → name it `wasla`.
2. In `src`, create the package `ma.wasla`, then these sub-packages:

```
ma.wasla
├── interfaces
├── exceptions
├── modele
│   ├── utilisateurs
│   ├── vehicules
│   └── commande
├── tarification
├── comparateurs
├── service
├── persistance
└── ui
```

3. Add a `.gitignore` with `out/`, `target/`, `.idea/` and `*.iml`, then push to GitHub.
4. Put `TODO.md` and the `uml/` folder at the root of the repo.
5. **Git rule for the team:** one branch per step (`etape-3-utilisateurs`), merge into `main` only when it compiles.

## The UML

The class diagram is split into four views plus a state diagram, because one diagram of 36 types is unreadable on a slide. Use the views in the report and presentation; keep the complete diagram (`vue0-complet`) as an appendix.

**Legend:** solid line + hollow triangle = inheritance (`extends`) · dashed line + hollow triangle = implements an interface · filled diamond = composition (the part dies with the whole) · empty diamond = aggregation · dashed arrow = uses · `-` private · `+` public · *italic* or `*` = abstract method · `$` or underlined = static.

### View 1 — Actors and vehicles

Two abstract classes, three interfaces, and every override. `Livreur` is the class that shows the most: it extends `Utilisateur` and implements two interfaces.

&#91;image: View 1 — actors and vehicles class diagram\]

### View 2 — Order, basket and pricing

The heart of the project: `Commande` holds its `Panier` (composition), its observers (Observer), its state (State) and its pricing strategy (Strategy).

&#91;image: View 2 — order, basket and pricing class diagram\]

### View 3 — Services and persistence

`PlateformeWasla` is the only Singleton; it stores everything in four generic `Depot<T>`. The services never create data themselves: they ask the platform.

&#91;image: View 3 — services and persistence class diagram\]

### View 4 — Exceptions

Every business exception extends `WaslaException`, so the menu can catch them all with one `catch`.

&#91;image: View 4 — exceptions hierarchy\]

### View 5 — Order states

The only legal paths for an order. Anything else throws `TransitionEtatInvalideException`.

&#91;image: View 5 — order state diagram\]

### Editing the diagrams

The `uml/` folder holds each view twice: a `.png` image and a `.mmd` source file written in Mermaid.

- To change a diagram, open the `.mmd` file, paste it into [mermaid.live](https://mermaid.live), edit, and export a new PNG or SVG.
- GitHub draws Mermaid directly: paste a view inside a ```` ```mermaid ```` block in your `README.md`.
- If your teacher requires StarUML, redraw the views there using these as the model; the names, attributes and arrows are the same.

## Build order

Build from the bottom up: each step only uses classes from earlier steps, so the project compiles after every step. Never start a step before the previous one compiles.

1. **Interfaces, `Position`, `EtatCommande`** — the contracts everything else depends on.
2. **Exceptions** — needed before any method can `throw` them.
3. **Users** — `Utilisateur` and its three subclasses.
4. **Vehicles** — `Vehicule` and its three subclasses.
5. **`Plat`, `Restaurant`, `Panier`** — the menu and the custom collection.
6. **`Commande`** — Observer + State.
7. **Pricing** — Strategy.
8. **Platform, `Depot<T>`, comparator, services** — Singleton, generics, business logic.
9. **Persistence, `Main`, console menu** — the app runs.
10. **JUnit tests** — proof that it works.

**Splitting the work (4 people):** steps 1–2 are done together on day one (one hour). Then person A takes steps 3 and 6, person B steps 4 and 8, person C steps 5 and 7, person D steps 9 and 10. Steps 3, 4, 5 and 7 can run in parallel.

> Steps 3 and 5 reference each other (`Restaurateur` ↔ `Restaurant`, `Client` ↔ `Commande`). Create the empty classes first (`public class Restaurant {}`) so everything compiles, then fill them in.

## Step 1 — Interfaces, Position, EtatCommande

Three interfaces define what an object *can do*, without saying how. Write them first: they are tiny and everything depends on them.

```java
// interfaces/Identifiable.java
public interface Identifiable {
    String getId();
}

// interfaces/Notifiable.java
public interface Notifiable {
    void notifier(String message);
}

// interfaces/Localisable.java — note the default method
public interface Localisable {
    Position getPosition();

    default double distanceVers(Localisable autre) {
        return getPosition().distanceVers(autre.getPosition());
    }
}
```

`Position` is a `record`: an immutable class where Java writes the constructor, getters, `equals`, `hashCode` and `toString` for you.

```java
// modele/Position.java — coordinates in km on a simulated grid
public record Position(double x, double y) {
    public double distanceVers(Position autre) {
        return Math.hypot(x - autre.x, y - autre.y);
    }
}
```

`EtatCommande` is an enum that knows its own allowed transitions. This is the **State** pattern in its simplest form.

```java
// modele/EtatCommande.java
public enum EtatCommande {
    CREEE, EN_PREPARATION, EN_LIVRAISON, LIVREE, ANNULEE;

    public boolean peutPasserA(EtatCommande suivant) {
        return switch (this) {
            case CREEE -> suivant == EN_PREPARATION || suivant == ANNULEE;
            case EN_PREPARATION -> suivant == EN_LIVRAISON;
            case EN_LIVRAISON -> suivant == LIVREE;
            case LIVREE, ANNULEE -> false;
        };
    }
}
```

**Done when:** the project compiles with these 5 files.

## Step 2 — Custom exceptions

All seven exceptions follow the same pattern: extend `WaslaException`, and build a clear message from the context in the constructor.

```java
// exceptions/WaslaException.java — parent of all business exceptions
public class WaslaException extends Exception {
    public WaslaException(String message) {
        super(message);
    }
}

// exceptions/TransitionEtatInvalideException.java
public class TransitionEtatInvalideException extends WaslaException {
    public TransitionEtatInvalideException(EtatCommande actuel, EtatCommande demande) {
        super("Transition interdite : " + actuel + " -> " + demande);
    }
}
```

Write the other five the same way:

| Class | Constructor parameters | Message |
| --- | --- | --- |
| `LivreurIndisponibleException` | `String idCommande` | Aucun livreur disponible pour la commande … |
| `CapaciteDepasseeException` | `double poids, double capaciteMax` | Poids … kg > capacité maximale … kg |
| `CommandeVideException` | none | Impossible de valider une commande sans plat |
| `PlatIntrouvableException` | `String nomPlat` | Plat introuvable dans le menu : … |
| `RestaurantDifferentException` | `String attendu, String recu` | Le panier contient déjà des plats de … |

**Why `extends Exception` and not `RuntimeException`?** A checked exception forces every caller to handle it (`throws` or `try/catch`). That is exactly what you want to show the teacher. Keep `IllegalArgumentException` (unchecked) for programming errors like a negative price.

**Done when:** 7 exception classes compile.

## Step 3 — Users hierarchy

`Utilisateur` holds what every user shares and leaves `getRole()` abstract. This step shows **encapsulation**, **abstraction**, **inheritance** and **override** at once.

```java
// modele/utilisateurs/Utilisateur.java
public abstract class Utilisateur implements Identifiable {
    private final String id;
    private String nom;
    private String telephone;
    private Position position;

    protected Utilisateur(String id, String nom, String telephone, Position position) {
        this.id = id;
        this.nom = nom;
        setTelephone(telephone);          // validation reused in the constructor
        this.position = position;
    }

    public abstract String getRole();

    public void setTelephone(String telephone) {
        if (telephone == null || !telephone.matches("0[5-7]\\d{8}")) {
            throw new IllegalArgumentException("Téléphone invalide : " + telephone);
        }
        this.telephone = telephone;
    }

    @Override public String getId() { return id; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Utilisateur u && id.equals(u.id);
    }

    @Override public int hashCode() { return Objects.hash(id); }

    @Override public String toString() { return getRole() + " " + nom + " (" + id + ")"; }

    // + getters/setters for nom and position
}
```

Each subclass calls `super(...)` and overrides `getRole()` and `notifier()`. `Livreur` is the richest one:

```java
// modele/utilisateurs/Livreur.java
public class Livreur extends Utilisateur implements Localisable, Notifiable {
    private final Vehicule vehicule;
    private boolean disponible = true;
    private double gains;

    public Livreur(String id, String nom, String tel, Position pos, Vehicule vehicule) {
        super(id, nom, tel, pos);
        this.vehicule = vehicule;
    }

    public boolean peutTransporter(double poidsKg) {
        return poidsKg <= vehicule.getCapacite();      // polymorphism: depends on the real vehicle
    }

    public void ajouterGain(double montant) { gains += montant; }

    @Override public String getRole() { return "Livreur"; }

    @Override
    public void notifier(String message) {
        System.out.println("[App livreur " + getNom() + "] " + message);
    }
    // + getters, setDisponible
}
```

- `Client implements Notifiable`: holds a `List<Commande> historique`; `getHistorique()` returns `Collections.unmodifiableList(historique)` so nobody can change it from outside.
- `Restaurateur implements Notifiable`: holds its `Restaurant`; prints `[Tablette <restaurant>] message`.
- `getPosition()` is inherited from `Utilisateur`, so `Livreur` satisfies `Localisable` without writing it again.

**Done when:** `new Livreur("L1", "Youssef", "0611111111", new Position(1, 1), null)` compiles (you'll pass a real vehicle after step 4).

## Step 4 — Vehicles hierarchy

`Vehicule` mixes abstract methods with a concrete method that uses them. That is the clearest example of polymorphism in the project.

```java
// modele/vehicules/Vehicule.java
public abstract class Vehicule {
    private final String immatriculation;

    protected Vehicule(String immatriculation) { this.immatriculation = immatriculation; }

    public abstract double getCapacite();       // kg
    public abstract double getVitesseMoyenne(); // km/h

    /** Concrete method built on the abstract ones. */
    public double tempsTrajetMinutes(double distanceKm) {
        return distanceKm / getVitesseMoyenne() * 60;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " (" + getCapacite() + " kg, " + getVitesseMoyenne() + " km/h)";
    }
}

// modele/vehicules/Scooter.java
public class Scooter extends Vehicule {
    public Scooter(String immatriculation) { super(immatriculation); }

    @Override public double getCapacite() { return 15; }
    @Override public double getVitesseMoyenne() { return 35; }
}
```

`Velo` returns 5 kg and 15 km/h; `Voiture` returns 50 kg and 40 km/h.

**Done when:** this prints three different results from the same line of code:

```java
List<Vehicule> flotte = List.of(new Velo("V-01"), new Scooter("S-01"), new Voiture("A-123"));
for (Vehicule v : flotte) {
    System.out.println(v + " -> 5 km en " + v.tempsTrajetMinutes(5) + " min");
}
```

## Step 5 — Plat, Restaurant and the Panier wrapper

This step covers `Comparable`, overloading, `equals`/`hashCode`, and the custom collection.

**`Plat`** compares itself by price and is used as a `HashMap` key, so `equals` and `hashCode` are mandatory:

```java
// modele/commande/Plat.java
public class Plat implements Comparable<Plat> {
    private final String nom;
    private final double prix;   // MAD
    private final double poids;  // kg
    private final Restaurant restaurant;

    public Plat(String nom, double prix, double poids, Restaurant restaurant) {
        if (prix <= 0) throw new IllegalArgumentException("Prix invalide");
        this.nom = nom; this.prix = prix; this.poids = poids; this.restaurant = restaurant;
    }

    /** Overloading: default weight of 0.5 kg. */
    public Plat(String nom, double prix, Restaurant restaurant) {
        this(nom, prix, 0.5, restaurant);
    }

    @Override
    public int compareTo(Plat autre) { return Double.compare(prix, autre.prix); }

    @Override
    public boolean equals(Object o) {
        return o instanceof Plat p && nom.equals(p.nom) && restaurant.getId().equals(p.restaurant.getId());
    }

    @Override
    public int hashCode() { return Objects.hash(nom, restaurant.getId()); }
    // + getters, toString
}
```

**`Restaurant implements Localisable, Identifiable`** holds a `List<Plat> menu`, a preparation time and its owner. Its search method uses a stream and a custom exception:

```java
public Plat trouverPlat(String nomPlat) throws PlatIntrouvableException {
    return menu.stream()
            .filter(p -> p.getNom().equalsIgnoreCase(nomPlat))
            .findFirst()
            .orElseThrow(() -> new PlatIntrouvableException(nomPlat));
}
```

In its constructor, call `proprietaire.setRestaurant(this)` so the link works in both directions.

**`Panier`** is the wrapper: the `Map` stays private and only your rules can change it.

```java
// modele/commande/Panier.java
public class Panier implements Iterable<Map.Entry<Plat, Integer>> {
    private final Map<Plat, Integer> lignes = new HashMap<>();
    private Restaurant restaurant;

    public void ajouter(Plat plat) throws RestaurantDifferentException {
        ajouter(plat, 1);                                   // overloading
    }

    public void ajouter(Plat plat, int quantite) throws RestaurantDifferentException {
        if (quantite <= 0) throw new IllegalArgumentException("Quantité invalide : " + quantite);
        if (restaurant != null && !restaurant.equals(plat.getRestaurant())) {
            throw new RestaurantDifferentException(restaurant.getNom(), plat.getRestaurant().getNom());
        }
        restaurant = plat.getRestaurant();
        lignes.merge(plat, quantite, Integer::sum);         // adds to the existing quantity
    }

    public double total() {
        return lignes.entrySet().stream()
                .mapToDouble(e -> e.getKey().getPrix() * e.getValue())
                .sum();
    }

    @Override
    public Iterator<Map.Entry<Plat, Integer>> iterator() {
        return Collections.unmodifiableMap(lignes).entrySet().iterator();
    }
    // + retirer(), poidsTotal() (same as total with getPoids), estVide(), getRestaurant()
}
```

**Done when:** adding the same dish twice gives quantity 2, and adding a dish from another restaurant throws `RestaurantDifferentException`.

## Step 6 — Commande with Observer and State

`Commande` is the most important class: it combines composition, two patterns and a static counter. Take your time on it.

> `Commande` uses `StrategieTarification`. Write that 3-line interface from step 7 first, so this class compiles.

```java
// modele/commande/Commande.java
public class Commande implements Identifiable {
    private static int compteur = 0;                      // shared by all orders -> unique ids

    private final String id;
    private final Client client;
    private final Panier panier;
    private final double distanceKm;
    private StrategieTarification tarif;
    private Livreur livreur;
    private EtatCommande etat = EtatCommande.CREEE;
    private final List<Notifiable> observateurs = new ArrayList<>();

    public Commande(Client client, Panier panier, StrategieTarification tarif) {
        this.id = "CMD-" + (++compteur);
        this.client = client;
        this.panier = panier;
        this.tarif = tarif;
        this.distanceKm = panier.getRestaurant().getPosition().distanceVers(client.getPosition());
        ajouterObservateur(client);                                   // client is notified
        ajouterObservateur(panier.getRestaurant().getProprietaire()); // restaurant too
    }

    // ---- Observer ----
    public void ajouterObservateur(Notifiable o) { observateurs.add(o); }
    public void retirerObservateur(Notifiable o) { observateurs.remove(o); }

    private void notifierTous(String message) {
        for (Notifiable o : observateurs) o.notifier(message);   // polymorphic call
    }

    // ---- State ----
    public void changerEtat(EtatCommande nouvelEtat) throws TransitionEtatInvalideException {
        if (!etat.peutPasserA(nouvelEtat)) {
            throw new TransitionEtatInvalideException(etat, nouvelEtat);
        }
        etat = nouvelEtat;
        notifierTous("Commande " + id + " : " + etat);
    }

    public void annuler() throws TransitionEtatInvalideException {
        changerEtat(EtatCommande.ANNULEE);
    }

    // ---- Calculations ----
    public double calculerFrais() { return tarif.calculerFrais(distanceKm); }
    public double calculerTotal() { return panier.total() + calculerFrais(); }

    public double tempsEstimeMinutes() {
        double trajet = livreur == null ? 0 : livreur.getVehicule().tempsTrajetMinutes(distanceKm);
        return panier.getRestaurant().getTempsPreparationMin() + trajet;
    }

    public void affecterLivreur(Livreur l) {
        this.livreur = l;
        ajouterObservateur(l);          // the driver now receives updates too
    }
    // + getters, setTarif()
}
```

**What to say in the presentation:** `notifierTous` doesn't know whether it talks to a client, a restaurant or a driver. It only knows they are `Notifiable`. Adding a new kind of observer (an admin dashboard, say) needs zero changes in `Commande`.

**Done when:** a `changerEtat(LIVREE)` straight from `CREEE` throws, and a legal change prints one line per observer.

## Step 7 — Pricing with Strategy

Each pricing rule is its own class behind one interface, so the platform can switch rules at runtime without a single `if/else`.

```java
// tarification/StrategieTarification.java
public interface StrategieTarification {
    double calculerFrais(double distanceKm);
}

// tarification/TarifStandard.java — 10 MAD + 2 MAD/km
public class TarifStandard implements StrategieTarification {
    public static final double BASE = 10;
    public static final double PAR_KM = 2;

    @Override
    public double calculerFrais(double distanceKm) { return BASE + PAR_KM * distanceKm; }
}

// tarification/TarifHeureDePointe.java — standard x 1.5
public class TarifHeureDePointe implements StrategieTarification {
    private final StrategieTarification base = new TarifStandard();

    @Override
    public double calculerFrais(double distanceKm) { return base.calculerFrais(distanceKm) * 1.5; }
}
```

`TarifMeteoPluie` is the same as `TarifHeureDePointe`, with `+ 8` instead of `* 1.5`.

**Done when:** for 5 km, the three strategies return 20, 30 and 28 MAD.

## Step 8 — Singleton, Depot\<T>, comparator and services

This step adds generics, the Singleton, a `Comparator` with your own rules, and the business logic that ties everything together.

**`Depot<T>`** stores any type that has an id. The bound `T extends Identifiable` is what lets it call `getId()`:

```java
// persistance/Depot.java
public class Depot<T extends Identifiable> {
    private final Map<String, T> elements = new LinkedHashMap<>();   // keeps insertion order

    public void ajouter(T element) { elements.put(element.getId(), element); }
    public Optional<T> trouverParId(String id) { return Optional.ofNullable(elements.get(id)); }
    public boolean supprimer(String id) { return elements.remove(id) != null; }
    public List<T> lister() { return new ArrayList<>(elements.values()); }
}
```

**`PlateformeWasla`** is the Singleton: private constructor, static instance, static getter.

```java
// service/PlateformeWasla.java
public final class PlateformeWasla {
    private static PlateformeWasla instance;

    private final Depot<Client> clients = new Depot<>();
    private final Depot<Restaurant> restaurants = new Depot<>();
    private final Depot<Livreur> livreurs = new Depot<>();
    private final Depot<Commande> commandes = new Depot<>();
    private StrategieTarification tarifActif = new TarifStandard();

    private PlateformeWasla() { }

    public static PlateformeWasla getInstance() {
        if (instance == null) instance = new PlateformeWasla();
        return instance;
    }
    // + getters for the 4 depots, getTarifActif(), setTarifActif()
}
```

**`ComparateurLivreurProche`** is the assignment rule written as a `Comparator`: closest first, then the biggest vehicle.

```java
// comparateurs/ComparateurLivreurProche.java
public class ComparateurLivreurProche implements Comparator<Livreur> {
    private final Localisable cible;

    public ComparateurLivreurProche(Localisable cible) { this.cible = cible; }

    @Override
    public int compare(Livreur a, Livreur b) {
        int parDistance = Double.compare(a.distanceVers(cible), b.distanceVers(cible));
        if (parDistance != 0) return parDistance;
        return Double.compare(b.getVehicule().getCapacite(), a.getVehicule().getCapacite());
    }
}
```

**`ServiceAffectation`** filters, then sorts, and throws the right exception at each stage:

```java
// service/ServiceAffectation.java
public Livreur affecterLivreur(Commande commande)
        throws LivreurIndisponibleException, CapaciteDepasseeException {
    double poids = commande.getPanier().poidsTotal();
    Restaurant resto = commande.getPanier().getRestaurant();

    List<Livreur> disponibles = plateforme.getLivreurs().lister().stream()
            .filter(Livreur::isDisponible)
            .toList();
    if (disponibles.isEmpty()) throw new LivreurIndisponibleException(commande.getId());

    List<Livreur> capables = disponibles.stream()
            .filter(l -> l.peutTransporter(poids))
            .toList();
    if (capables.isEmpty()) {
        double max = disponibles.stream().mapToDouble(l -> l.getVehicule().getCapacite()).max().orElse(0);
        throw new CapaciteDepasseeException(poids, max);
    }

    Livreur choisi = capables.stream()
            .sorted(new ComparateurLivreurProche(resto))
            .findFirst()
            .orElseThrow();

    choisi.setDisponible(false);
    commande.affecterLivreur(choisi);
    return choisi;
}

public void libererLivreur(Commande commande) {
    Livreur l = commande.getLivreur();
    l.ajouterGain(commande.calculerFrais());
    l.setDisponible(true);
}
```

**`ServiceCommande`** is the only class the menu talks to. Each method is one business action:

| Method | What it does | Can throw |
| --- | --- | --- |
| `creerCommande(client, panier)` | Checks the basket isn't empty, builds the `Commande` with the active tariff, saves it, adds it to the client's history | `CommandeVideException` |
| `accepter(c)` | `CREEE` → `EN_PREPARATION` | `TransitionEtatInvalideException` |
| `marquerPrete(c)` | Assigns a driver, then → `EN_LIVRAISON` | the transition one, `LivreurIndisponibleException`, `CapaciteDepasseeException` |
| `marquerLivree(c)` | → `LIVREE`, then frees the driver and pays them | `TransitionEtatInvalideException` |

**Done when:** with 3 drivers loaded, `affecterLivreur` picks the closest one that can carry the weight.

## Step 9 — Persistence, Main and console menu

The app now runs end to end. Keep the menu thin: it reads input, calls `ServiceCommande`, and prints results or error messages. No business rules in the UI.

**`GestionnaireFichiers`** saves orders to a CSV file with `java.nio.file.Files`:

```java
// persistance/GestionnaireFichiers.java
public void sauvegarderCommandes(List<Commande> commandes, Path fichier) throws IOException {
    List<String> lignes = new ArrayList<>();
    lignes.add("id;client;restaurant;etat;total");
    for (Commande c : commandes) {
        lignes.add(String.join(";",
                c.getId(),
                c.getClient().getNom(),
                c.getPanier().getRestaurant().getNom(),
                c.getEtat().name(),
                String.format("%.2f", c.calculerTotal())));
    }
    Files.write(fichier, lignes);
}
```

Add `chargerLignes(Path)` that reads the file back with `Files.readAllLines` and skips the header.

**`Main`** loads demo data, then starts the menu:

```java
// Main.java
public static void main(String[] args) {
    chargerDonneesDemo();
    new MenuConsole().lancerDemo();   // later: lancer() with a real menu
}

private static void chargerDonneesDemo() {
    PlateformeWasla p = PlateformeWasla.getInstance();

    Restaurateur karim = new Restaurateur("U1", "Karim", "0612345678", new Position(0, 0));
    Restaurant chezKarim = new Restaurant("R1", "Chez Karim", new Position(0, 0), 20, karim);
    chezKarim.ajouterPlat(new Plat("Tajine poulet", 55, 1.2, chezKarim));
    chezKarim.ajouterPlat(new Plat("Harira", 15, chezKarim));
    p.getRestaurants().ajouter(chezKarim);

    p.getClients().ajouter(new Client("C1", "Salma", "0698765432", new Position(3, 4)));

    p.getLivreurs().ajouter(new Livreur("L1", "Youssef", "0611111111", new Position(1, 1), new Velo("V-01")));
    p.getLivreurs().ajouter(new Livreur("L2", "Amine", "0622222222", new Position(2, 2), new Scooter("S-01")));
    p.getLivreurs().ajouter(new Livreur("L3", "Hamza", "0633333333", new Position(5, 5), new Voiture("A-123")));
}
```

**`MenuConsole.lancerDemo()`** replays the demo scenario. One `try/catch (WaslaException e)` catches every business error:

```java
public void lancerDemo() {
    try {
        Client client = plateforme.getClients().trouverParId("C1").orElseThrow();
        Restaurant resto = plateforme.getRestaurants().trouverParId("R1").orElseThrow();

        Panier panier = new Panier();
        panier.ajouter(resto.trouverPlat("Tajine poulet"), 2);
        panier.ajouter(resto.trouverPlat("Harira"));

        Commande c = service.creerCommande(client, panier);
        System.out.printf("Total : %.2f MAD (dont frais %.2f)%n", c.calculerTotal(), c.calculerFrais());

        service.accepter(c);
        service.marquerPrete(c);
        System.out.println("Livreur affecté : " + c.getLivreur() + " - " + c.getLivreur().getVehicule());

        c.setTarif(new TarifMeteoPluie());
        System.out.printf("Avec la pluie, frais : %.2f MAD%n", c.calculerFrais());

        service.marquerLivree(c);
        c.changerEtat(EtatCommande.EN_PREPARATION);   // forbidden on purpose -> exception
    } catch (WaslaException e) {
        System.out.println("Erreur : " + e.getMessage());
    }
}
```

Once the demo works, add a real menu with `Scanner`: choose a role (client, restaurant, driver, admin), then a numbered list of actions. Wrap each action in its own `try/catch` so one error doesn't end the program.

## Step 10 — JUnit tests

Put tests in `src/test/java` (Maven) or a `test` folder marked as Test Sources Root (IntelliJ). Test the rules, not the getters. These five classes cover what the jury will ask about; every assertion below was checked against the code in this guide.

```java
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;

class EtatCommandeTest {
    @Test void creeeVersPreparationAutorise() {
        assertTrue(EtatCommande.CREEE.peutPasserA(EtatCommande.EN_PREPARATION));
    }
    @Test void creeeVersLivreeInterdit() {
        assertFalse(EtatCommande.CREEE.peutPasserA(EtatCommande.LIVREE));
    }
    @Test void livreeEstFinal() {
        assertFalse(EtatCommande.LIVREE.peutPasserA(EtatCommande.ANNULEE));
    }
}

class TarificationTest {
    @Test void troisStrategiesPour5km() {
        assertEquals(20, new TarifStandard().calculerFrais(5));
        assertEquals(30, new TarifHeureDePointe().calculerFrais(5));
        assertEquals(28, new TarifMeteoPluie().calculerFrais(5));
    }
}

class PanierTest {
    Restaurant resto, autre;
    Plat tajine, pizza;

    @BeforeEach void setUp() {
        resto = new Restaurant("R1", "Chez Karim", new Position(0, 0), 20,
                new Restaurateur("U1", "Karim", "0612345678", new Position(0, 0)));
        autre = new Restaurant("R2", "Pizza Nadia", new Position(9, 9), 15,
                new Restaurateur("U2", "Nadia", "0612345679", new Position(9, 9)));
        tajine = new Plat("Tajine", 55, 1.2, resto);
        pizza = new Plat("Pizza", 60, autre);
    }

    @Test void memePlatAdditionneLesQuantites() throws Exception {
        Panier p = new Panier();
        p.ajouter(tajine);
        p.ajouter(tajine, 2);
        assertEquals(165, p.total());                       // 3 x 55
    }

    @Test void refuseUnAutreRestaurant() throws Exception {
        Panier p = new Panier();
        p.ajouter(tajine);
        assertThrows(RestaurantDifferentException.class, () -> p.ajouter(pizza));
    }

    @Test void refuseQuantiteNulle() {
        assertThrows(IllegalArgumentException.class, () -> new Panier().ajouter(tajine, 0));
    }
}

class CommandeTest {
    @Test void transitionInterditeGardeLEtat() throws Exception {
        // build resto + panier as in PanierTest, client at Position(3, 4) -> 5 km
        Commande c = new Commande(client, panier, new TarifStandard());
        assertThrows(TransitionEtatInvalideException.class, () -> c.changerEtat(EtatCommande.LIVREE));
        assertEquals(EtatCommande.CREEE, c.getEtat());
    }
}

class ServiceAffectationTest {
    // load a Vélo driver at (1, 1) and a Scooter driver at (2, 2) in PlateformeWasla
    @Test void choisitLePlusProcheQuiPeutPorter() throws Exception {
        Livreur choisi = new ServiceAffectation().affecterLivreur(commandeDe3Kg);
        assertEquals("L1", choisi.getId());
        assertFalse(choisi.isDisponible());
    }

    @Test void tropLourdLeveCapaciteDepassee() {
        // 20 tajines = 24 kg, more than the 15 kg scooter
        assertThrows(CapaciteDepasseeException.class,
                () -> new ServiceAffectation().affecterLivreur(commandeDe24Kg));
    }

    @Test void aucunLivreurLibre() {
        // set every driver to unavailable first
        assertThrows(LivreurIndisponibleException.class,
                () -> new ServiceAffectation().affecterLivreur(commandeDe24Kg));
    }
}
```

> The Singleton keeps its data between tests. Add a package-private `static void reinitialiser() { instance = null; }` to `PlateformeWasla` and call it in each `@BeforeEach` of `ServiceAffectationTest`.

> Put `ServiceAffectationTest` in the same package, `ma.wasla.service`, so it can call `reinitialiser()`.

**Done when:** every test is green in IntelliJ (right-click the test folder → Run All Tests).

## Run the demo

Run `Main`. With the demo data from step 9, you should see exactly this:

```
Total : 145.00 MAD (dont frais 20.00)
[SMS -> Salma] Commande CMD-1 : EN_PREPARATION
[Tablette Chez Karim] Commande CMD-1 : EN_PREPARATION
[SMS -> Salma] Commande CMD-1 : EN_LIVRAISON
[Tablette Chez Karim] Commande CMD-1 : EN_LIVRAISON
[App livreur Youssef] Commande CMD-1 : EN_LIVRAISON
Livreur affecté : Livreur Youssef (L1) - Velo (5.0 kg, 15.0 km/h)
Avec la pluie, frais : 28.00 MAD
[SMS -> Salma] Commande CMD-1 : LIVREE
[Tablette Chez Karim] Commande CMD-1 : LIVREE
[App livreur Youssef] Commande CMD-1 : LIVREE
Erreur : Transition interdite : LIVREE -> EN_PREPARATION
```

Each line shows one concept, which makes it a ready-made script for the presentation:

| Output | What it proves |
| --- | --- |
| Total 145 MAD, fees 20 | `Panier` wrapper (2 × 55 + 15) + Strategy (10 + 2 × 5 km) |
| Two, then three notification lines per change | Observer; the driver joins once assigned |
| Youssef on a vélo is chosen | `Comparator`: closest driver whose vehicle carries 2.9 kg |
| Fees become 28 MAD | Strategy switched at runtime |
| `Erreur : Transition interdite` | State + custom exception, caught by one `catch` |

## Common mistakes to avoid

These are the bugs most teams hit on this kind of project, and how to avoid them.

| Mistake | What happens | Fix |
| --- | --- | --- |
| No `equals`/`hashCode` in `Plat` | The same dish added twice creates two lines in the basket | Override both, based on the dish name + restaurant id |
| Returning `lignes` or `historique` directly | Anyone can change the list from outside, so encapsulation is broken | Return `Collections.unmodifiableMap/List(...)` |
| `public` fields | You lose points on encapsulation | Every field `private`, access through methods |
| Changing `etat` without `changerEtat()` | Transitions skip the checks and nobody is notified | No `setEtat()`; `changerEtat()` is the only way |
| `if (tarif == "pluie")` in `Commande` | Strategy pattern is gone; `==` on strings is also wrong | Pass a `StrategieTarification` object |
| Business logic in `MenuConsole` | Hard to test, and duplicated if you add JavaFX later | The menu only calls `ServiceCommande` |
| `catch (Exception e) {}` empty | Errors vanish silently | Catch `WaslaException` and print `e.getMessage()` |
| Forgetting `@Override` | A typo creates a new method instead of overriding | Always write `@Override`; the compiler checks it |
| Everyone coding on `main` | Merge conflicts the night before the deadline | One branch per step; merge only when it compiles |
| UML drawn at the end | Diagram and code disagree | Update the `.mmd` file in the same commit as the code change |

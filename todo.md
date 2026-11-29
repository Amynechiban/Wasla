# Wasla — Project TODO

> Wasla, plateforme de livraison urbaine en Java, de la commande à la livraison, conçue selon les principes de la POO.

Tick each box (`[x]`) as you finish it. When every box is ticked, the project is complete.
Put this file at the root of your Git repo so the whole team can follow progress.

**Legend:** 🧱 abstract class · 🔌 interface · 🔢 enum · ⚠️ exception · ⭐ optional / bonus

---

## Phase 0 — Setup & design (week 1)

- [ ] Create the GitHub repo and add every team member
- [ ] Create the Java project (Java 17+), base package `ma.wasla`
- [ ] Add JUnit 5 to the project
- [ ] Create all packages (see structure at the bottom)
- [ ] Draw the use case diagram
- [ ] Draw the UML class diagram
- [ ] Draw the state diagram of `Commande`
- [ ] Get the UML validated by the teacher
- [ ] Assign each section below to a team member (write their name next to it)

---

## Phase 1 — Interfaces (`ma.wasla.interfaces`)

- [ ] 🔌 `Identifiable` — `String getId()`
- [ ] 🔌 `Notifiable` — `void notifier(String message)`
- [ ] 🔌 `Localisable` — `Position getPosition()` + `default double distanceVers(Localisable autre)`

---

## Phase 2 — Exceptions (`ma.wasla.exceptions`)

- [ ] ⚠️ `WaslaException extends Exception` — parent of all business exceptions
- [ ] ⚠️ `TransitionEtatInvalideException` — invalid state change (e.g. `CREEE` → `LIVREE`)
- [ ] ⚠️ `LivreurIndisponibleException` — no free driver can take the order
- [ ] ⚠️ `CapaciteDepasseeException` — order weight > vehicle capacity
- [ ] ⚠️ `CommandeVideException` — validating an order with no dish
- [ ] ⚠️ `PlatIntrouvableException` — dish not in the menu
- [ ] ⚠️ `RestaurantDifferentException` — dishes from 2 different restaurants in one basket
- [ ] Each exception has a clear message and a constructor that takes context (e.g. old state + new state)

---

## Phase 3 — Model: utility classes (`ma.wasla.modele`)

- [ ] `Position` — `x`, `y`, `distanceVers(Position p)` (can be a `record`)
- [ ] 🔢 `EtatCommande` — `CREEE`, `EN_PREPARATION`, `EN_LIVRAISON`, `LIVREE`, `ANNULEE`
    - [ ] `boolean peutPasserA(EtatCommande suivant)` — allowed transitions (State pattern)

---

## Phase 4 — Model: users (`ma.wasla.modele.utilisateurs`)

- [ ] 🧱 `Utilisateur implements Identifiable`
    - [ ] `private` fields: `id`, `nom`, `telephone`, `position`
    - [ ] getters/setters with validation (e.g. phone format)
    - [ ] `abstract String getRole()`
    - [ ] override `toString()`, `equals()`, `hashCode()`
- [ ] `Client extends Utilisateur implements Notifiable`
    - [ ] `List<Commande> historique`
    - [ ] override `notifier()` and `getRole()`
- [ ] `Restaurateur extends Utilisateur implements Notifiable`
    - [ ] owns one `Restaurant`
    - [ ] override `notifier()` and `getRole()`
- [ ] `Livreur extends Utilisateur implements Localisable, Notifiable`
    - [ ] `Vehicule vehicule`, `boolean disponible`, `double gains`, `List<Commande> livraisons`
    - [ ] `peutTransporter(double poids)`
    - [ ] override `notifier()` and `getRole()`
- [ ] ⭐ `Administrateur extends Utilisateur` — choose pricing strategy, view stats

---

## Phase 5 — Model: vehicles (`ma.wasla.modele.vehicules`)

- [ ] 🧱 `Vehicule`
    - [ ] `abstract double getCapacite()` (kg)
    - [ ] `abstract double getVitesseMoyenne()` (km/h)
    - [ ] concrete `double tempsTrajet(double distanceKm)` — uses the abstract methods
- [ ] `Velo extends Vehicule` — 5 kg, 15 km/h
- [ ] `Scooter extends Vehicule` — 15 kg, 35 km/h
- [ ] `Voiture extends Vehicule` — 50 kg, 40 km/h

---

## Phase 6 — Model: orders (`ma.wasla.modele.commande`)

- [ ] `Plat implements Comparable<Plat>`
    - [ ] `nom`, `prix`, `poids`, `Restaurant restaurant`
    - [ ] `compareTo()` — sort by price
    - [ ] override `equals()` + `hashCode()` (**required**: `Plat` is a `HashMap` key)
    - [ ] overloading: two constructors (with / without weight)
- [ ] `Restaurant implements Localisable, Identifiable`
    - [ ] `List<Plat> menu`, `int tempsPreparationMin`
    - [ ] `ajouterPlat()`, `supprimerPlat()`, `trouverPlat(String nom) throws PlatIntrouvableException`
- [ ] `Panier implements Iterable<Map.Entry<Plat, Integer>>` — **custom collection wrapper**
    - [ ] `private final Map<Plat, Integer> lignes` (never exposed directly)
    - [ ] `ajouter(Plat p)` and `ajouter(Plat p, int quantite)` (overloading)
    - [ ] rule: quantity > 0
    - [ ] rule: all dishes from the same restaurant → `RestaurantDifferentException`
    - [ ] `retirer()`, `total()`, `poidsTotal()`, `estVide()`
    - [ ] `iterator()` returns an unmodifiable view
- [ ] `Commande implements Identifiable`
    - [ ] `Panier panier`, `Client client`, `Livreur livreur`, `EtatCommande etat`, `StrategieTarification tarif`, `double distanceKm`
    - [ ] Observer: `List<Notifiable> observateurs`, `ajouterObservateur()`, `retirerObservateur()`
    - [ ] `changerEtat(EtatCommande e) throws TransitionEtatInvalideException` — checks + notifies
    - [ ] `annuler()` — only if state is `CREEE`
    - [ ] `calculerFrais()`, `calculerTotal()`, `tempsEstime()`

---

## Phase 7 — Pricing, Strategy pattern (`ma.wasla.tarification`)

- [ ] 🔌 `StrategieTarification` — `double calculerFrais(double distanceKm)`
- [ ] `TarifStandard` — 10 MAD + 2 MAD/km
- [ ] `TarifHeureDePointe` — standard × 1.5 (12h–14h, 19h–21h)
- [ ] `TarifMeteoPluie` — standard + 8 MAD

---

## Phase 8 — Comparison rules (`ma.wasla.comparateurs`)

- [ ] `ComparateurLivreurProche implements Comparator<Livreur>` — closest first, then biggest capacity
- [ ] ⭐ `ComparateurLivreurEquitable implements Comparator<Livreur>` — lowest earnings today first

---

## Phase 9 — Services (`ma.wasla.service`)

- [ ] `PlateformeWasla` — **Singleton**: holds lists of clients, restaurants, drivers, orders; active pricing strategy
- [ ] `ServiceCommande`
    - [ ] `creerCommande(Client, Panier) throws CommandeVideException`
    - [ ] `accepter()`, `marquerPrete()`, `marquerLivree()`
- [ ] `ServiceAffectation`
    - [ ] `affecterLivreur(Commande) throws LivreurIndisponibleException, CapaciteDepasseeException`
    - [ ] filter available drivers → filter by capacity → sort with the `Comparator`
    - [ ] driver becomes unavailable, then available again after delivery
- [ ] ⭐ `ServiceStatistiques` — orders today, revenue, best driver (use streams)

---

## Phase 10 — Persistence (`ma.wasla.persistance`)

- [ ] `Depot<T extends Identifiable>` — **generic class**: `ajouter`, `trouverParId`, `supprimer`, `lister`
- [ ] `GestionnaireFichiers` — save / load data (CSV or serialization)
- [ ] ⭐ `DepotSQLite` — same thing with JDBC + SQLite

---

## Phase 11 — User interface (`ma.wasla.ui`)

- [ ] `Main` — launches the app, loads demo data
- [ ] `MenuConsole` — menus for Client / Restaurateur / Livreur / Admin
- [ ] All exceptions are caught and shown as clear messages (the app never crashes)
- [ ] Demo data: 3 restaurants, 10 dishes, 4 drivers (1 vélo, 2 scooters, 1 voiture), 3 clients
- [ ] ⭐ JavaFX interface instead of the console

---

## Phase 12 — Value-add ⭐ (pick 1 or 2)

### Mode Ftour
- [ ] 🔌 `StrategiePlanification` — `LocalTime heureDepart(Commande c)`
- [ ] `LivraisonImmediate`, `LivraisonProgrammee`, `LivraisonFtour`
- [ ] Table of Maghrib times per city (hard-coded, no API)
- [ ] Compute when the restaurant must start cooking and when the driver must leave

### Commande collective (Composite pattern)
- [ ] 🔌 `ElementLivrable` — `double poidsTotal()`, `double calculerTotal()`
- [ ] `Commande` and `CommandeGroupee` both implement it
- [ ] `CommandeGroupee` contains a `List<Commande>`, one driver (car) delivers all of them
- [ ] `TarifPartage` — delivery fee split between the clients

### Other ideas
- [ ] `Adresse` + `PointDeRepere` (landmark-based addresses)
- [ ] 🔌 `MoyenPaiement` — `PaiementCash` (with change) / `PaiementCarte`

---

## Phase 13 — Tests (`src/test/java`)

- [ ] `EtatCommandeTest` — allowed and forbidden transitions
- [ ] `PanierTest` — quantities, same-restaurant rule, total, weight
- [ ] `TarificationTest` — each of the 3 strategies with known distances
- [ ] `ServiceAffectationTest` — closest driver chosen, capacity respected, no driver → exception
- [ ] `CommandeTest` — observers are notified on each state change
- [ ] All tests pass

---

## Phase 14 — Deliverables (week 5)

- [ ] Code cleaned up: no unused code, consistent French names
- [ ] Javadoc on main public classes and methods
- [ ] `README.md`: description, how to run, team members
- [ ] Final UML diagrams (use case, class, state) match the code
- [ ] Report (10–15 pages): context, design, OOP concepts with code examples, patterns, difficulties, screenshots
- [ ] Presentation slides (10–15 min)
- [ ] Demo rehearsed at least twice:
    1. client orders 2 dishes
    2. restaurant prepares
    3. system assigns a scooter driver
    4. notifications appear
    5. switch to rain pricing → fees change
    6. try a forbidden transition → exception shown

---

## Final check: OOP concepts covered

- [ ] Encapsulation — `private` fields everywhere, `Panier` hides its `Map`
- [ ] Inheritance — `Utilisateur` and `Vehicule` hierarchies
- [ ] Abstract classes — `Utilisateur`, `Vehicule`
- [ ] Interfaces — `Identifiable`, `Notifiable`, `Localisable`, `StrategieTarification`
- [ ] Polymorphism — `List<Vehicule>`, pricing strategy swapped at runtime
- [ ] Override — `getCapacite()`, `notifier()`, `toString()`, `equals()`, `hashCode()`, `compareTo()`
- [ ] Overloading — `Panier.ajouter()`, `Plat` constructors
- [ ] Enum — `EtatCommande`
- [ ] Custom exceptions — 7 classes under `WaslaException`
- [ ] Generics — `Depot<T extends Identifiable>`
- [ ] Collections — `List`, `Map`, `TreeMap`, custom `Iterable`
- [ ] Comparison rules — `Comparable<Plat>`, `Comparator<Livreur>`
- [ ] Design patterns — Strategy, Observer, State, Singleton (+ Composite if bonus)

---

## Package structure

```
ma.wasla
├── Main.java
├── interfaces/          Identifiable, Notifiable, Localisable
├── exceptions/          WaslaException + 6 exceptions
├── modele/
│   ├── Position, EtatCommande
│   ├── utilisateurs/    Utilisateur, Client, Restaurateur, Livreur, (Administrateur)
│   ├── vehicules/       Vehicule, Velo, Scooter, Voiture
│   └── commande/        Plat, Restaurant, Panier, Commande
├── tarification/        StrategieTarification, TarifStandard, TarifHeureDePointe, TarifMeteoPluie
├── comparateurs/        ComparateurLivreurProche, (ComparateurLivreurEquitable)
├── service/             PlateformeWasla, ServiceCommande, ServiceAffectation, (ServiceStatistiques)
├── persistance/         Depot<T>, GestionnaireFichiers
└── ui/                  MenuConsole
```

**Core project: 36 types** (2 abstract classes, 4 interfaces, 1 enum, 7 exceptions, 22 regular classes). Optional ⭐ classes and the value-add add 6 to 12 more.
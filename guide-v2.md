# Wasla: build guide v2

The steps match [todo-v2.md](todo-v2.md). For each class: what it has and what it must do. You write the code.

Unless stated otherwise, attributes are **private**, and you add a constructor and the getters you need.

## Step 1: Interfaces and base types

### `Position` (record)
A point on the map, in kilometres.
- **Attributes:** `x`, `y` (decimal numbers)
- **Functions:**
  - `distanceVers(Position)`: returns the straight-line distance to another position

### `Identifiable` (interface)
Anything that has an id.
- **Functions:**
  - `getId()`: returns the id as text

### `Notifiable` (interface)
Anyone who can receive a message.
- **Functions:**
  - `notifier(String message)`: receives a message, returns nothing

### `Localisable` (interface)
Anything that has a place on the map.
- **Functions:**
  - `getPosition()`: returns its position
  - `distanceVers(Localisable)`: **default** method, returns the distance between the two objects

### `EtatCommande` (enum)
The states of an order.
- **Values:** `CREEE`, `EN_PREPARATION`, `EN_LIVRAISON`, `LIVREE`, `ANNULEE`
- **Functions:**
  - `peutPasserA(EtatCommande)`: returns true only if the change is allowed

| From | Allowed next states |
|---|---|
| `CREEE` | `EN_PREPARATION`, `ANNULEE` |
| `EN_PREPARATION` | `EN_LIVRAISON` |
| `EN_LIVRAISON` | `LIVREE` |
| `LIVREE`, `ANNULEE` | none |

## Step 2: Exceptions

Each constructor builds a clear message and passes it to its parent.

| Class | Parent | Constructor receives | When it is thrown |
|---|---|---|---|
| `WaslaException` | `Exception` (currently `RuntimeException`, change it) | the message | empty basket, empty list |
| `TransitionEtatInvalideException` | `WaslaException` | current state, requested state | forbidden state change |
| `LivreurIndisponibleException` | `WaslaException` | order id | no driver can take the order |
| `RestaurantDifferentException` | `WaslaException` | expected and received restaurant names | two restaurants in one basket |

## Step 3: Vehicles

### `Vehicule` (abstract)
- **Functions:**
  - `getCapacite()`: abstract, maximum weight in kg
  - `getVitesseMoyenne()`: abstract, speed in km/h
  - `tempsTrajetMinutes(double distanceKm)`: **not** abstract, returns the travel time in minutes using the speed

### `Velo`, `Scooter`, `Voiture`
They extend `Vehicule` and only override the two abstract functions.

| Class | Capacity | Speed |
|---|---|---|
| `Velo` | 5 kg | 15 km/h |
| `Scooter` | 15 kg | 35 km/h |
| `Voiture` | 50 kg | 40 km/h |

## Step 4: Users

### `Utilisateur` (abstract)
Implements `Identifiable` and `Notifiable`.
- **Attributes:** `id`, `nom` (neither can change after creation)
- **Constructor:** refuses an empty id or name
- **Functions:**
  - `getRole()`: abstract, returns the role as text
  - `notifier(String)`: prints the role, the name and the message
  - `toString()`: shows the role, name and id

### `Client`
Extends `Utilisateur`, implements `Localisable`.
- **Attributes:** `position`
- **Functions:** overrides `getRole()` and `getPosition()`

### `Restaurateur`
Extends `Utilisateur`.
- **Functions:** overrides `getRole()`

### `Livreur`
Extends `Utilisateur`, implements `Localisable`.
- **Attributes:** `vehicule`, `position`, `disponible` (true at the start), `gains` (0 at the start)
- **Functions:**
  - overrides `getRole()` and `getPosition()`
  - `peutTransporter(double poids)`: true if the driver is available and the vehicle can carry the weight
  - `commencerLivraison()`: the driver becomes unavailable
  - `terminerLivraison(Position arrivee, double gain)`: the driver moves there, earns the amount and becomes available again

## Step 5: Restaurant, dishes and basket

### `Restaurant`
Implements `Identifiable` and `Localisable`.
- **Attributes:** `id`, `nom`, `position`, `proprietaire` (a `Restaurateur`), `menu` (a list of `Plat`, empty at the start)
- **Functions:**
  - overrides `getId()` and `getPosition()`
  - `ajouterPlat(Plat)`: adds a dish to the menu
  - `getMenu()`: returns a **copy** of the menu sorted by price; the original list must not be exposed

### `Plat`
Implements `Comparable<Plat>`.
- **Attributes:** `nom`, `prix`, `poids` (kg), `restaurant`
- **Constructors (overloading):**
  - one with all four values; refuses a price or weight that isn't positive
  - one without the weight, which uses 0.5 kg and reuses the first constructor
- **Functions:**
  - `compareTo(Plat)`: compares by price, then by name if the prices are equal
  - `equals()` and `hashCode()`: two dishes are the same if they have the same name and the same restaurant id (needed because `Plat` is a map key)
  - `toString()`: shows the name and the price

### `Panier`
- **Attributes:** `lignes`, a map linking each `Plat` to its quantity
- **Functions:**
  - `ajouter(Plat)`: adds one unit
  - `ajouter(Plat, int quantite)`: adds several units. Refuses a quantity of 0 or less, refuses a dish from another restaurant, and adds to the existing quantity if the dish is already there
  - `retirer(Plat)`: removes the dish
  - `estVide()`: true if there are no dishes
  - `total()`: sum of price x quantity
  - `poidsTotal()`: sum of weight x quantity
  - `getRestaurant()`: the restaurant of the dishes, or null if the basket is empty
  - `getLignes()`: the content in **read-only** form
  - `copie()`: returns a new basket with the same content

For wrong values (negative price, quantity 0, empty name), throw Java's `IllegalArgumentException`.

### `PanierTest`
Create a `test` folder next to `src`, mark it as **Test Sources Root** in IntelliJ, and add JUnit 5. Check:
- the total and the weight are correct
- a dish from a second restaurant is refused
- a quantity of 0 is refused

## Step 6: Pricing

### `StrategieTarification` (interface)
- **Functions:**
  - `calculerFrais(double distanceKm)`: returns the delivery fee in MAD

### `TarifStandard`
Implements the interface. Fee: 10 MAD plus 2 MAD per km.

### `TarifMeteoPluie`
Implements the interface. Fee: the standard fee plus 8 MAD. Reuse `TarifStandard` instead of rewriting its formula.

### `TarificationTest`
Check that 5 km costs 20 MAD with the standard price and 28 MAD with the rain price.

## Step 7: Order

### `Commande`
Implements `Identifiable`.
- **Attributes:**
  - `compteur`: static, used to number the orders
  - `id`: `CMD-1`, `CMD-2`, and so on
  - `client`, `panier`, `tarif` (a `StrategieTarification`)
  - `etat`: `CREEE` at the start
  - `livreur`: null until the delivery starts
- **Constructor:** receives the client, the basket and the price strategy. Refuses an empty basket and keeps a **copy** of it, so later changes don't affect the order
- **Private functions:**
  - `verifierTransition(EtatCommande)`: throws an exception if the change is forbidden
  - `changerEtat(EtatCommande)`: checks the transition, changes the state, then notifies the client, the restaurant owner and the driver (if there is one)
- **Public functions:**
  - `accepter()`: moves to `EN_PREPARATION`
  - `annuler()`: moves to `ANNULEE`
  - `demarrerLivraison(Livreur)`: checks the transition **first**, then saves the driver, makes them unavailable and moves to `EN_LIVRAISON`
  - `livrer()`: moves to `LIVREE`, then ends the driver's delivery at the client's position; the driver earns the delivery fee
  - `calculerFrais()`: fee for the distance between the restaurant and the client
  - `calculerTotal()`: basket total plus the fee
  - `getPoids()`, `getRestaurant()`: taken from the basket
  - `toString()`: shows the id, client, state, fee and total
- There is **no** public function to set the state directly

### `EtatCommandeTest`
Check every allowed change and at least three forbidden ones.

## Step 8: Platform

### `PlateformeWasla`
A normal class, created once in `Main`.
- **Attributes:** four lists (`clients`, `restaurants`, `livreurs`, `commandes`) and `tarifActif` (standard at the start)
- **Functions:**
  - `ajouter(...)`: three versions (overloading), for a client, a restaurant and a driver
  - `creerCommande(Client, Panier)`: creates the order with the active price, saves it and returns it
  - `marquerPrete(Commande)`: checks that the order can move to `EN_LIVRAISON`, finds a driver and starts the delivery
  - `trouverLivreur(Commande)`: **private**. Keeps the drivers who can carry the order and returns the one closest to the restaurant, using a `Comparator`. Throws an exception if there are none
  - `setTarifActif(StrategieTarification)`: changes the price for future orders
  - getters that return the lists in **read-only** form

## Step 9: Console

### `MenuConsole`
- **Attributes:** the platform, a `Scanner`
- **Functions:**
  - `lancer()`: shows the menu and repeats until the user quits. Catches `WaslaException` and prints its message
  - `executer(int choix)`: private, runs the chosen action
  - `commander()`: private, chooses a client, a restaurant, dishes and quantities, then creates the order
  - `lireEntier(String question, int min, int max)`: private, asks again until the number is valid, even if the user types letters
  - `choisir...()`: private, shows a numbered list and returns the chosen element. Throws a `WaslaException` if the list is empty

| Choice | Action |
|---|---|
| 1 | Create an order |
| 2 | Accept an order |
| 3 | Mark an order as ready |
| 4 | Mark an order as delivered |
| 5 | Cancel an order |
| 6 | Use the standard price |
| 7 | Use the rain price |
| 8 | List the orders |
| 0 | Quit |

### `Main`
- **Functions:**
  - `main`: creates the platform, adds the demo data and launches the menu

| Demo data | Values |
|---|---|
| Dar Tajine, at (0, 0) | Tajine 60 MAD 1 kg, Couscous 50 MAD 1.2 kg, Salade 20 MAD (default weight) |
| Pizza Medina, at (5, 5) | Margherita 45 MAD 0.8 kg, Royale 65 MAD 1 kg |
| Clients | Amine (3, 4), Sara (6, 2) |
| Drivers | Youssef, vélo (0, 1); Karim, scooter (1, 1); Nadia, voiture (6, 6) |

Give each restaurant its own owner.

## Step 10: Demo scenario

Restart the app and run these in order.

| Action | Expected result |
|---|---|
| Amine orders 2 tajines (standard price) | 120 + 20 delivery = **140 MAD** |
| Deliver it immediately | Error: forbidden transition |
| Accept it, then mark it ready | Youssef is chosen (closest, and 2 kg fits) |
| Deliver it | All three people are notified; Youssef earns 20 MAD |
| Switch to the rain price, Amine orders 2 tajines | 120 + 28 = **148 MAD** |
| Amine orders 6 tajines, accept, mark ready | Karim is chosen (6 kg is too heavy for the vélo) |
| Amine orders 100 tajines, accept, mark ready | Error: no driver available |
| Add a pizza to a basket of tajines | Error: different restaurant |

## OOP concepts to explain

| Concept | Where |
|---|---|
| Encapsulation | `Panier.lignes`, `Commande.changerEtat` |
| Inheritance and abstract classes | `Utilisateur`, `Vehicule` |
| Interfaces | `Localisable`, `StrategieTarification` |
| Polymorphism | `getCapacite()`, `calculerFrais()`, `getRole()` |
| Overriding | `toString`, `equals`, `hashCode`, `compareTo` |
| Overloading | `Panier.ajouter`, `Plat` constructors, `PlateformeWasla.ajouter` |
| Composition | `Commande` owns its copy of the `Panier` |
| Enum and record | `EtatCommande`, `Position` |
| Custom exceptions | `WaslaException` and its 3 children |
| Collections and comparison | `List`, `Map`, `Comparable<Plat>`, `Comparator<Livreur>` |
| Strategy pattern | `StrategieTarification` |

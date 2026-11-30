# Wasla: TODO v2

> Plateforme de livraison urbaine en Java, de la commande à la livraison.

27 types, all already created and empty. Do the steps in order: each one only needs the steps before it.
Each step has the same number in [guide-v2.md](guide-v2.md), which explains how to do it.

**Rule:** a step is finished when the project compiles and every box is ticked. Then commit.

## Step 0: Before coding
- [x] Create the packages and the empty classes
- [ ] Check the grading requirements with the teacher (are generics, files or certain patterns mandatory?)
- [ ] Draw the use case, class and state diagrams
- [ ] Get the UML validated
- [ ] Write a team member's name next to each step

## Step 1: Interfaces and base types
- [ ] `Position`: record with `x` and `y` (km), `distanceVers(Position)`
- [ ] `Identifiable`: `getId()`
- [ ] `Notifiable`: `notifier(String)`
- [ ] `Localisable`: `getPosition()`, default method `distanceVers(Localisable)`
- [ ] `EtatCommande`: 5 values and `peutPasserA(EtatCommande)`

## Step 2: Exceptions
- [ ] `WaslaException`: change `RuntimeException` to `Exception`
- [ ] `TransitionEtatInvalideException(EtatCommande actuel, EtatCommande demande)`
- [ ] `LivreurIndisponibleException(String idCommande)`
- [ ] `RestaurantDifferentException(String attendu, String recu)`

## Step 3: Vehicles
- [ ] `Vehicule`: abstract `getCapacite()` and `getVitesseMoyenne()`, concrete `tempsTrajetMinutes(double)`
- [ ] `Velo`: 5 kg, 15 km/h
- [ ] `Scooter`: 15 kg, 35 km/h
- [ ] `Voiture`: 50 kg, 40 km/h

## Step 4: Users
- [ ] `Utilisateur`: private `id` and `nom`, abstract `getRole()`, `notifier()`, `toString()`
- [ ] `Client`: adds `position`
- [ ] `Restaurateur`: only overrides `getRole()`
- [ ] `Livreur`: adds `vehicule`, `position`, `disponible`, `gains`
- [ ] `Livreur`: `peutTransporter()`, `commencerLivraison()`, `terminerLivraison()`

## Step 5: Restaurant, dishes and basket
- [ ] `Restaurant`: fields, `ajouterPlat()`, `getMenu()` sorted by price
- [ ] `Plat`: fields, two constructors (overloading)
- [ ] `Plat`: `compareTo()`, `equals()`, `hashCode()`
- [ ] `Panier`: private `Map<Plat, Integer>`, two `ajouter()` methods (overloading)
- [ ] `Panier`: reject quantity <= 0 and dishes from another restaurant
- [ ] `Panier`: `retirer()`, `estVide()`, `total()`, `poidsTotal()`, `getRestaurant()`
- [ ] `Panier`: `getLignes()` (read-only) and `copie()`
- [ ] Write `PanierTest`

## Step 6: Pricing
- [ ] `StrategieTarification`: `calculerFrais(double distanceKm)`
- [ ] `TarifStandard`: 10 MAD + 2 MAD/km
- [ ] `TarifMeteoPluie`: standard + 8 MAD
- [ ] Write `TarificationTest`

## Step 7: Order
- [ ] `Commande`: fields and constructor (rejects an empty basket)
- [ ] `changerEtat()`: private, checks the transition, then notifies
- [ ] `accepter()`, `annuler()`, `demarrerLivraison(Livreur)`, `livrer()`
- [ ] `calculerFrais()`, `calculerTotal()`, getters, `toString()`
- [ ] Write `EtatCommandeTest`

## Step 8: Platform
- [ ] `PlateformeWasla`: four private lists and `tarifActif`
- [ ] Three `ajouter()` methods (overloading) and `creerCommande()`
- [ ] `marquerPrete()` and private `trouverLivreur()`
- [ ] Read-only getters and `setTarifActif()`

## Step 9: Console
- [ ] `Main`: create the demo data (2 restaurants, 5 dishes, 2 clients, 3 drivers)
- [ ] `MenuConsole`: the menu loop and its 8 actions
- [ ] Typing letters or a wrong number never crashes the app
- [ ] Every `WaslaException` is shown as a clear message

## Step 10: Deliverables
- [ ] Run the full demo scenario from the guide
- [ ] All tests pass
- [ ] Update the UML so it matches the code
- [ ] Write `README.md`: description, how to run, team members
- [ ] Report and slides
- [ ] Every member can explain every class

## Only if you finish early (pick one)
- [ ] `TarifHeureDePointe`: standard x 1.5
- [ ] Save orders to a CSV file
- [ ] Statistics: number of orders, revenue, best driver

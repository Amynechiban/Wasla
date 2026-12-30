# Wasla

> An urban food delivery platform built in Java. Clients place orders, restaurants prepare them, and couriers deliver them.

Wasla is an object-oriented programming project. It models the full lifecycle of a food delivery order across three user roles. It has two interfaces, a **console application** and a **JavaFX desktop interface**, and both run on the same service layer. User accounts live in a **MySQL** database accessed through **JDBC**. The rest of the application state is kept with **Java serialization**.

---

## Table of contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Architecture](#architecture)
- [Getting started](#getting-started)
- [Running the application](#running-the-application)
- [Demo accounts](#demo-accounts)
- [Design highlights](#design-highlights)
- [Project structure](#project-structure)
- [Data storage](#data-storage)
- [Known limitations](#known-limitations)
- [Authors](#authors)

---

## Features

### Client
- Browse restaurants and their menus
- Build a cart and place an order. A cart can only contain dishes from one restaurant.
- See delivery fees calculated from the distance to the restaurant
- Track and cancel orders

### Restaurateur
- Manage the menu (add and remove dishes)
- Accept incoming orders and mark them as ready

### Courier (Livreur)
- See orders that are ready for pickup
- Take an order, if the vehicle can carry its weight
- Mark deliveries as completed and track earnings

### Platform
- Account creation and login for all three roles, checked against MySQL
- Unique usernames across the whole platform
- Data persists between sessions

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Desktop UI | JavaFX 21 |
| Database | MySQL 8, accessed via JDBC (`mysql-connector-j`) |
| Configuration | `dotenv-java` for database credentials |
| Persistence | Java object serialization (`wasla.saae`) |
| Build | Maven, Java Platform Module System (`module-info.java`) |

---

## Architecture

```
┌──────────────────────────┐   ┌──────────────────────────┐
│   Console UI  (Main)     │   │   JavaFX UI  (App)       │
│   MenuConsole,           │   │   Login / SignUp views   │
│   Identification         │   │                          │
└────────────┬─────────────┘   └─────────────┬────────────┘
             │                               │
             └───────────────┬───────────────┘
                             ▼
              ┌──────────────────────────────┐
              │  Service: PlateformeWasla    │  ← serialized to wasla.saae
              │  users, restaurants, orders  │
              └──────┬────────────────┬──────┘
                     │                │
                     ▼                ▼
        ┌────────────────────┐   ┌─────────────────────────┐
        │  Domain model      │   │  Data access: CompteDAO │
        │  modele/*          │   │  ConnexionDB            │
        └────────────────────┘   └────────────┬────────────┘
                                              ▼
                                 ┌─────────────────────────┐
                                 │  MySQL: wasla.comptes   │
                                 └─────────────────────────┘
```

- **The two interfaces share the same service.** Neither one contains business logic.
- **`CompteDAO` is the only class that contains SQL.**
- **Login is a two-step process.** MySQL validates the username, password and role. The platform then returns the matching domain object.

---

## Getting started

### Prerequisites

- **JDK 25** or newer
- **Maven** (bundled with IntelliJ IDEA)
- **MySQL Server 8** (MySQL Workbench recommended)

### 1. Clone the repository

```bash
git clone https://github.com/Amynechiban/Wasla.git
cd Wasla
```

### 2. Create the database

1. Open `sql/setup.sql` and replace `CHANGE_MOI` with a password of your choice.
2. Run the script **as root** in MySQL Workbench or the `mysql` client.

The script creates:
- the `wasla` database
- a dedicated `wasla_app` user that can only read and write rows (`SELECT`, `INSERT`, `UPDATE`, `DELETE`)
- the `comptes` table
- the demo accounts

Then put `CHANGE_MOI` back in the file so your password is never committed.

### 3. Configure the environment

Create a `.env` file at the project root. It is ignored by git.

```env
DB_URL=jdbc:mysql://localhost:3306/wasla
DB_USERNAME=wasla_app
DB_PASSWORD=the_password_from_step_2
```

### 4. Load the dependencies

In IntelliJ IDEA, open the **Maven** tool window and click **Reload All Maven Projects**.

---

## Running the application

MySQL must be running before you start either interface.

### Console: `ma.wasla.Main`

Run `src/ma/wasla/Main.java` from your IDE. The console offers **Login**, **Signup** and **Quit**. After you log in, you see the menu for your role.

### JavaFX: `ma.wasla.ui.App`

Run `src/ma/wasla/ui/App.java` from your IDE, or from the terminal:

```bash
mvn javafx:run
```

Log in or create an account through the window. After a successful login, the window closes and the session for your role continues in the console.

---

## Demo accounts

These accounts are created by `sql/setup.sql`, and by the demo data when `wasla.saae` does not exist.

| Role | Username | Password | Details |
|---|---|---|---|
| Client | `amine` | `amine123` | Position (0, 0) |
| Client | `sara` | `sara123` | Position (5, 5) |
| Restaurateur | `hassan` | `hassan123` | Dar Tajine |
| Restaurateur | `leila` | `leila123` | Pizza Medina |
| Livreur | `youssef` | `youssef123` | Bike (5 kg) |
| Livreur | `karim` | `karim123` | Scooter (15 kg) |
| Livreur | `omar` | `omar123` | Car (50 kg) |

---

## Design highlights

### Inheritance and polymorphism
`Utilisateur` is an abstract base class for `Client`, `Restaurateur` and `Livreur`. Each subclass defines its own `getRole()`. Vehicles follow the same pattern: `Vehicule` is abstract, and `Velo`, `Scooter` and `Voiture` each define their capacity and average speed.

### Interfaces
- `Identifiable`: every entity exposes a unique id.
- `Localisable`: anything with a position (clients, couriers, restaurants).
- `Notifiable`: users receive notifications as their orders progress.

`Position` is a Java **record** that calculates the distance between two points.

### Order lifecycle as a state machine
`EtatCommande` is an enum. Its `peutPasserA()` method defines which transitions are valid:

```
CREE ──► EN_PREPARATION ──► PRETE ──► EN_LIVRAISON ──► LIVREE
  │
  └──► ANNULEE
```

An invalid transition throws a `TransitionEtatInvalideException`. For example, an order cannot be delivered before it is ready.

### Strategy pattern for pricing
Delivery fees are calculated by a `StrategieTarification`:
- `TarifStandard`: 10 + 2 × distance
- `TarifMeteoPluie`: 18 + 2 × distance, for rainy weather

The platform can switch strategies at runtime without changing `Commande`.

### Business rules enforced by the model
- A cart (`Panier`) only accepts dishes from one restaurant. Otherwise it throws `RestaurantDifferentException`.
- A courier can only take an order their vehicle can carry. Otherwise it throws `LivreurIndisponibleException`.

### Custom exception hierarchy
All domain errors extend `WaslaException`, which is unchecked. This includes database failures, which are wrapped in `BaseDeDonneeException`, so the rest of the application never handles `SQLException`.

### Collections and generics
- `Panier` stores its lines in a `HashMap<Plat, Integer>` (dish → quantity). This relies on `Plat` overriding `equals` and `hashCode`.
- `Plat` implements `Comparable<Plat>`.
- Generic methods are bounded by `Identifiable`.
- Getters return unmodifiable views, so the internal collections cannot be changed from outside.

### Database access
- **DAO pattern:** all SQL is isolated in `CompteDAO`.
- **`PreparedStatement`** with bound parameters everywhere, which protects against SQL injection.
- **try-with-resources** closes every connection, statement and result set.
- **Least privilege:** the application connects as `wasla_app`, which cannot create, alter or drop tables.
- **Credentials kept out of the code:** they are loaded from an untracked `.env` file.

---

## Project structure

```
Wasla/
├── pom.xml
├── sql/
│   └── setup.sql                 Database, user, table and demo accounts
└── src/
    ├── module-info.java
    └── ma/wasla/
        ├── Main.java             Console entry point
        ├── db/                   JDBC connection and CompteDAO
        ├── demo/                 Demo data, read/write of wasla.saae
        ├── exceptions/           WaslaException and its subclasses
        ├── interfaces/           Identifiable, Localisable, Notifiable
        ├── modele/
        │   ├── commande/         Restaurant, Plat, Panier, Commande
        │   ├── utilisateurs/     Utilisateur, Client, Restaurateur, Livreur
        │   ├── vehicules/        Vehicule, Velo, Scooter, Voiture
        │   ├── EtatCommande.java
        │   └── Position.java
        ├── service/              PlateformeWasla
        ├── tarifications/        Pricing strategies
        └── ui/
            ├── App.java          JavaFX entry point
            ├── MenuConsole.java  Console menus for each role
            ├── Identification.java  Console signup
            └── views/            JavaFX login and signup screens
```

---

## Data storage

| What | Where | How |
|---|---|---|
| Accounts (username, password, role, name) | MySQL `wasla.comptes` | JDBC |
| Users, restaurants, menus, orders | `wasla.saae` | Java serialization |

Static ID counters are not serialized, so they are restored after loading (`reprendreCompteurs()`) to avoid duplicate ids. At startup, `enregistrerComptes()` copies any account that exists only in `wasla.saae` into MySQL.

**To reset the application:** delete `wasla.saae`, clear the `comptes` table, and rerun the inserts from `sql/setup.sql`. Reset both stores together, or they will no longer match.

---

## Known limitations

- Passwords are stored in plain text. They should be hashed, for example with BCrypt.
- Only accounts are stored in MySQL. Other data still relies on serialization.
- After login, the JavaFX interface hands over to the console. Role dashboards are not implemented in JavaFX yet.
- The rainy-weather pricing strategy exists in code but cannot be selected from the interface yet.

---

## Authors

- **Amine Chiban** ([@Amynechiban](https://github.com/Amynechiban))
- **Salah** ([@Saalahedd](https://github.com/Saalahedd))

*Developed as part of a first-year software engineering OOP course.*

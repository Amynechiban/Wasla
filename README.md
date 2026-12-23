# Wasla 🛵

A small food delivery app made for our OOP class. Clients order food, restaurants cook it, and delivery guys bring it. That's it.

Everything is saved in a file called `wasla.saae`, so your data is still there the next time you open the app.

## What you need

- Java 25 or newer
- Maven, if you want to run the JavaFX window from the terminal. IntelliJ handles it for you otherwise.

## Two ways to run it

### 1. Console version: `Main`

Run `src/ma/wasla/Main.java` from IntelliJ (green ▶ next to `main`).

You get a menu in the terminal:

```
1- Login
2- Signup
0- Quitter
```

Pick a role (Client, Restaurateur, Livreur), log in, and you land on that role's menu.

> Heads up: right now `Main` starts with `write(donneesDemo());`, which resets the data to the demo accounts **every time** you run it. Comment that line out if you want to keep your new accounts.

### 2. Window version: `App` (JavaFX)

Run `src/ma/wasla/ui/App.java` from IntelliJ, or from the terminal:

```
mvn javafx:run
```

You get a window where you can log in or create an account. Once you're logged in, the window closes and your menu continues in the console, the same as with `Main`.

## Demo accounts

If there's no `wasla.saae` yet, the app starts with these:

| Role | Username | Password |
|------|----------|----------|
| Client | `amine` | `amine123` |
| Client | `sara` | `sara123` |
| Restaurateur (Dar Tajine) | `hassan` | `hassan123` |
| Restaurateur (Pizza Medina) | `leila` | `leila123` |
| Livreur (vélo) | `youssef` | `youssef123` |
| Livreur (scooter) | `karim` | `karim123` |
| Livreur (voiture) | `omar` | `omar123` |

Want a fresh start? Just delete `wasla.saae`.

## What each role can do

**Client:** order food, see your orders, cancel an order.

**Restaurateur:** see your dishes, accept orders, mark them as ready, add or remove dishes.

**Livreur:** see the orders that are ready, pick one to deliver, mark it delivered, check your earnings.

## Project layout

```
src/ma/wasla/
├── Main.java          → console entry point
├── modele/            → the classes (users, restaurant, dishes, orders, vehicles)
├── service/           → PlateformeWasla, which holds all the data
├── exceptions/        → our custom errors
├── interfaces/        → shared interfaces (Localisable, Notifiable…)
├── tarifications/     → the different ways to calculate the price
└── ui/
    ├── App.java       → JavaFX entry point
    ├── MenuConsole    → the console menus
    ├── Identification → console signup
    └── views/         → the JavaFX screens (login, signup…)
```

## Team

Made by Amine & Salah.

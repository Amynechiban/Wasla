# Guide: JDBC + MySQL in Wasla (accounts only)

**Goal:** login and signup check usernames, passwords and roles in MySQL (`wasla.comptes`). Everything else stays serialized in `wasla.saae`.

**How the two are linked:** MySQL says *"this username + password + role is correct"*, then `PlateformeWasla` finds the Java object with that username in its lists.

```
LoginView / Main / Identification / SignUp views     (no change)
              │  call trouverClient, usernameExiste, ajouter…
              ▼
PlateformeWasla        → asks CompteDAO, then searches its lists
              │
              ▼
CompteDAO              → the only class with SQL in it
              │
              ▼
ConnexionDB            → opens a Connection using .env
              │
              ▼
MySQL  wasla.comptes
```

---

## ✅ Already done

- [x] MySQL database `wasla`, user `wasla_app`, table `comptes` with 7 accounts (I checked: it works)
- [x] `pom.xml`: `mysql-connector-j` 26.10.0 + `dotenv-java`
- [x] `.env` with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- [x] `BaseDeDonneeException`
- [x] `ConnexionDB.getConnexion()`: reads `.env` once and adds `e.getMessage()` to the error

---

## Part 1: Protect your password (2 minutes, do it now)

- [ ] **1.1** Open `.gitignore`. At the end, add a line with exactly `.env`.
- [ ] **1.2** Open `sql/setup.sql`. On line 7, replace your real password with `CHANGE_MOI`. The script has already been run, so it doesn't need the real one anymore.
- [ ] **1.3** Create a file `.env.example` at the project root with 3 lines: `DB_URL=jdbc:mysql://localhost:3306/wasla`, `DB_USERNAME=wasla_app` and `DB_PASSWORD=`, with the password left empty. Salah copies it to `.env` and fills it in.
- [ ] **1.4** *(optional but clearer)* In `module-info.java`, under `requires java.sql;`, add `requires mysql.connector.j;`. It works without it, because Java finds the driver by itself, but it shows that the project depends on MySQL.

**Check:** in IntelliJ's Commit tab, `.env` must no longer appear in the list of unversioned files.

---

## Part 2: The JDBC pattern you'll repeat in every method

Read this once. Every method in Part 3 follows these exact steps.

**The 5 JDBC objects/calls:**

| What | How you get it | What it is |
|---|---|---|
| `Connection` | `ConnexionDB.getConnexion()` | the open link to MySQL |
| `PreparedStatement` | `connection.prepareStatement(SQL)` | your SQL with `?` holes |
| fill a hole | `ps.setString(n, value)` | `n` starts at **1**, not 0 |
| read (SELECT) | `ps.executeQuery()` → gives a `ResultSet` | the rows found |
| write (INSERT/UPDATE/DELETE) | `ps.executeUpdate()` → gives an `int` | number of rows changed |

`rs.next()` moves to the next row and returns `true` if there is one. If you only want to know whether a row exists, `return rs.next();` is enough.

**The skeleton of every method, in order:**

1. Write the SQL in a `String` constant or local variable, with a `?` for every value.
2. Open a `try ( ... )` with **two** resources separated by `;`:
   - first, the `Connection` from `ConnexionDB.getConnexion()`
   - second, the `PreparedStatement` from `connection.prepareStatement(sql)`
3. Inside the try, call `setString` once per `?`, in order: 1, 2, 3…
4. **For a SELECT:** open a **second** try-with-resources inside the first, for the `ResultSet` from `executeQuery()`. Inside it, `return rs.next();`.
   **For an INSERT:** just call `executeUpdate()`.
5. Add `catch (SQLException e)` after the first try, and in it throw `new BaseDeDonneeException("<what failed> : " + e.getMessage())`.

**Why try-with-resources:** everything opened in `try ( ... )` is closed automatically at the end, even if there's an error. If you don't close connections, MySQL runs out of them after a while.

**Why `?` and never `"... WHERE username = '" + username + "'"`:** with concatenation, someone who types `' OR '1'='1` as a username logs in without a password. That's SQL injection. `?` + `setString` makes that impossible.

**Imports you'll need in CompteDAO:** `java.sql.Connection`, `java.sql.PreparedStatement`, `java.sql.ResultSet`, `java.sql.SQLException` and `ma.wasla.exceptions.BaseDeDonneeException`.

---

## Part 3: CompteDAO

### 3.0 Fix what you started

You currently have:
- a field `Connection connection = ConnexionDB.getConnexion();`
- a non-static method

Change two things:
- [ ] **Delete the `connection` field.** A field opens **one** connection when the object is created and never closes it. Each method opens its own connection in its try-with-resources (Part 2, step 2) instead.
- [ ] **Make every method `public static`.** That way you call `CompteDAO.usernameExiste(...)` without creating an object. That matters in Part 4, because `PlateformeWasla` is `Serializable` and must not hold a DAO or a connection.

### 3.1 `usernameExiste`

- [ ] **Signature:** `public static boolean usernameExiste(String username)`
- **SQL:** `SELECT 1 FROM comptes WHERE username = ?`
  - `SELECT 1` means "I don't need the columns, just tell me if a row exists".
- **Holes:** 1 → `username`
- **Type:** SELECT, so return `rs.next()`.
- **Error message:** `"Erreur verification username : "`

### 3.2 `verifierCompte`

- [ ] **Signature:** `public static boolean verifierCompte(String username, String password, String role)`
- **SQL:** `SELECT 1 FROM comptes WHERE username = ? AND password = ? AND role = ?`
- **Holes:** 1 → `username`, 2 → `password`, 3 → `role`
- **Type:** SELECT, so return `rs.next()`.
- **Error message:** `"Erreur verification compte : "`
- `role` must be exactly `"Client"`, `"Restaurateur"` or `"Livreur"`, the same strings `getRole()` returns.

### 3.3 `ajouterCompte`

- [ ] **Signature:** `public static void ajouterCompte(String username, String password, String role, String nom)`
- **SQL:** `INSERT IGNORE INTO comptes (username, password, role, nom) VALUES (?, ?, ?, ?)`
- **Holes:** 1 → `username`, 2 → `password`, 3 → `role`, 4 → `nom`
- **Type:** INSERT, so just call `executeUpdate()`. There's no `ResultSet` and no return.
- **Error message:** `"Erreur ajout compte : "`
- `IGNORE`: if the username already exists, MySQL skips the row instead of throwing an error. Part 5 needs this.

### ✔ Check Part 3

At the very start of `Main.main` (line 28, before `write(donneesDemo());`), temporarily add 4 lines that print:

| You print | Expected |
|---|---|
| `CompteDAO.verifierCompte("hassan", "hassan123", "Restaurateur")` | `true` |
| `CompteDAO.verifierCompte("hassan", "faux", "Restaurateur")` | `false` |
| `CompteDAO.verifierCompte("hassan", "hassan123", "Client")` | `false` |
| `CompteDAO.usernameExiste("amine")` | `true` |

Run `Main`, compare the output with the table, then **delete those 4 lines**.

If you get `BaseDeDonneeException ... Access denied`, the `.env` password doesn't match `setup.sql`. If you get `Communications link failure`, MySQL isn't running (Services → `MySQL80` → Start).

---

## Part 4: PlateformeWasla (`src/ma/wasla/service/PlateformeWasla.java`)

Add the import `ma.wasla.db.CompteDAO`. Don't add any field.

### 4.1 `trouverClient` (line 69)

- [ ] Keep the signature `public Client trouverClient(String username, String password)`.
- [ ] New body, in this order:
  1. `if` **not** `CompteDAO.verifierCompte(username, password, "Client")`, then `return null;`.
  2. Your `for (Client client : clients)` loop, but the `if` compares **only** `username.equals(client.getUsername())`. Remove the password part, because MySQL already checked it.
  3. After the loop, `return null;`. That's the case where the account is in MySQL but not in `wasla.saae`.

### 4.2 `trouverLivreur` (line 75)

- [ ] Same 3 steps, with `"Livreur"` and the `livreurs` list.

### 4.3 `trouverRestaurant` (line 81)

- [ ] Same 3 steps, with `"Restaurateur"`, the `restaurants` list, and `restaurant.getOwner().getUsername()` in the comparison.

### 4.4 `usernameExiste` (line 87)

- [ ] Delete the whole body (the 3 loops). Replace it with one line that returns `CompteDAO.usernameExiste(username)`.

### 4.5 The 3 `ajouter` methods (lines 39, 42, 45)

Keep the line that adds to the list, and **after it** add one call to `CompteDAO.ajouterCompte(...)`:

| Method | 1st arg (username) | 2nd (password) | 3rd (role) | 4th (nom) |
|---|---|---|---|---|
| `ajouter(Client client)` | `client.getUsername()` | `client.getPassword()` | `client.getRole()` | `client.getNom()` |
| `ajouter(Livreur livreur)` | `livreur.getUsername()` | `livreur.getPassword()` | `livreur.getRole()` | `livreur.getNom()` |
| `ajouter(Restaurant restaurant)` | `restaurant.getOwner().getUsername()` | `restaurant.getOwner().getPassword()` | `restaurant.getOwner().getRole()` | `restaurant.getOwner().getNom()` |

### 4.6 New method `enregistrerComptes`

- [ ] **Signature:** `public void enregistrerComptes()`
- [ ] **Body:** 3 `for` loops:
  - over `clients`: call `CompteDAO.ajouterCompte` with the same 4 args as the Client row of the 4.5 table
  - over `livreurs`: the Livreur row
  - over `restaurants`: the Restaurant row (through `getOwner()`)
- [ ] Put it after `reprendreCompteurs()`. It works the same way, looping over everything.

**Why:** users created as objects (by `donneesDemo` or before MySQL existed) are only in `wasla.saae`. This copies them to MySQL. `INSERT IGNORE` skips the ones already there.

---

## Part 5: Call `enregistrerComptes` at startup

- [ ] **5.1** `src/ma/wasla/Main.java`, line 31: right **after** `PlateformeWasla app = read();`, add `app.enregistrerComptes();`.
- [ ] **5.2** `src/ma/wasla/ui/App.java`, line 37: right **after** `this.stage = stage;`, add `platforme.enregistrerComptes();`.

**You don't touch:** `LoginView`, `Identification`, `MenuConsole` or the 3 SignUp views. They already call `trouverX`, `usernameExiste` and `ajouter`, which now go through MySQL.

### ✔ Check Parts 4–5

1. Run `Main` → Login → Restaurateur → `hassan` / `hassan123`. You should get the restaurant menu.
2. Run `Main` → Login → Client → `amine` / `faux`. It should be refused.
3. Run `Main` → Login → Livreur → `amine` / `amine123`. It should be refused (wrong role).
4. Run `App` → sign up a client `test1` / `test123` → log in with it. It should work.
5. In Workbench, run `SELECT * FROM wasla.comptes;`. `test1` should be there.
6. Run `App` → sign up with username `amine`. You should get "Ce username existe déjà."

---

## Part 6: Show a clean message when MySQL is off

Right now, if MySQL is stopped, a `BaseDeDonneeException` crashes with a stack trace. Catch it where the user is.

- [ ] **6.1 `Main.java`:** put the line `app.enregistrerComptes();` (from 5.1) inside a `try`. In `catch (BaseDeDonneeException e)`, print `e.getMessage()` and `return;` to quit `main`.
- [ ] **6.2 `App.java`:** same for `platforme.enregistrerComptes();` (from 5.2). In the `catch`, print the message and call `Platform.exit();` (import `javafx.application.Platform`) and `return;`.
- [ ] **6.3 `LoginView.java`:** wrap the whole `switch (role) { ... }` (around line 82) in a `try`. In `catch (BaseDeDonneeException ex)`, set `messageLabel` red with the text `"Base de données indisponible"` and `return;`. Use `ex`, not `e`, because `e` is already the button event.
- [ ] **6.4 The 3 SignUp views:** same idea around the `usernameExiste` check and the `ajouter` call, with the same red message.

### ✔ Check Part 6

Services → `MySQL80` → **Stop**. Run `Main`: you should get one clean message, not a stack trace. Run `App`: the same. Then **Start** MySQL again.

---

## Part 7 (optional): Stop saving passwords in `wasla.saae`

Do this only after Part 5 has run at least once, so everyone is in MySQL.

- [ ] **7.1** `src/ma/wasla/modele/utilisateurs/Utilisateur.java`, line 10: change `private String password;` to `private transient String password;`.

**Effect:** serialization skips `transient` fields, so passwords now live **only** in MySQL. After loading `wasla.saae`, `getPassword()` returns `null` for old users. That's fine, because login now goes through MySQL.

⚠️ After this, `enregistrerComptes()` sends `null` passwords for old users. That's harmless only because those usernames are already in MySQL, so `INSERT IGNORE` skips them. That's why Part 5 must have run at least once before this step.

---

## Things to remember

- **Reset everything:** delete `wasla.saae`, then in Workbench as root run `DELETE FROM wasla.comptes;` and rerun only the `INSERT IGNORE` part of `sql/setup.sql`. If you reset only one of the two, they'll be out of sync.
- `Main` line 28, `write(donneesDemo());`, resets `wasla.saae` on every run, but not MySQL. Users who signed up stay in MySQL without an object, so login answers "incorrect". Comment that line out when you're done testing.
- Salah's setup: MySQL installed → run `sql/setup.sql` as root with his own password → copy `.env.example` to `.env` and fill it in.

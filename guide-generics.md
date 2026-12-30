# Guide: genericity and data structures in PlateformeWasla

**Goal:** show two concepts in `PlateformeWasla`, the class that gets serialized:

1. **Genericity:** one generic method `chercher` replaces the 3 copied search loops.
2. **Data structure:** a FIFO queue (`Deque`) of ready orders, saved in `wasla.saae` with the rest.

Tick each box as you go. Each part ends with a **Check**.

Files you'll touch: `PlateformeWasla.java` and `MenuConsole.java`. Nothing else.

---

## Part 1: The generic method `chercher`

### Why

`trouverClient`, `trouverLivreur` and `trouverRestaurant` all end with the same loop: "go through the list and return the element whose username matches, or `null`". Only the **list** and the **condition** change. With generics, the list type becomes a parameter `T`. With `Predicate<T>`, the condition becomes a parameter you pass as a lambda.

### Vocabulary

| Term | Meaning |
|---|---|
| `<T>` before the return type | "this method works for any type, call it `T`" |
| `List<T>` | a list of that type |
| `Predicate<T>` | a functional interface from `java.util.function`, i.e. a condition on a `T` |
| `condition.test(x)` | runs the condition on `x` and returns `true` or `false` |
| `c -> c.getUsername().equals(username)` | a lambda: "given `c`, return true if its username matches" |

### Steps (`src/ma/wasla/service/PlateformeWasla.java`)

- [ ] **1.1** Add the import `java.util.function.Predicate` with the other `java.util` imports (lines 6–8).

- [ ] **1.2** Add a new **private** method, just before `trouverClient` (line 78):
  - **Signature:** `private <T> T chercher(List<T> liste, Predicate<T> condition)`
  - **Body:**
    1. a `for` loop over `liste`, with each element typed as `T`
    2. inside it: if `condition.test(element)` is true, **return** that element
    3. after the loop: `return null;`

- [ ] **1.3** In `trouverClient` (line 78):
  - Keep the first part as it is: the `if (!CompteDAO.verifierCompte(...)) return null;`.
  - **Delete** the `for` loop and the last `return null;` under it.
  - **Replace** them with one `return` that calls `chercher`:
    - 1st argument: `clients`
    - 2nd argument: the lambda `c -> c.getUsername().equals(username)`

- [ ] **1.4** `trouverLivreur` (line 87): the same, with
  - 1st argument: `livreurs`
  - lambda: `l -> l.getUsername().equals(username)`

- [ ] **1.5** `trouverRestaurant` (line 96): the same, with
  - 1st argument: `restaurants`
  - lambda: `r -> r.getOwner().getUsername().equals(username)`

**Notes:**
- The lambda uses `username`, the method's parameter. That's allowed because you never reassign it ("effectively final").
- You don't write `<Client>` when you call `chercher`. Java **infers** `T = Client` from `clients`.
- If you wrote `chercher(clients, l -> l.getVehicule()...)`, it wouldn't compile, because `T` is `Client` and a `Client` has no vehicle. That's the point of generics: type errors are caught at compile time.

### ✔ Check Part 1

1. Build (Ctrl+F9). There should be no errors.
2. Run `Main` → Login → Restaurateur → `hassan` / `hassan123`. You should get the restaurant menu.
3. Login → Client → `amine` / `amine123`. You should get the client menu.
4. Login → Livreur → `youssef` / `youssef123`. You should get the courier menu.
5. Login → Client → `amine` / `faux`. You should get "incorrect".

---

## Part 2: The FIFO queue of ready orders

### Why

Right now, every time a courier opens the menu, `MenuConsole` loops over **all** orders to find the ready ones (lines 235–240). A queue is the right data structure for this:
- The restaurant marks an order ready, and it goes to the **end** of the queue.
- Couriers see the **oldest** ready order first (FIFO: First In, First Out).
- When a courier takes an order, it **leaves** the queue.

### Vocabulary

| Term | Meaning |
|---|---|
| `Deque<E>` | "double-ended queue", an interface for a queue you can use at both ends |
| `ArrayDeque<E>` | the implementation of `Deque`. It's fast and `Serializable`. |
| `addLast(e)` | adds at the end (the back of the line) |
| `remove(e)` | removes that element, wherever it is in the queue |
| `List.copyOf(collection)` | a **read-only** `List` copy, in the same order |

### Steps in `src/ma/wasla/service/PlateformeWasla.java`

- [ ] **2.1** Add the imports `java.util.ArrayDeque` and `java.util.Deque`.

- [ ] **2.2** Under the `commandes` field (line 27), add a new field:
  - `private`, of type `Deque<Commande>`, named `commandesPretes`
  - initialized with `new ArrayDeque<>()`

- [ ] **2.3** `marquerPrete(Commande commande)` (line 64):
  - Keep `commande.marquerPrete();`.
  - **After** it, add the order to the end of the queue with `addLast`.
  - Order matters: if the transition is invalid, `marquerPrete()` throws first, and the order is never added.

- [ ] **2.4** `prendreCommande(Livreur livreur, Commande commande)` (line 68):
  - Keep the vehicle check and `commande.demarrerLivraison(livreur);`.
  - **After** them, remove `commande` from the queue with `remove`.
  - Order matters: if the vehicle is too small, the exception is thrown first and the order **stays** in the queue for another courier.

- [ ] **2.5** Add a getter at the bottom, with the others:
  - **Signature:** `public List<Commande> getCommandesPretes()`
  - **Body:** return `List.copyOf(commandesPretes)`.
  - It returns a `List`, not the `Deque`, so that `MenuConsole` can use `.get(index)` and **cannot** modify the real queue. That's the same idea as your `Collections.unmodifiableList` getters.

### Steps in `src/ma/wasla/ui/MenuConsole.java`

- [ ] **2.6** `sessionRestaurant`, **line 200**, case 4 "Marquer une commande prête":
  - Right now: `commandes.get(numCommandePret - 1).marquerPrete();`. It calls the order **directly**, so the platform never knows, and the queue would stay empty.
  - Change it to call **`app.marquerPrete(...)`** with `commandes.get(numCommandePret - 1)` as the argument.

- [ ] **2.7** `sessionLivreur`, **lines 235–240**:
  - **Delete** the line `List<Commande> commandesPretes = new ArrayList<>();` and the whole `for` loop under it (the one with `if (cmd.getEtat() == EtatCommande.PRETE)`).
  - **Replace** them with one line: a variable `List<Commande> commandesPretes` equal to `app.getCommandesPretes()`.
  - You keep the same variable name, so **cases 2 and 3 work without changes**.

- [ ] **2.8** If IntelliJ greys out the `EtatCommande` or `ArrayList` imports in `MenuConsole`, they're now unused. Remove them. Remove them **only if** they're grey, because they may still be used elsewhere in the file.

### ⚠️ 2.9 Delete `wasla.saae` once

- [ ] Delete `wasla.saae` before running the app.

**Why:** when Java **deserializes** an object, it doesn't call the constructor and **doesn't run field initializers**. Your current `wasla.saae` was saved before `commandesPretes` existed, so after loading, that field would be `null`, and the first `addLast` would crash with a `NullPointerException`.

When you delete the file, `read()` falls back to `donneesDemo()`, which creates a new `PlateformeWasla` with a real empty queue. MySQL doesn't change, so the accounts stay.

### ✔ Check Part 2

Use `App` for each role. It saves when the session ends, so the data carries over between roles.

1. Log in as **`amine`** and place **2 orders** at Dar Tajine (order A, then order B).
2. Log in as **`hassan`**. Accept both, then mark **A ready first, then B**. You should see "Commande prete" twice.
3. Log in as **`youssef`** → **2- Voir les commandes prêtes**. **A should be listed before B.**
4. Still as `youssef`, **3- Choisir une commande**: take **A**.
5. Log out and log in as **`karim`** → **2- Voir les commandes prêtes**. Only **B** should be listed.
   - That proves 3 things: A left the queue, the queue was **serialized** with the platform, and it was **reloaded** after the restart.
6. Bonus: give `youssef` (bike, 5 kg) an order heavier than 5 kg. He gets refused, and the order **stays** in the queue for `karim`.

---

## For the video (≈ 40 seconds)

**Part 1, show `chercher` and one `trouverX`:**
> "Instead of three copied loops, we wrote a generic method. `<T>` means it works for any type: Client, Livreur or Restaurant. The search condition is a `Predicate<T>` that we pass as a lambda. The compiler checks that the condition matches the list type."

**Part 2, show the field, `marquerPrete` and `prendreCommande`:**
> "Ready orders go into a FIFO queue, an `ArrayDeque`. The restaurant adds at the end, and couriers see the oldest one first. If a courier's vehicle is too small, the order stays in the queue. The queue is a field of `PlateformeWasla`, so it's serialized with the rest and survives a restart."

**Bonus point, the 2.9 trap:**
> "When we added this field, old save files became incompatible: deserialization doesn't run field initializers, so the field was `null`. It's a real limitation of Java serialization."

---

## Once it works

- Add to the README, under **Design highlights → Collections and generics**:
  - a generic method `<T> T chercher(List<T>, Predicate<T>)`
  - a FIFO queue `Deque<Commande>` of ready orders
- Send me "look now" and I'll compile and test it.

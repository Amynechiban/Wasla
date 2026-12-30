package ma.wasla.demo;

import ma.wasla.service.PlateformeWasla;

import java.io.*;

import static ma.wasla.demo.Demo.donneesDemo;

public class ReadnWrite {
    public static void write(PlateformeWasla app) {
        File file = new File("wasla.saae");
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(app);
        } catch (IOException e) {
            IO.println("Erreur de sauvegarde : " + e.getMessage());
        }
    }


    public static PlateformeWasla read() {
        File file = new File("wasla.saae");
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            PlateformeWasla app = (PlateformeWasla) in.readObject();
            app.reprendreCompteurs();
            return app;
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            IO.println("Fichier wasla.saae absent ou illisible : donnees de demo.");
            return donneesDemo();
        }
    }
}

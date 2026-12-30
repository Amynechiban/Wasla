package ma.wasla.db;

import ma.wasla.exceptions.BaseDeDonneeException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CompteDAO {

    public static boolean usernameExiste(String username) {
        String query = "SELECT 1 FROM comptes WHERE username = ?";
        try (Connection connection = ConnexionDB.getConnexion();
             PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, username);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new BaseDeDonneeException("Erreur verification username : " + e.getMessage());
        }
    }

    public static boolean verifierCompte(String username, String password, String role) {
        String query = "SELECT 1 FROM comptes WHERE username = ? AND password = ? AND role = ?";
        try (Connection connection = ConnexionDB.getConnexion();
             PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, role);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new BaseDeDonneeException("Erreur verification compte : " + e.getMessage());
        }
    }

    public static void ajouterCompte(String username, String password, String role, String nom) {
        String query = "INSERT IGNORE INTO comptes (username, password, role, nom) VALUES (?, ?, ?, ?)";
        try (Connection connection = ConnexionDB.getConnexion();
             PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, role);
            pst.setString(4, nom);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new BaseDeDonneeException("Erreur ajout compte : " + e.getMessage());
        }
    }
}
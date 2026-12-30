package ma.wasla.db;

import io.github.cdimascio.dotenv.Dotenv;
import ma.wasla.exceptions.BaseDeDonneeException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnexionDB {
    private static final Dotenv dotenv = Dotenv.load();

    public static Connection getConnexion(){
        String username = dotenv.get("DB_USERNAME");
        String password = dotenv.get("DB_PASSWORD");
        String url = dotenv.get("DB_URL");

        Connection connection = null;
        try  {
            connection = DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new BaseDeDonneeException("Connexion à la base impossible "+ e.getMessage());
        }
        return connection;
    }
}

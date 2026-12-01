package mg.gestion.patient.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Point d'acces JDBC. La configuration est lue dans db.properties (classpath).
 * Des valeurs par defaut sont utilisees si le fichier est absent.
 */
public final class Db {

    private static String url = "jdbc:mariadb://127.0.0.1:3307/gestion_patient?useUnicode=true&characterEncoding=utf8";
    private static String user = "root";
    private static String password = "";

    static {
        loadConfiguration();
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[Db] Driver MariaDB introuvable : " + e.getMessage());
        }
    }

    private Db() {
    }

    private static void loadConfiguration() {
        try (InputStream in = Db.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                System.out.println("[Db] db.properties absent : utilisation des valeurs par defaut.");
                return;
            }
            Properties properties = new Properties();
            properties.load(in);
            url = properties.getProperty("db.url", url);
            user = properties.getProperty("db.user", user);
            password = properties.getProperty("db.password", password);
        } catch (Exception e) {
            System.err.println("[Db] Lecture de db.properties impossible : " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}

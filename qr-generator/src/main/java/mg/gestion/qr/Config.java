package mg.gestion.qr;

import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Configuration du generateur. Ordre de recherche de config.properties :
 * 1. -Dconfig=chemin, 2. ./config.properties, 3. classpath /config.properties.
 * Des valeurs par defaut sont fournies pour un demarrage rapide.
 */
public final class Config {

    private final Properties properties = new Properties();

    private Config() {
    }

    public static Config load() {
        Config config = new Config();
        config.defaults();

        String explicit = System.getProperty("config");
        if (explicit != null && !explicit.trim().isEmpty()) {
            config.loadFile(Paths.get(explicit.trim()));
            return config;
        }

        Path local = Paths.get("config.properties");
        if (Files.isRegularFile(local)) {
            config.loadFile(local);
            return config;
        }

        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                config.properties.load(in);
                System.out.println("[Config] config.properties charge depuis le classpath.");
                return config;
            }
        } catch (Exception e) {
            System.err.println("[Config] Lecture du classpath impossible : " + e.getMessage());
        }

        System.out.println("[Config] Aucun config.properties : utilisation des valeurs par defaut.");
        return config;
    }

    private void defaults() {
        properties.setProperty("qr.root", "data");
        properties.setProperty("qr.size", "320");
        properties.setProperty("qr.contentMode", "url");
        properties.setProperty("qr.scanPage", "http://localhost:8081/patient.php");
        properties.setProperty("db.url", "jdbc:mariadb://127.0.0.1:3307/gestion_patient");
        properties.setProperty("db.user", "root");
        properties.setProperty("db.password", "");
        properties.setProperty("rabbit.host", "localhost");
        properties.setProperty("rabbit.port", "5672");
        properties.setProperty("rabbit.user", "admin");
        properties.setProperty("rabbit.password", "changez_moi");
        properties.setProperty("rabbit.queue", "patient.nouveau");
    }

    private void loadFile(Path path) {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            properties.load(reader);
            System.out.println("[Config] Charge : " + path.toAbsolutePath());
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de lire " + path, e);
        }
    }

    public String get(String key) {
        return properties.getProperty(key);
    }

    public int getInt(String key) {
        return Integer.parseInt(get(key).trim());
    }
}

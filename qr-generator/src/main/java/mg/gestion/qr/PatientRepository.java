package mg.gestion.qr;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lecture des patients directement en base via JDBC.
 */
public final class PatientRepository {

    private final Config config;

    public PatientRepository(Config config) {
        this.config = config;
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver MariaDB introuvable (verifiez lib/)", e);
        }
    }

    private Connection open() throws SQLException {
        return DriverManager.getConnection(
                config.get("db.url"), config.get("db.user"), config.get("db.password"));
    }

    public List<Patient> findAll() {
        String sql = "SELECT id, nom, prenom, sexe, date_naissance, telephone, adresse FROM patient ORDER BY id";
        List<Patient> patients = new ArrayList<>();
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                patients.add(map(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lecture des patients impossible", e);
        }
        return patients;
    }

    public Patient findById(int id) {
        String sql = "SELECT id, nom, prenom, sexe, date_naissance, telephone, adresse FROM patient WHERE id = ?";
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return map(resultSet);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lecture du patient " + id + " impossible", e);
        }
        return null;
    }

    private Patient map(ResultSet resultSet) throws SQLException {
        String dateNaissance = null;
        java.sql.Date date = resultSet.getDate("date_naissance");
        if (date != null) {
            dateNaissance = date.toLocalDate().toString();
        }
        return new Patient(
                resultSet.getInt("id"),
                resultSet.getString("nom"),
                resultSet.getString("prenom"),
                resultSet.getString("sexe"),
                dateNaissance,
                resultSet.getString("telephone"),
                resultSet.getString("adresse"));
    }
}

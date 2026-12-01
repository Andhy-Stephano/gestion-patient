package mg.gestion.patient.dao;

import mg.gestion.patient.model.Patient;
import mg.gestion.patient.util.Db;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acces JDBC a la table patient.
 */
public class PatientDao {

    public List<Patient> findAll() {
        String sql = "SELECT id, nom, prenom, sexe, date_naissance, telephone, adresse "
                + "FROM patient ORDER BY nom, prenom";
        List<Patient> patients = new ArrayList<>();
        try (Connection connection = Db.getConnection();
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
        String sql = "SELECT id, nom, prenom, sexe, date_naissance, telephone, adresse "
                + "FROM patient WHERE id = ?";
        try (Connection connection = Db.getConnection();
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

    public int insert(Patient patient) {
        String sql = "INSERT INTO patient (nom, prenom, sexe, date_naissance, telephone, adresse) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = Db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, patient);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    patient.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Creation du patient impossible", e);
        }
        return 0;
    }

    public void update(Patient patient) {
        String sql = "UPDATE patient SET nom = ?, prenom = ?, sexe = ?, date_naissance = ?, "
                + "telephone = ?, adresse = ? WHERE id = ?";
        try (Connection connection = Db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, patient);
            statement.setInt(7, patient.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Mise a jour du patient " + patient.getId() + " impossible", e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM patient WHERE id = ?";
        try (Connection connection = Db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Suppression du patient " + id + " impossible", e);
        }
    }

    private void bind(PreparedStatement statement, Patient patient) throws SQLException {
        statement.setString(1, patient.getNom());
        statement.setString(2, patient.getPrenom());
        statement.setString(3, patient.getSexe());
        statement.setDate(4, Date.valueOf(patient.getDateNaissance()));
        statement.setString(5, patient.getTelephone());
        statement.setString(6, patient.getAdresse());
    }

    private Patient map(ResultSet resultSet) throws SQLException {
        Patient patient = new Patient();
        patient.setId(resultSet.getInt("id"));
        patient.setNom(resultSet.getString("nom"));
        patient.setPrenom(resultSet.getString("prenom"));
        patient.setSexe(resultSet.getString("sexe"));
        Date dateNaissance = resultSet.getDate("date_naissance");
        if (dateNaissance != null) {
            patient.setDateNaissance(dateNaissance.toLocalDate());
        }
        patient.setTelephone(resultSet.getString("telephone"));
        patient.setAdresse(resultSet.getString("adresse"));
        return patient;
    }
}

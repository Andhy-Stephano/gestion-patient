package mg.gestion.patient.dao;

import mg.gestion.patient.model.Utilisateur;
import mg.gestion.patient.util.Db;
import mg.gestion.patient.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Acces JDBC a la table utilisateur (authentification).
 */
public class UtilisateurDao {

    /**
     * Retourne l'utilisateur si le login existe et que l'empreinte du mot de passe
     * correspond, sinon null.
     */
    public Utilisateur authenticate(String login, String password) {
        String sql = "SELECT id, login, mot_de_passe, role, patient_id "
                + "FROM utilisateur WHERE login = ?";
        try (Connection connection = Db.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, login);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                String expected = resultSet.getString("mot_de_passe");
                String provided = PasswordUtil.sha256(password == null ? "" : password);
                if (expected == null || !expected.equalsIgnoreCase(provided)) {
                    return null;
                }
                Utilisateur utilisateur = new Utilisateur();
                utilisateur.setId(resultSet.getInt("id"));
                utilisateur.setLogin(resultSet.getString("login"));
                utilisateur.setRole(resultSet.getString("role"));
                int patientId = resultSet.getInt("patient_id");
                utilisateur.setPatientId(resultSet.wasNull() ? null : patientId);
                return utilisateur;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Authentification impossible", e);
        }
    }
}

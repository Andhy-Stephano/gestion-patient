package mg.gestion.patient.model;

/**
 * Compte de la plateforme : login, mot de passe (empreinte) et role.
 * role = MEDECIN ou PATIENT. patient_id n'est renseigne que pour un patient.
 */
public class Utilisateur {

    private int id;
    private String login;
    private String motDePasse;
    private String role;
    private Integer patientId;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Integer getPatientId() {
        return patientId;
    }

    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }
}

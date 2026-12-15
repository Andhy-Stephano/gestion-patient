package mg.gestion.patient.model;

public class Medecin {
    private Integer id;
    private String nom;
    private String prenom;
    private String specialite;
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
    public String getNomComplet() { return (prenom == null ? "" : prenom) + " " + (nom == null ? "" : nom); }
}

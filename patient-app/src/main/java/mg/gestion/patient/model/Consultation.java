package mg.gestion.patient.model;

import java.time.LocalDateTime;

public class Consultation {
    private Integer id;
    private Integer patientId;
    private Integer medecinId;
    private Integer etablissementId;
    private LocalDateTime dateConsultation;
    private String motif;
    private String patientNom;
    private String medecinNom;
    private String etablissementNom;
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getPatientId() { return patientId; }
    public void setPatientId(Integer patientId) { this.patientId = patientId; }
    public Integer getMedecinId() { return medecinId; }
    public void setMedecinId(Integer medecinId) { this.medecinId = medecinId; }
    public Integer getEtablissementId() { return etablissementId; }
    public void setEtablissementId(Integer etablissementId) { this.etablissementId = etablissementId; }
    public LocalDateTime getDateConsultation() { return dateConsultation; }
    public void setDateConsultation(LocalDateTime dateConsultation) { this.dateConsultation = dateConsultation; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public String getPatientNom() { return patientNom; }
    public void setPatientNom(String patientNom) { this.patientNom = patientNom; }
    public String getMedecinNom() { return medecinNom; }
    public void setMedecinNom(String medecinNom) { this.medecinNom = medecinNom; }
    public String getEtablissementNom() { return etablissementNom; }
    public void setEtablissementNom(String etablissementNom) { this.etablissementNom = etablissementNom; }
}

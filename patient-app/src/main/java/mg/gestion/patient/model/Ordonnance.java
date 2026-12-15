package mg.gestion.patient.model;

import java.util.ArrayList;
import java.util.List;

public class Ordonnance {
    private Integer id;
    private Integer consultationId;
    private String notes;
    private List<OrdonnanceLigne> lignes = new ArrayList<>();
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getConsultationId() { return consultationId; }
    public void setConsultationId(Integer consultationId) { this.consultationId = consultationId; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<OrdonnanceLigne> getLignes() { return lignes; }
    public void setLignes(List<OrdonnanceLigne> lignes) { this.lignes = lignes; }
}

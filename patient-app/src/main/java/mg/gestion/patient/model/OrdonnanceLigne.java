package mg.gestion.patient.model;

public class OrdonnanceLigne {
    private Integer id;
    private Integer ordonnanceId;
    private Integer medicationId;
    private String medicationLibelle;
    private Integer matin;
    private Integer soir;
    private Integer dureeJours;
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getOrdonnanceId() { return ordonnanceId; }
    public void setOrdonnanceId(Integer ordonnanceId) { this.ordonnanceId = ordonnanceId; }
    public Integer getMedicationId() { return medicationId; }
    public void setMedicationId(Integer medicationId) { this.medicationId = medicationId; }
    public String getMedicationLibelle() { return medicationLibelle; }
    public void setMedicationLibelle(String medicationLibelle) { this.medicationLibelle = medicationLibelle; }
    public Integer getMatin() { return matin; }
    public void setMatin(Integer matin) { this.matin = matin; }
    public Integer getSoir() { return soir; }
    public void setSoir(Integer soir) { this.soir = soir; }
    public Integer getDureeJours() { return dureeJours; }
    public void setDureeJours(Integer dureeJours) { this.dureeJours = dureeJours; }
}

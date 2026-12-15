package mg.gestion.patient.model;

public class ConsultationParametre {
    private Integer id;
    private Integer consultationId;
    private Integer parametreId;
    private String parametreLibelle;
    private String unite;
    private Double valeur;
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getConsultationId() { return consultationId; }
    public void setConsultationId(Integer consultationId) { this.consultationId = consultationId; }
    public Integer getParametreId() { return parametreId; }
    public void setParametreId(Integer parametreId) { this.parametreId = parametreId; }
    public String getParametreLibelle() { return parametreLibelle; }
    public void setParametreLibelle(String parametreLibelle) { this.parametreLibelle = parametreLibelle; }
    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }
    public Double getValeur() { return valeur; }
    public void setValeur(Double valeur) { this.valeur = valeur; }
}

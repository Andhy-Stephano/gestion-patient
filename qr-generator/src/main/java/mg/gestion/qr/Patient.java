package mg.gestion.qr;

/**
 * Reference minimale d'un patient (identifiant + nom) pour la generation des QR.
 */
public record Patient(int id, String nom, String prenom) {

    public String nomComplet() {
        return (prenom == null ? "" : prenom) + " " + (nom == null ? "" : nom);
    }
}

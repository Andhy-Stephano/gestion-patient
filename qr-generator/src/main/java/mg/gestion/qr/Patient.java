package mg.gestion.qr;

/**
 * Informations du patient encodees dans le QR code (fiche hors ligne).
 */
public record Patient(int id, String nom, String prenom, String sexe,
                      String dateNaissance, String telephone, String adresse) {

    public String nomComplet() {
        return (prenom == null ? "" : prenom) + " " + (nom == null ? "" : nom);
    }

    public String ficheTexte() {
        String s = "M".equalsIgnoreCase(sexe) ? "Masculin" : "Feminin";
        String dn = dateNaissance == null ? "" : dateNaissance;
        if (dn.matches("\\d{4}-\\d{2}-\\d{2}")) {
            dn = dn.substring(8, 10) + "/" + dn.substring(5, 7) + "/" + dn.substring(0, 4);
        }
        return "FICHE PATIENT\n"
                + "ID : " + id + "\n"
                + "Nom : " + safe(nom) + "\n"
                + "Prenom : " + safe(prenom) + "\n"
                + "Sexe : " + s + "\n"
                + "Date de naissance : " + dn + "\n"
                + "Telephone : " + safe(telephone) + "\n"
                + "Adresse : " + safe(adresse);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}

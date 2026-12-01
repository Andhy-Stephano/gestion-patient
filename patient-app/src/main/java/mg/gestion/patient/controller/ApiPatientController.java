package mg.gestion.patient.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.gestion.framework.APIREST;
import mg.gestion.framework.Controller;
import mg.gestion.framework.RequestParam;
import mg.gestion.framework.UrlMapping;
import mg.gestion.patient.dao.PatientDao;
import mg.gestion.patient.model.Patient;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API JSON utilisee par la page PHP de scan (Sprint 2 prime).
 * Protegee par l'entete X-API-KEY (valeur definie dans web.xml).
 */
@Controller
public class ApiPatientController {

    private static final String ENTETE_CLE = "X-API-KEY";

    private final PatientDao patientDao = new PatientDao();

    @APIREST
    @UrlMapping("/api/patient/{id}")
    public Object patient(@RequestParam("id") String idSaisi,
            HttpServletRequest req, HttpServletResponse res) {
        String cleAttendue = req.getServletContext().getInitParameter("apiKey");
        String cleFournie = req.getHeader(ENTETE_CLE);
        if (cleAttendue == null || !cleAttendue.equals(cleFournie)) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return erreur(401, "Cle API invalide ou absente.");
        }

        int id;
        try {
            id = Integer.parseInt(idSaisi.trim());
        } catch (NumberFormatException e) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return erreur(400, "Identifiant de patient invalide.");
        }

        Patient patient = patientDao.findById(id);
        if (patient == null) {
            res.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return erreur(404, "Patient introuvable.");
        }

        Map<String, Object> reponse = new LinkedHashMap<>();
        reponse.put("id", patient.getId());
        reponse.put("nom", patient.getNom());
        reponse.put("prenom", patient.getPrenom());
        reponse.put("sexe", patient.getSexe());
        reponse.put("dateNaissance", patient.getDateNaissance());
        reponse.put("telephone", patient.getTelephone());
        reponse.put("adresse", patient.getAdresse());
        return reponse;
    }

    private Map<String, Object> erreur(int status, String message) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("status", status);
        corps.put("error", message);
        return corps;
    }
}

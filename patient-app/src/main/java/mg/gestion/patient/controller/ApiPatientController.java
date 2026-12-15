package mg.gestion.patient.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.gestion.framework.APIREST;
import mg.gestion.framework.Controller;
import mg.gestion.framework.RequestParam;
import mg.gestion.framework.UrlMapping;
import mg.gestion.patient.dao.PatientDao;
import mg.gestion.patient.model.Patient;
import mg.gestion.patient.service.ConsultationService;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class ApiPatientController {

    private static final String ENTETE_CLE = "X-API-KEY";
    private final PatientDao patientDao = new PatientDao();
    private final ConsultationService consultationService = new ConsultationService();

    @APIREST
    @UrlMapping("/api/patient/{id}")
    public Object patient(@RequestParam("id") String idSaisi,
            @RequestParam("annee") String annee,
            HttpServletRequest req, HttpServletResponse res) {
        String cleAttendue = req.getServletContext().getInitParameter("apiKey");
        String cleFournie = req.getHeader(ENTETE_CLE);
        if (cleAttendue == null || !cleAttendue.equals(cleFournie)) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return erreur(401, "Cle API invalide ou absente.");
        }

        if ("consultations".equalsIgnoreCase(idSaisi)) {
            String patientIdParam = req.getParameter("patientId");
            if (patientIdParam == null) patientIdParam = req.getParameter("idPatient");
            if (patientIdParam == null) {
                String q = req.getParameter("id");
                if (q != null && !q.equalsIgnoreCase("consultations")) patientIdParam = q;
            }
            Integer patientId = parseInt(patientIdParam);
            if (patientId == null) {
                res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return erreur(400, "Parametre id patient invalide. Utiliser ?patientId=1");
            }
            Integer anneeFiltre = parseInt(annee);
            if (anneeFiltre == null) anneeFiltre = parseInt(req.getParameter("annee"));
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("patientId", patientId);
            r.put("annee", anneeFiltre);
            r.put("consultations", consultationService.listerApi(patientId, anneeFiltre));
            return r;
        }

        Integer id = parseInt(idSaisi);
        if (id == null) {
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

    private Integer parseInt(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try { return Integer.parseInt(value.trim()); } catch (NumberFormatException e) { return null; }
    }

    private Map<String, Object> erreur(int status, String message) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("status", status);
        corps.put("error", message);
        return corps;
    }
}

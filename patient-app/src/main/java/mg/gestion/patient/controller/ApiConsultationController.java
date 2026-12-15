package mg.gestion.patient.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.gestion.framework.APIREST;
import mg.gestion.framework.Controller;
import mg.gestion.framework.RequestParam;
import mg.gestion.framework.UrlMapping;
import mg.gestion.patient.service.ConsultationService;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class ApiConsultationController {

    private static final String ENTETE_CLE = "X-API-KEY";
    private final ConsultationService consultationService = new ConsultationService();

    @APIREST
    @UrlMapping("/api/consultation")
    public Object detail(@RequestParam("id") String idParam,
            HttpServletRequest req, HttpServletResponse res) {
        String cleAttendue = req.getServletContext().getInitParameter("apiKey");
        String cleFournie = req.getHeader(ENTETE_CLE);
        if (cleAttendue == null || !cleAttendue.equals(cleFournie)) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return erreur(401, "Cle API invalide ou absente.");
        }

        Integer id = parseInt(idParam);
        if (id == null) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return erreur(400, "Identifiant de consultation invalide.");
        }

        Map<String, Object> detail = consultationService.detail(id);
        if (detail == null) {
            res.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return erreur(404, "Consultation introuvable.");
        }
        return detail;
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

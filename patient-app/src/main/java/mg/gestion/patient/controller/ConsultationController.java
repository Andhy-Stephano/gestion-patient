package mg.gestion.patient.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.gestion.framework.Authentified;
import mg.gestion.framework.Controller;
import mg.gestion.framework.HttpMethod;
import mg.gestion.framework.ModelAndView;
import mg.gestion.framework.MySession;
import mg.gestion.framework.RequestParam;
import mg.gestion.framework.UrlMapping;
import mg.gestion.patient.model.*;
import mg.gestion.patient.service.ConsultationService;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@Controller
public class ConsultationController {

    private final ConsultationService consultationService = new ConsultationService();

    @Authentified
    @UrlMapping("/consultations")
    public ModelAndView liste(@RequestParam("id") int patientId,
            @RequestParam("annee") String annee,
            MySession session, HttpServletRequest req, HttpServletResponse res) throws IOException {
        Utilisateur utilisateur = session.getAttribute("user", Utilisateur.class);
        if (estPatient(utilisateur) && (utilisateur.getPatientId() == null || utilisateur.getPatientId() != patientId)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Acces refuse");
            return null;
        }
        Patient patient = consultationService.patient(patientId);
        if (patient == null) { res.sendRedirect(req.getContextPath() + "/patients"); return null; }
        Integer anneeFiltre = parseInt(annee);
        List<Consultation> consultations = consultationService.listerParPatient(patientId, anneeFiltre);
        return new ModelAndView("consultations")
                .addAttribute("patient", patient)
                .addAttribute("consultations", consultations)
                .addAttribute("annee", anneeFiltre)
                .addAttribute("utilisateur", utilisateur);
    }

    @Authentified
    @UrlMapping("/consultations/detail")
    public ModelAndView detail(@RequestParam("id") int consultationId,
            MySession session, HttpServletRequest req, HttpServletResponse res) throws IOException {
        Utilisateur utilisateur = session.getAttribute("user", Utilisateur.class);
        Map<String, Object> detail = consultationService.detail(consultationId);
        if (detail == null) { res.sendRedirect(req.getContextPath() + "/patients"); return null; }
        @SuppressWarnings("unchecked")
        Map<String, Object> p = (Map<String, Object>) detail.get("patient");
        int patientId = (Integer) p.get("id");
        if (estPatient(utilisateur) && (utilisateur.getPatientId() == null || utilisateur.getPatientId() != patientId)) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Acces refuse");
            return null;
        }
        return new ModelAndView("consultation-detail")
                .addAttribute("detail", detail)
                .addAttribute("utilisateur", utilisateur);
    }

    @Authentified(roles = {"MEDECIN"})
    @UrlMapping("/consultations/new")
    public ModelAndView form(@RequestParam("patientId") String patientIdParam) {
        Integer patientId = parseInt(patientIdParam);
        return new ModelAndView("consultation-form")
                .addAttribute("patients", consultationService.patients())
                .addAttribute("medecins", consultationService.medecins())
                .addAttribute("etablissements", consultationService.etablissements())
                .addAttribute("parametres", consultationService.parametres())
                .addAttribute("medications", consultationService.medications())
                .addAttribute("patientId", patientId);
    }

    @Authentified(roles = {"MEDECIN"})
    @UrlMapping(value = "/consultations/save", methode = HttpMethod.POST)
    public ModelAndView save(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int patientId = Integer.parseInt(req.getParameter("patientId"));
            int medecinId = Integer.parseInt(req.getParameter("medecinId"));
            int etablissementId = Integer.parseInt(req.getParameter("etablissementId"));
            LocalDateTime date = LocalDateTime.parse(req.getParameter("dateConsultation"));
            String motif = req.getParameter("motif");

            Map<Integer, Double> valeurs = new LinkedHashMap<>();
            for (Parametre p : consultationService.parametres()) {
                String v = req.getParameter("param_" + p.getId());
                if (v != null && !v.trim().isEmpty()) valeurs.put(p.getId(), Double.parseDouble(v.trim().replace(',', '.')));
            }

            List<OrdonnanceLigne> lignes = new ArrayList<>();
            String[] medIds = req.getParameterValues("medicationId");
            String[] matins = req.getParameterValues("matin");
            String[] soirs = req.getParameterValues("soir");
            String[] durees = req.getParameterValues("dureeJours");
            if (medIds != null) {
                for (int i = 0; i < medIds.length; i++) {
                    Integer mid = parseInt(medIds[i]);
                    if (mid == null || mid <= 0) continue;
                    OrdonnanceLigne l = new OrdonnanceLigne();
                    l.setMedicationId(mid);
                    l.setMatin(parseInt(matins != null && i < matins.length ? matins[i] : "0"));
                    l.setSoir(parseInt(soirs != null && i < soirs.length ? soirs[i] : "0"));
                    l.setDureeJours(parseInt(durees != null && i < durees.length ? durees[i] : "0"));
                    lignes.add(l);
                }
            }
            String notes = req.getParameter("notes");
            consultationService.enregistrer(patientId, medecinId, etablissementId, date, motif, valeurs, notes, lignes);
            res.sendRedirect(req.getContextPath() + "/consultations?id=" + patientId);
            return null;
        } catch (Exception e) {
            return new ModelAndView("consultation-form")
                    .addAttribute("patients", consultationService.patients())
                    .addAttribute("medecins", consultationService.medecins())
                    .addAttribute("etablissements", consultationService.etablissements())
                    .addAttribute("parametres", consultationService.parametres())
                    .addAttribute("medications", consultationService.medications())
                    .addAttribute("erreur", "Enregistrement impossible: " + e.getMessage());
        }
    }

    private boolean estPatient(Utilisateur utilisateur) {
        return utilisateur != null && "PATIENT".equalsIgnoreCase(utilisateur.getRole());
    }
    private Integer parseInt(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try { return Integer.parseInt(value.trim()); } catch (NumberFormatException e) { return null; }
    }
}

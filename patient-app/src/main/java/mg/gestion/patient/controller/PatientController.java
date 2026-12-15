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
import mg.gestion.patient.dao.PatientDao;
import mg.gestion.patient.model.Patient;
import mg.gestion.patient.model.Utilisateur;
import mg.gestion.patient.util.RabbitPublisher;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;

/**
 * Sprint 1 : CRUD des patients.
 * - MEDECIN : voit tous les patients et peut creer / modifier / supprimer.
 * - PATIENT  : ne voit que sa propre fiche, en lecture seule.
 */
@Controller
public class PatientController {

    private final PatientDao patientDao = new PatientDao();

    @Authentified
    @UrlMapping("/patients")
    public ModelAndView liste(MySession session) {
        Utilisateur utilisateur = session.getAttribute("user", Utilisateur.class);
        List<Patient> patients;
        if (estPatient(utilisateur)) {
            Patient patient = utilisateur.getPatientId() == null
                    ? null : patientDao.findById(utilisateur.getPatientId());
            patients = patient == null ? Collections.emptyList() : Collections.singletonList(patient);
        } else {
            patients = patientDao.findAll();
        }
        return new ModelAndView("patients")
                .addAttribute("patients", patients)
                .addAttribute("utilisateur", utilisateur);
    }

    @Authentified(roles = {"MEDECIN"})
    @UrlMapping("/patients/new")
    public ModelAndView creation() {
        return new ModelAndView("formulaire")
                .addAttribute("patient", new Patient())
                .addAttribute("mode", "creation");
    }

    @Authentified(roles = {"MEDECIN"})
    @UrlMapping("/patients/edit")
    public ModelAndView modification(@RequestParam("id") int id,
            HttpServletRequest req, HttpServletResponse res) throws IOException {
        Patient patient = patientDao.findById(id);
        if (patient == null) {
            res.sendRedirect(req.getContextPath() + "/patients");
            return null;
        }
        return new ModelAndView("formulaire")
                .addAttribute("patient", patient)
                .addAttribute("mode", "modification");
    }

    @Authentified(roles = {"MEDECIN"})
    @UrlMapping(value = "/patients/save", methode = HttpMethod.POST)
    public ModelAndView enregistrer(Patient patient,
            HttpServletRequest req, HttpServletResponse res) throws IOException {
        String erreur = valider(patient);
        if (erreur != null) {
            String mode = patient.getId() > 0 ? "modification" : "creation";
            return new ModelAndView("formulaire")
                    .addAttribute("patient", patient)
                    .addAttribute("mode", mode)
                    .addAttribute("erreur", erreur);
        }
        if (patient.getId() > 0) {
            patientDao.update(patient);
        } else {
            patientDao.insert(patient);
            RabbitPublisher.publierNouveauPatient(patient.getId());
        }
        res.sendRedirect(req.getContextPath() + "/patients");
        return null;
    }

    @Authentified(roles = {"MEDECIN"})
    @UrlMapping(value = "/patients/delete", methode = HttpMethod.POST)
    public ModelAndView supprimer(@RequestParam("id") int id,
            HttpServletRequest req, HttpServletResponse res) throws IOException {
        patientDao.delete(id);
        res.sendRedirect(req.getContextPath() + "/patients");
        return null;
    }

    @Authentified
    @UrlMapping("/patients/qr")
    public ModelAndView qr(@RequestParam("id") int id, MySession session,
            HttpServletRequest req, HttpServletResponse res) throws IOException {
        Utilisateur utilisateur = session.getAttribute("user", Utilisateur.class);
        if (estPatient(utilisateur)) {
            Integer pid = utilisateur.getPatientId();
            if (pid == null || pid != id) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Acces refuse");
                return null;
            }
        }
        Patient patient = patientDao.findById(id);
        if (patient == null) {
            res.sendRedirect(req.getContextPath() + "/patients");
            return null;
        }
        Path image = cheminQr(id);
        return new ModelAndView("qr")
                .addAttribute("patient", patient)
                .addAttribute("utilisateur", utilisateur)
                .addAttribute("qrExiste", Files.exists(image));
    }

    @Authentified
    @UrlMapping("/patients/qr-image")
    public void qrImage(@RequestParam("id") int id, MySession session,
            HttpServletRequest req, HttpServletResponse res) throws IOException {
        Utilisateur utilisateur = session.getAttribute("user", Utilisateur.class);
        if (estPatient(utilisateur)) {
            Integer pid = utilisateur.getPatientId();
            if (pid == null || pid != id) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        }
        Path image = cheminQr(id);
        if (!Files.exists(image)) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND, "QR code introuvable. Generez-le (run.bat / consume.bat).");
            return;
        }
        res.setContentType("image/jpeg");
        res.setContentLengthLong(Files.size(image));
        try (OutputStream out = res.getOutputStream()) {
            Files.copy(image, out);
        }
    }

    private Path cheminQr(int id) {
        String root = System.getProperty("qr.root");
        if (root == null || root.trim().isEmpty()) {
            root = "D:/Mr_Naina/gestion-patient/data";
            try (java.io.InputStream in = getClass().getResourceAsStream("/db.properties")) {
                if (in != null) {
                    java.util.Properties p = new java.util.Properties();
                    p.load(in);
                    root = p.getProperty("qr.root", root);
                }
            } catch (Exception ignored) {
            }
        }
        return Paths.get(root.trim(), "patient", String.valueOf(id), "QRcode", id + "-QRcode.jpeg");
    }

    private boolean estPatient(Utilisateur utilisateur) {
        return utilisateur != null && "PATIENT".equalsIgnoreCase(utilisateur.getRole());
    }

    private String valider(Patient patient) {
        if (patient.getNom() == null || patient.getNom().trim().isEmpty()) {
            return "Le nom est obligatoire.";
        }
        if (patient.getPrenom() == null || patient.getPrenom().trim().isEmpty()) {
            return "Le prenom est obligatoire.";
        }
        if (patient.getSexe() == null
                || !("M".equals(patient.getSexe()) || "F".equals(patient.getSexe()))) {
            return "Le sexe doit etre M ou F.";
        }
        if (patient.getDateNaissance() == null) {
            return "La date de naissance est obligatoire.";
        }
        return null;
    }
}

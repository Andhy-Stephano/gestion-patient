package mg.gestion.patient.service;

import mg.gestion.patient.dao.*;
import mg.gestion.patient.model.*;
import mg.gestion.patient.util.Db;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;

public class ConsultationService {

    private final ConsultationDao consultationDao = new ConsultationDao();
    private final PatientDao patientDao = new PatientDao();
    private final MedecinDao medecinDao = new MedecinDao();
    private final EtablissementDao etablissementDao = new EtablissementDao();
    private final MedicationDao medicationDao = new MedicationDao();
    private final ParametreDao parametreDao = new ParametreDao();

    public List<Consultation> listerParPatient(int patientId, Integer annee) {
        return consultationDao.findByPatient(patientId, annee);
    }

    public Map<String, Object> detail(int consultationId) {
        Consultation c = consultationDao.findById(consultationId);
        if (c == null) return null;
        List<ConsultationParametre> params = consultationDao.findParametres(consultationId);
        Ordonnance ordonnance = consultationDao.findOrdonnance(consultationId);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("id", c.getId());
        r.put("dateConsultation", c.getDateConsultation() == null ? null : c.getDateConsultation().toString());
        r.put("motif", c.getMotif());
        Map<String, Object> patient = new LinkedHashMap<>();
        patient.put("id", c.getPatientId()); patient.put("nomComplet", c.getPatientNom());
        r.put("patient", patient);
        Map<String, Object> med = new LinkedHashMap<>();
        med.put("id", c.getMedecinId()); med.put("nomComplet", c.getMedecinNom());
        r.put("medecin", med);
        Map<String, Object> etab = new LinkedHashMap<>();
        etab.put("id", c.getEtablissementId()); etab.put("nom", c.getEtablissementNom());
        r.put("etablissement", etab);

        List<Map<String, Object>> pList = new ArrayList<>();
        for (ConsultationParametre cp : params) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("parametreId", cp.getParametreId());
            m.put("libelle", cp.getParametreLibelle());
            m.put("unite", cp.getUnite());
            m.put("valeur", cp.getValeur());
            pList.add(m);
        }
        r.put("parametres", pList);

        if (ordonnance == null) {
            r.put("ordonnance", null);
        } else {
            Map<String, Object> o = new LinkedHashMap<>();
            o.put("id", ordonnance.getId());
            o.put("notes", ordonnance.getNotes());
            List<Map<String, Object>> lignes = new ArrayList<>();
            for (OrdonnanceLigne l : ordonnance.getLignes()) {
                Map<String, Object> lm = new LinkedHashMap<>();
                lm.put("medicationId", l.getMedicationId());
                lm.put("medicament", l.getMedicationLibelle());
                lm.put("matin", l.getMatin());
                lm.put("soir", l.getSoir());
                lm.put("dureeJours", l.getDureeJours());
                lignes.add(lm);
            }
            o.put("lignes", lignes);
            r.put("ordonnance", o);
        }
        return r;
    }

    public List<Map<String, Object>> listerApi(int patientId, Integer annee) {
        List<Consultation> list = consultationDao.findByPatient(patientId, annee);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Consultation c : list) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("dateConsultation", c.getDateConsultation() == null ? null : c.getDateConsultation().toString());
            m.put("motif", c.getMotif());
            m.put("medecin", c.getMedecinNom());
            m.put("etablissement", c.getEtablissementNom());
            out.add(m);
        }
        return out;
    }

    public List<Patient> patients() { return patientDao.findAll(); }
    public List<Medecin> medecins() { return medecinDao.findAll(); }
    public List<Etablissement> etablissements() { return etablissementDao.findAll(); }
    public List<Medication> medications() { return medicationDao.findAll(); }
    public List<Parametre> parametres() { return parametreDao.findAll(); }
    public Patient patient(int id) { return patientDao.findById(id); }

    public int enregistrer(int patientId, int medecinId, int etablissementId, LocalDateTime dateConsultation,
                           String motif, Map<Integer, Double> valeursParametres,
                           String ordonnanceNotes, List<OrdonnanceLigne> lignes) {
        Connection c = null;
        try {
            c = Db.getConnection();
            c.setAutoCommit(false);
            Consultation cons = new Consultation();
            cons.setPatientId(patientId);
            cons.setMedecinId(medecinId);
            cons.setEtablissementId(etablissementId);
            cons.setDateConsultation(dateConsultation);
            cons.setMotif(motif);
            int consultationId = consultationDao.insertConsultation(c, cons);

            if (valeursParametres != null) {
                for (Map.Entry<Integer, Double> e : valeursParametres.entrySet()) {
                    if (e.getKey() != null && e.getValue() != null) {
                        consultationDao.insertParametre(c, consultationId, e.getKey(), e.getValue());
                    }
                }
            }

            boolean hasLigne = false;
            if (lignes != null) {
                for (OrdonnanceLigne l : lignes) {
                    if (l.getMedicationId() != null && l.getMedicationId() > 0) { hasLigne = true; break; }
                }
            }
            if (hasLigne || (ordonnanceNotes != null && !ordonnanceNotes.trim().isEmpty())) {
                int ordonnanceId = consultationDao.insertOrdonnance(c, consultationId, ordonnanceNotes);
                if (lignes != null) {
                    for (OrdonnanceLigne l : lignes) {
                        if (l.getMedicationId() == null || l.getMedicationId() <= 0) continue;
                        int matin = l.getMatin() == null ? 0 : l.getMatin();
                        int soir = l.getSoir() == null ? 0 : l.getSoir();
                        int duree = l.getDureeJours() == null ? 0 : l.getDureeJours();
                        consultationDao.insertLigne(c, ordonnanceId, l.getMedicationId(), matin, soir, duree);
                    }
                }
            }

            c.commit();
            return consultationId;
        } catch (Exception e) {
            if (c != null) try { c.rollback(); } catch (SQLException ignored) { }
            throw new RuntimeException("Enregistrement consultation impossible: " + e.getMessage(), e);
        } finally {
            if (c != null) try { c.setAutoCommit(true); c.close(); } catch (SQLException ignored) { }
        }
    }
}

package mg.gestion.patient.dao;

import mg.gestion.patient.model.*;
import mg.gestion.patient.util.Db;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class ConsultationDao {

    public List<Consultation> findByPatient(int patientId, Integer annee) {
        StringBuilder sql = new StringBuilder(
            "SELECT c.id, c.patient_id, c.medecin_id, c.etablissement_id, c.date_consultation, c.motif, " +
            "p.nom AS pnom, p.prenom AS pprenom, m.nom AS mnom, m.prenom AS mprenom, e.nom AS enom " +
            "FROM consultation c " +
            "JOIN patient p ON p.id=c.patient_id " +
            "JOIN medecin m ON m.id=c.medecin_id " +
            "JOIN etablissement e ON e.id=c.etablissement_id " +
            "WHERE c.patient_id=? ");
        if (annee != null) sql.append("AND YEAR(c.date_consultation)=? ");
        sql.append("ORDER BY c.date_consultation DESC, c.id DESC");
        List<Consultation> list = new ArrayList<>();
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setInt(1, patientId);
            if (annee != null) ps.setInt(2, annee);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException("Lecture consultations impossible", e); }
        return list;
    }

    public Consultation findById(int id) {
        String sql = "SELECT c.id, c.patient_id, c.medecin_id, c.etablissement_id, c.date_consultation, c.motif, " +
            "p.nom AS pnom, p.prenom AS pprenom, m.nom AS mnom, m.prenom AS mprenom, e.nom AS enom " +
            "FROM consultation c " +
            "JOIN patient p ON p.id=c.patient_id " +
            "JOIN medecin m ON m.id=c.medecin_id " +
            "JOIN etablissement e ON e.id=c.etablissement_id WHERE c.id=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return map(rs); }
        } catch (SQLException e) { throw new RuntimeException("Lecture consultation impossible", e); }
        return null;
    }

    public List<ConsultationParametre> findParametres(int consultationId) {
        String sql = "SELECT cp.id, cp.consultation_id, cp.parametre_id, cp.valeur, p.libelle, p.unite " +
            "FROM consultation_parametre cp JOIN parametre p ON p.id=cp.parametre_id " +
            "WHERE cp.consultation_id=? ORDER BY p.id";
        List<ConsultationParametre> list = new ArrayList<>();
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, consultationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ConsultationParametre cp = new ConsultationParametre();
                    cp.setId(rs.getInt("id"));
                    cp.setConsultationId(rs.getInt("consultation_id"));
                    cp.setParametreId(rs.getInt("parametre_id"));
                    cp.setValeur(rs.getDouble("valeur"));
                    cp.setParametreLibelle(rs.getString("libelle"));
                    cp.setUnite(rs.getString("unite"));
                    list.add(cp);
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public Ordonnance findOrdonnance(int consultationId) {
        String sql = "SELECT id, consultation_id, notes FROM ordonnance WHERE consultation_id=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, consultationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Ordonnance o = new Ordonnance();
                    o.setId(rs.getInt("id"));
                    o.setConsultationId(rs.getInt("consultation_id"));
                    o.setNotes(rs.getString("notes"));
                    o.setLignes(findLignes(o.getId()));
                    return o;
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return null;
    }

    public List<OrdonnanceLigne> findLignes(int ordonnanceId) {
        String sql = "SELECT ol.id, ol.ordonnance_id, ol.medication_id, ol.matin, ol.soir, ol.duree_jours, m.libelle " +
            "FROM ordonnance_ligne ol JOIN medication m ON m.id=ol.medication_id WHERE ol.ordonnance_id=? ORDER BY ol.id";
        List<OrdonnanceLigne> list = new ArrayList<>();
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, ordonnanceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrdonnanceLigne l = new OrdonnanceLigne();
                    l.setId(rs.getInt("id"));
                    l.setOrdonnanceId(rs.getInt("ordonnance_id"));
                    l.setMedicationId(rs.getInt("medication_id"));
                    l.setMedicationLibelle(rs.getString("libelle"));
                    l.setMatin(rs.getInt("matin"));
                    l.setSoir(rs.getInt("soir"));
                    l.setDureeJours(rs.getInt("duree_jours"));
                    list.add(l);
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public int insertConsultation(Connection c, Consultation cons) throws SQLException {
        String sql = "INSERT INTO consultation(patient_id, medecin_id, etablissement_id, date_consultation, motif) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cons.getPatientId());
            ps.setInt(2, cons.getMedecinId());
            ps.setInt(3, cons.getEtablissementId());
            ps.setTimestamp(4, Timestamp.valueOf(cons.getDateConsultation()));
            ps.setString(5, cons.getMotif());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) { cons.setId(keys.getInt(1)); return cons.getId(); } }
        }
        return 0;
    }

    public void insertParametre(Connection c, int consultationId, int parametreId, double valeur) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO consultation_parametre(consultation_id,parametre_id,valeur) VALUES (?,?,?)")) {
            ps.setInt(1, consultationId); ps.setInt(2, parametreId); ps.setDouble(3, valeur); ps.executeUpdate();
        }
    }

    public int insertOrdonnance(Connection c, int consultationId, String notes) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO ordonnance(consultation_id, notes) VALUES (?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, consultationId); ps.setString(2, notes); ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) return keys.getInt(1); }
        }
        return 0;
    }

    public void insertLigne(Connection c, int ordonnanceId, int medicationId, int matin, int soir, int dureeJours) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO ordonnance_ligne(ordonnance_id,medication_id,matin,soir,duree_jours) VALUES (?,?,?,?,?)")) {
            ps.setInt(1, ordonnanceId); ps.setInt(2, medicationId); ps.setInt(3, matin); ps.setInt(4, soir); ps.setInt(5, dureeJours); ps.executeUpdate();
        }
    }

    private Consultation map(ResultSet rs) throws SQLException {
        Consultation c = new Consultation();
        c.setId(rs.getInt("id"));
        c.setPatientId(rs.getInt("patient_id"));
        c.setMedecinId(rs.getInt("medecin_id"));
        c.setEtablissementId(rs.getInt("etablissement_id"));
        Timestamp ts = rs.getTimestamp("date_consultation");
        c.setDateConsultation(ts == null ? null : ts.toLocalDateTime());
        c.setMotif(rs.getString("motif"));
        c.setPatientNom((rs.getString("pprenom") == null ? "" : rs.getString("pprenom")) + " " + (rs.getString("pnom") == null ? "" : rs.getString("pnom")));
        c.setMedecinNom((rs.getString("mprenom") == null ? "" : rs.getString("mprenom")) + " " + (rs.getString("mnom") == null ? "" : rs.getString("mnom")));
        c.setEtablissementNom(rs.getString("enom"));
        return c;
    }
}

USE gestion_patient;

-- Patients de demonstration (id genere par la base, valeurs fixes ici
-- pour pouvoir associer un compte patient au patient n°1)
INSERT INTO patient (id, nom, prenom, sexe, date_naissance, telephone, adresse) VALUES
    (1, 'Rakoto',  'Andry',  'M', '1990-05-12', '0341122334', 'Antananarivo'),
    (2, 'Rabe',    'Soa',    'F', '1985-11-03', '0324455667', 'Toamasina'),
    (3, 'Randria', 'Miora',  'F', '2001-02-20', '0337788990', 'Fianarantsoa')
ON DUPLICATE KEY UPDATE nom = VALUES(nom);

-- Comptes de demonstration
--   medecin / medecin123   (role MEDECIN, voit tous les patients)
--   patient / patient123   (role PATIENT, lie au patient id=1)
-- Les mots de passe sont stockes en SHA-256 (demonstration).
--   SHA-256('medecin123') = cb5c00f334789faa10f6f1cdf0246b8c099bb649565031f1ff5d8b1e344aa762
--   SHA-256('patient123') = d4587ea9ead060c13fd994f21ecfa7926272a78854a2c20136b10a3c9e53e71e
INSERT INTO utilisateur (login, mot_de_passe, role, patient_id) VALUES
    ('medecin', 'cb5c00f334789faa10f6f1cdf0246b8c099bb649565031f1ff5d8b1e344aa762', 'MEDECIN', NULL),
    ('patient', 'd4587ea9ead060c13fd994f21ecfa7926272a78854a2c20136b10a3c9e53e71e', 'PATIENT', 1)
ON DUPLICATE KEY UPDATE mot_de_passe = VALUES(mot_de_passe), role = VALUES(role), patient_id = VALUES(patient_id);

-- =========================
-- Sprint 4 : donnees de demo
-- =========================

INSERT INTO etablissement (id, nom, adresse) VALUES
    (1, 'CSB Analakely', 'Antananarivo')
ON DUPLICATE KEY UPDATE nom = VALUES(nom), adresse = VALUES(adresse);

INSERT INTO medecin (id, nom, prenom, specialite) VALUES
    (1, 'Rasoa', 'Jean', 'Medecine generale')
ON DUPLICATE KEY UPDATE nom = VALUES(nom), prenom = VALUES(prenom), specialite = VALUES(specialite);

INSERT INTO medication (id, libelle) VALUES
    (1, 'Paracetamol'),
    (2, 'Amoxicilline'),
    (3, 'Ibuprofene')
ON DUPLICATE KEY UPDATE libelle = VALUES(libelle);

-- Tension = 2 valeurs (systolique / diastolique)
INSERT INTO parametre (id, libelle, unite) VALUES
    (1, 'Temperature', 'C'),
    (2, 'Tension systolique', 'mmHg'),
    (3, 'Tension diastolique', 'mmHg'),
    (4, 'Poids', 'kg'),
    (5, 'Pouls', 'bpm')
ON DUPLICATE KEY UPDATE libelle = VALUES(libelle), unite = VALUES(unite);

-- Consultation de demonstration (patient 1)
INSERT INTO consultation (id, patient_id, medecin_id, etablissement_id, date_consultation, motif) VALUES
    (1, 1, 1, 1, '2026-04-10 09:30:00', 'Fievre et maux de tete')
ON DUPLICATE KEY UPDATE date_consultation = VALUES(date_consultation), motif = VALUES(motif);

INSERT INTO consultation_parametre (consultation_id, parametre_id, valeur) VALUES
    (1, 1, 38.5),
    (1, 2, 120),
    (1, 3, 80),
    (1, 4, 68),
    (1, 5, 78)
ON DUPLICATE KEY UPDATE valeur = VALUES(valeur);

INSERT INTO ordonnance (id, consultation_id, notes) VALUES
    (1, 1, 'Repos et hydratation')
ON DUPLICATE KEY UPDATE notes = VALUES(notes);

INSERT INTO ordonnance_ligne (id, ordonnance_id, medication_id, matin, soir, duree_jours) VALUES
    (1, 1, 1, 1, 1, 5),
    (2, 1, 3, 1, 0, 3)
ON DUPLICATE KEY UPDATE matin = VALUES(matin), soir = VALUES(soir), duree_jours = VALUES(duree_jours);
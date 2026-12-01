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

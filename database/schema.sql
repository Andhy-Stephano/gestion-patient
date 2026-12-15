CREATE DATABASE IF NOT EXISTS gestion_patient
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestion_patient;

-- Table patient : etat civil, identifiant unique genere par la base
CREATE TABLE IF NOT EXISTS patient (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    nom            VARCHAR(100) NOT NULL,
    prenom         VARCHAR(100) NOT NULL,
    sexe           CHAR(1)      NOT NULL,
    date_naissance DATE         NOT NULL,
    telephone      VARCHAR(30),
    adresse        VARCHAR(255),
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_patient_sexe CHECK (sexe IN ('M', 'F'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table utilisateur : login / mot de passe (SHA-256) et role
--   role = 'MEDECIN' ou 'PATIENT'
--   patient_id : uniquement pour un utilisateur de role PATIENT
CREATE TABLE IF NOT EXISTS utilisateur (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    login         VARCHAR(50) NOT NULL UNIQUE,
    mot_de_passe  VARCHAR(64) NOT NULL,           -- empreinte SHA-256 (hex)
    role          VARCHAR(20) NOT NULL,           -- MEDECIN / PATIENT
    patient_id    INT NULL,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_utilisateur_patient
        FOREIGN KEY (patient_id) REFERENCES patient(id) ON DELETE SET NULL,
    CONSTRAINT chk_utilisateur_role CHECK (role IN ('MEDECIN', 'PATIENT'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================
-- Sprint 4 : consultations
-- =========================

CREATE TABLE IF NOT EXISTS etablissement (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nom     VARCHAR(150) NOT NULL,
    adresse VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS medecin (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    nom        VARCHAR(100) NOT NULL,
    prenom     VARCHAR(100) NOT NULL,
    specialite VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS medication (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    libelle VARCHAR(150) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS parametre (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    libelle VARCHAR(100) NOT NULL,
    unite   VARCHAR(30)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Table d'association : une consultation relie 1 patient, 1 medecin, 1 etablissement
CREATE TABLE IF NOT EXISTS consultation (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    patient_id        INT      NOT NULL,
    medecin_id        INT      NOT NULL,
    etablissement_id  INT      NOT NULL,
    date_consultation DATETIME NOT NULL,
    motif             VARCHAR(255),
    CONSTRAINT fk_consultation_patient
        FOREIGN KEY (patient_id) REFERENCES patient(id),
    CONSTRAINT fk_consultation_medecin
        FOREIGN KEY (medecin_id) REFERENCES medecin(id),
    CONSTRAINT fk_consultation_etablissement
        FOREIGN KEY (etablissement_id) REFERENCES etablissement(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Valeurs des parametres mesures lors d'une consultation
CREATE TABLE IF NOT EXISTS consultation_parametre (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    consultation_id INT NOT NULL,
    parametre_id    INT NOT NULL,
    valeur          DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_cp_consultation
        FOREIGN KEY (consultation_id) REFERENCES consultation(id) ON DELETE CASCADE,
    CONSTRAINT fk_cp_parametre
        FOREIGN KEY (parametre_id) REFERENCES parametre(id),
    CONSTRAINT uq_consultation_parametre UNIQUE (consultation_id, parametre_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Une seule ordonnance par consultation
CREATE TABLE IF NOT EXISTS ordonnance (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    consultation_id INT NOT NULL UNIQUE,
    notes           VARCHAR(255),
    CONSTRAINT fk_ordonnance_consultation
        FOREIGN KEY (consultation_id) REFERENCES consultation(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Lignes d'ordonnance : posologie par medicament
CREATE TABLE IF NOT EXISTS ordonnance_ligne (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    ordonnance_id INT NOT NULL,
    medication_id INT NOT NULL,
    matin         TINYINT NOT NULL DEFAULT 0,
    soir          TINYINT NOT NULL DEFAULT 0,
    duree_jours   INT     NOT NULL,
    CONSTRAINT fk_ligne_ordonnance
        FOREIGN KEY (ordonnance_id) REFERENCES ordonnance(id) ON DELETE CASCADE,
    CONSTRAINT fk_ligne_medication
        FOREIGN KEY (medication_id) REFERENCES medication(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
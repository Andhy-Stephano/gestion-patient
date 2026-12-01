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

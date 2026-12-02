-- Script d'initialisation de la base BiblioCampus (MySQL / InnoDB)
-- Peut être réexécuté à tout moment pour repartir sur un jeu de données propre.
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS biblio_campus;
CREATE DATABASE biblio_campus CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE biblio_campus;

-- Table adherent : héritage "Single Table" (Etudiant utilise niveau, Enseignant utilise departement)
CREATE TABLE adherent (
    matricule VARCHAR(10) NOT NULL PRIMARY KEY,
    type ENUM('ETUDIANT', 'ENSEIGNANT') NOT NULL,
    nom VARCHAR(50) NOT NULL,
    prenom VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    niveau VARCHAR(5) NULL,
    departement VARCHAR(60) NULL
) ENGINE = InnoDB;

-- Table document : héritage "Single Table" pour Livre, Memoire et Revue
CREATE TABLE document (
    code VARCHAR(10) NOT NULL PRIMARY KEY,
    type ENUM('LIVRE', 'MEMOIRE', 'REVUE') NOT NULL,
    titre VARCHAR(150) NOT NULL,
    annee INT NOT NULL,
    auteur VARCHAR(100) NULL,
    isbn VARCHAR(13) NULL UNIQUE,
    filiere VARCHAR(60) NULL,
    numero INT NULL,
    nb_exemplaires INT NOT NULL DEFAULT 1,
    exemplaires_disponibles INT NOT NULL DEFAULT 1,
    CONSTRAINT ck_exemplaires CHECK (
        nb_exemplaires >= 1 AND exemplaires_disponibles BETWEEN 0 AND nb_exemplaires
    )
) ENGINE = InnoDB;

-- Table emprunt : date_retour_effective à NULL signifie que l'emprunt est encore en cours
CREATE TABLE emprunt (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    matricule VARCHAR(10) NOT NULL,
    code_document VARCHAR(10) NOT NULL,
    date_emprunt DATE NOT NULL,
    date_retour_prevue DATE NOT NULL,
    date_retour_effective DATE NULL,
    CONSTRAINT fk_emprunt_adherent FOREIGN KEY (matricule) REFERENCES adherent (matricule),
    CONSTRAINT fk_emprunt_document FOREIGN KEY (code_document) REFERENCES document (code),
    CONSTRAINT ck_dates CHECK (date_retour_prevue >= date_emprunt)
) ENGINE = InnoDB;

-- Index utile pour accélérer la récupération des emprunts en cours d'un adhérent
CREATE INDEX idx_emprunt_en_cours ON emprunt (matricule, date_retour_effective);

-- ============================================================================
-- Jeu de données initial
-- ============================================================================

INSERT INTO adherent (matricule, type, nom, prenom, email, niveau, departement) VALUES
('E001', 'ETUDIANT', 'Diop', 'Awa', 'awa.diop@etu.campus.sn', 'L3', NULL),
('E002', 'ETUDIANT', 'Ndiaye', 'Moussa', 'moussa.ndiaye@etu.campus.sn', 'L3', NULL),
('E003', 'ETUDIANT', 'Fall', 'Fatou', 'fatou.fall@etu.campus.sn', 'M1', NULL),
('E004', 'ETUDIANT', 'Sow', 'Ibrahima', 'ibrahima.sow@etu.campus.sn', 'L2', NULL),
('P001', 'ENSEIGNANT', 'Sarr', 'Mamadou', 'mamadou.sarr@campus.sn', NULL, 'Génie Logiciel'),
('P002', 'ENSEIGNANT', 'Ba', 'Aïssatou', 'aissatou.ba@campus.sn', NULL, 'Réseaux et Télécoms');

INSERT INTO document (code, type, titre, annee, auteur, isbn, nb_exemplaires, exemplaires_disponibles) VALUES
('L001', 'LIVRE', 'Clean Code', 2008, 'Robert C. Martin', '9780132350884', 3, 1),
('L002', 'LIVRE', 'Effective Java', 2018, 'Joshua Bloch', '9780134685991', 2, 1),
('L003', 'LIVRE', 'Head First Design Patterns', 2020, 'Eric Freeman', '9781492078005', 2, 2),
('L004', 'LIVRE', 'Design Patterns', 1994, 'Erich Gamma', '9780201633610', 1, 0),
('L005', 'LIVRE', 'Refactoring', 2018, 'Martin Fowler', '9780134757599', 1, 0),
('L006', 'LIVRE', 'Introduction to Algorithms', 2022, 'Thomas H. Cormen', '9780262046305', 2, 2);

INSERT INTO document (code, type, titre, annee, auteur, filiere, nb_exemplaires, exemplaires_disponibles) VALUES
('M001', 'MEMOIRE', 'Application de gestion des inscriptions en ligne', 2025, 'Moustapha Gueye', 'Génie Logiciel', 1, 1),
('M002', 'MEMOIRE', 'Supervision d''un réseau de campus avec SNMP', 2024, 'Khady Mbaye', 'Réseaux et Télécoms', 1, 1);

INSERT INTO document (code, type, titre, annee, numero, nb_exemplaires, exemplaires_disponibles) VALUES
('R001', 'REVUE', 'Communications of the ACM', 2025, 11, 1, 1),
('R002', 'REVUE', 'IEEE Software', 2025, 6, 2, 2);

INSERT INTO emprunt (matricule, code_document, date_emprunt, date_retour_prevue, date_retour_effective) VALUES
('E001', 'L001', '2026-11-10', '2026-12-01', NULL),
('E001', 'L002', '2026-11-15', '2026-12-06', NULL),
('E002', 'L005', '2026-10-01', '2026-10-22', NULL),
('P001', 'L004', '2026-11-01', '2026-11-22', NULL),
('E003', 'M001', '2026-10-05', '2026-10-12', '2026-10-11'),
('E004', 'L001', '2026-09-15', '2026-10-06', '2026-10-10'),
('E002', 'L003', '2026-09-20', '2026-10-11', '2026-10-05'),
('E003', 'L001', '2026-11-20', '2026-12-11', NULL);

CREATE TABLE etudiants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    matricule VARCHAR(255) NOT NULL UNIQUE,
    nom VARCHAR(255) NOT NULL,
    prenom VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    telephone VARCHAR(255),
    filiere VARCHAR(255),
    niveau VARCHAR(255)
);

CREATE TABLE enseignants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    prenom VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    telephone VARCHAR(255),
    specialite VARCHAR(255)
);

CREATE TABLE entreprises (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    raison_sociale VARCHAR(255) NOT NULL,
    adresse VARCHAR(255),
    secteur_activite VARCHAR(255),
    email VARCHAR(255) UNIQUE,
    telephone VARCHAR(255),
    site_web VARCHAR(255)
);

CREATE TABLE stages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sujet VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    date_debut DATE NOT NULL,
    date_fin DATE NOT NULL,
    statut VARCHAR(255) NOT NULL,
    etudiant_id BIGINT NOT NULL,
    enseignant_id BIGINT NOT NULL,
    entreprise_id BIGINT NOT NULL,
    CONSTRAINT fk_stage_etudiant
        FOREIGN KEY (etudiant_id) REFERENCES etudiants(id),
    CONSTRAINT fk_stage_enseignant
        FOREIGN KEY (enseignant_id) REFERENCES enseignants(id),
    CONSTRAINT fk_stage_entreprise
        FOREIGN KEY (entreprise_id) REFERENCES entreprises(id)
);
CREATE TABLE reunions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    date_heure DATETIME NOT NULL,
    lieu VARCHAR(255),
    sujet VARCHAR(255) NOT NULL,
    compte_rendu VARCHAR(255),
    stage_id BIGINT NOT NULL,
    CONSTRAINT fk_reunion_stage
        FOREIGN KEY (stage_id) REFERENCES stages(id) ON DELETE CASCADE
);

CREATE TABLE observations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    date_observation DATE NOT NULL,
    contenu VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL,
    stage_id BIGINT NOT NULL,
    CONSTRAINT fk_observation_stage
        FOREIGN KEY (stage_id) REFERENCES stages(id) ON DELETE CASCADE
);

CREATE TABLE etapes_suivi (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titre VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    date_debut DATE NOT NULL,
    date_fin DATE,
    statut VARCHAR(255) NOT NULL,
    commentaire_validation VARCHAR(255),
    stage_id BIGINT NOT NULL,
    CONSTRAINT fk_etape_suivi_stage
        FOREIGN KEY (stage_id) REFERENCES stages(id) ON DELETE CASCADE
);

CREATE TABLE livrables (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titre VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    lien VARCHAR(255),
    date_depot DATE,
    date_limite DATE,
    statut VARCHAR(255) NOT NULL,
    stage_id BIGINT NOT NULL,
    CONSTRAINT fk_livrable_stage
        FOREIGN KEY (stage_id) REFERENCES stages(id) ON DELETE CASCADE
);

CREATE TABLE suivis (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stage_id BIGINT NOT NULL,
    type VARCHAR(30),
    titre VARCHAR(255),
    contenu VARCHAR(255),
    lien VARCHAR(255),
    date DATE,
    valide BOOLEAN NOT NULL,
    FOREIGN KEY (stage_id) REFERENCES stages(id) ON DELETE CASCADE
);

CREATE TABLE comptes (
    email VARCHAR(255) PRIMARY KEY,
    mot_de_passe VARCHAR(255) NOT NULL
);

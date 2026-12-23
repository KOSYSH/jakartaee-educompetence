CREATE TABLE apprenant (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL,
    filiere VARCHAR(120) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE competence (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL,
    libelle VARCHAR(150) NOT NULL,
    description TEXT,
    niveau_attendu INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_competence_code UNIQUE (code),
    CONSTRAINT ck_competence_niveau CHECK (niveau_attendu BETWEEN 1 AND 4)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE evaluation (
    id BIGINT NOT NULL AUTO_INCREMENT,
    apprenant_id BIGINT NOT NULL,
    competence_id BIGINT NOT NULL,
    niveau_obtenu INT NOT NULL,
    date_evaluation DATE NOT NULL,
    commentaire TEXT,
    PRIMARY KEY (id),
    INDEX ix_evaluation_bilan (apprenant_id, competence_id, date_evaluation, id),
    CONSTRAINT ck_evaluation_niveau CHECK (niveau_obtenu BETWEEN 1 AND 4),
    CONSTRAINT fk_evaluation_apprenant FOREIGN KEY (apprenant_id) REFERENCES apprenant (id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_evaluation_competence FOREIGN KEY (competence_id) REFERENCES competence (id)
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS account (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(60) NOT NULL,
    password_hash VARCHAR(60) NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BIT(1) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uq_account_username UNIQUE (username),
    CONSTRAINT ck_account_role CHECK (role IN ('ADMIN', 'ENSEIGNANT'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

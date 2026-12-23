SET NAMES utf8mb4;
START TRANSACTION;

INSERT INTO apprenant (id, nom, prenom, email, filiere) VALUES
    (1, 'Bennani', 'Salma', 'salma.bennani@example.test', 'Technologies éducatives'),
    (2, 'El Idrissi', 'Hamid', 'hamid.elidrissi@example.test', 'Technologies éducatives'),
    (3, 'Alaoui', 'Nassira', 'nassira.alaoui@example.test', 'Didactique'),
    (4, 'Amrani', 'Yasser', 'yasser.amrani@example.test', 'Didactique'),
    (5, 'El Mansouri', 'Ouiam', 'ouiam.elmansouri@example.test', 'Technologies éducatives'),
    (6, 'Berrada', 'Yassine', 'yassine.berrada@example.test', 'Didactique'),
    (7, 'Chafai', 'Noufal', 'noufal.chafai@example.test', 'Technologies éducatives'),
    (8, 'Lahlou', 'Ikhlas', 'ikhlas.lahlou@example.test', 'Didactique');

INSERT INTO competence (id, code, libelle, description, niveau_attendu) VALUES
    (1, 'DEV-01', 'Modéliser des données', 'Identifier les entités, leurs attributs et leurs relations.', 3),
    (2, 'DEV-02', 'Valider un formulaire', 'Appliquer et expliquer les contraintes de saisie côté serveur.', 4),
    (3, 'PED-01', 'Justifier une démarche pédagogique', 'Argumenter le choix d’une démarche adaptée aux apprenants.', 3),
    (4, 'DOC-01', 'Documenter une installation', 'Décrire les prérequis et les étapes nécessaires pour reproduire une installation.', 2);

INSERT INTO evaluation (id, apprenant_id, competence_id, niveau_obtenu, date_evaluation, commentaire) VALUES
    (1, 1, 1, 1, '2026-10-12', 'Les entités sont repérées. Les cardinalités restent à préciser.'),
    (2, 1, 1, 3, '2026-10-19', 'Les relations et les cardinalités sont justifiées.'),
    (3, 1, 2, 2, '2026-10-19', 'Les erreurs de validation doivent être affichées dans la vue.'),
    (4, 2, 1, 4, '2026-10-20', 'Le modèle et ses contraintes sont correctement expliqués.'),
    (5, 2, 3, 2, '2026-10-20', 'Relier les choix aux besoins observés.'),
    (6, 3, 3, 3, '2026-10-21', 'Les choix sont argumentés à partir de la situation.'),
    (7, 3, 2, 4, '2026-10-23', 'Les contraintes et leurs messages sont vérifiés.'),
    (8, 2, 1, 1, '2026-08-24', 'Premier diagnostic de modélisation.'),
    (9, 2, 3, 1, '2026-09-09', 'Le choix didactique reste à expliciter.'),
    (10, 2, 1, 3, '2026-09-22', 'L’objectif de modélisation est atteint.');

COMMIT;

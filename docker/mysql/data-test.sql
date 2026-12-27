-- Jeu de données fictif et rejouable pour Gestion des stages.
-- Ce fichier reste hors de docker/mysql/init pour éviter une exécution automatique.
-- Toutes les relations utilisent les identifiants générés par MySQL.
START TRANSACTION;

INSERT INTO etudiants (matricule, nom, prenom, email, telephone, filiere, niveau) VALUES
('DEMO26-ETU-001', 'Ben Salem', 'Amira', 'etudiant01.demo@gestion-stage.example', '0000000001', 'Informatique', 'Master 2'),
('DEMO26-ETU-002', 'Trabelsi', 'Youssef', 'etudiant02.demo@gestion-stage.example', '0000000002', 'Génie logiciel', 'Master 2'),
('DEMO26-ETU-003', 'Gharbi', 'Nour', 'etudiant03.demo@gestion-stage.example', '0000000003', 'Science des données', 'Master 1'),
('DEMO26-ETU-004', 'Mansouri', 'Sami', 'etudiant04.demo@gestion-stage.example', '0000000004', 'Réseaux et sécurité', 'Master 2'),
('DEMO26-ETU-005', 'Khelifi', 'Meriem', 'etudiant05.demo@gestion-stage.example', '0000000005', 'Systèmes embarqués', 'Master 2'),
('DEMO26-ETU-006', 'Jaziri', 'Fares', 'etudiant06.demo@gestion-stage.example', '0000000006', 'Informatique', 'Licence 3'),
('DEMO26-ETU-007', 'Bouzid', 'Lina', 'etudiant07.demo@gestion-stage.example', '0000000007', 'Génie logiciel', 'Master 1'),
('DEMO26-ETU-008', 'Chaabane', 'Omar', 'etudiant08.demo@gestion-stage.example', '0000000008', 'Informatique décisionnelle', 'Master 2'),
('DEMO26-ETU-009', 'Mejri', 'Salma', 'etudiant09.demo@gestion-stage.example', '0000000009', 'Science des données', 'Master 2'),
('DEMO26-ETU-010', 'Haddad', 'Karim', 'etudiant10.demo@gestion-stage.example', '0000000010', 'Informatique', 'Licence 3'),
('DEMO26-ETU-011', 'Saidi', 'Rania', 'etudiant11.demo@gestion-stage.example', '0000000011', 'Réseaux et sécurité', 'Master 1'),
('DEMO26-ETU-012', 'Ayari', 'Mehdi', 'etudiant12.demo@gestion-stage.example', '0000000012', 'Génie logiciel', 'Master 2'),
('DEMO26-ETU-013', 'Dridi', 'Ines', 'etudiant13.demo@gestion-stage.example', '0000000013', 'Systèmes embarqués', 'Master 1'),
('DEMO26-ETU-014', 'Karray', 'Anis', 'etudiant14.demo@gestion-stage.example', '0000000014', 'Informatique décisionnelle', 'Master 2'),
('DEMO26-ETU-015', 'Rekik', 'Yasmine', 'etudiant15.demo@gestion-stage.example', '0000000015', 'Informatique', 'Master 2')
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO enseignants (nom, prenom, email, telephone, specialite) VALUES
('Mahjoub', 'Leila', 'enseignant01.demo@gestion-stage.example', '0000000101', 'Génie logiciel'),
('Baccouche', 'Hatem', 'enseignant02.demo@gestion-stage.example', '0000000102', 'Systèmes et réseaux'),
('Saad', 'Mouna', 'enseignant03.demo@gestion-stage.example', '0000000103', 'Science des données'),
('Kammoun', 'Walid', 'enseignant04.demo@gestion-stage.example', '0000000104', 'Systèmes embarqués'),
('Jouini', 'Sarra', 'enseignant05.demo@gestion-stage.example', '0000000105', 'Informatique de gestion')
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO entreprises (raison_sociale, adresse, secteur_activite, email, telephone, site_web) VALUES
('Atlas Numérique', '12 rue des Orangers, Tunis', 'Services numériques', 'entreprise01.demo@gestion-stage.example', '0000000201', 'https://atlas-numerique.example'),
('Carthage Data Lab', '8 avenue des Sciences, Ariana', 'Analyse de données', 'entreprise02.demo@gestion-stage.example', '0000000202', 'https://carthage-data.example'),
('Medina Solutions', '25 rue de la Liberté, Sousse', 'Développement logiciel', 'entreprise03.demo@gestion-stage.example', '0000000203', 'https://medina-solutions.example'),
('OliveTech', '4 zone technologique, Sfax', 'Agritech', 'entreprise04.demo@gestion-stage.example', '0000000204', 'https://olivetech.example'),
('Cap Sécurité', '16 avenue de la République, Tunis', 'Cybersécurité', 'entreprise05.demo@gestion-stage.example', '0000000205', 'https://cap-securite.example'),
('Blue Harbor Systems', '3 quai du Port, Bizerte', 'Systèmes embarqués', 'entreprise06.demo@gestion-stage.example', '0000000206', 'https://blue-harbor.example'),
('Jasmin Conseil', '19 rue du Lac, Tunis', 'Conseil et gestion', 'entreprise07.demo@gestion-stage.example', '0000000207', 'https://jasmin-conseil.example'),
('Sahara Cloud', '7 avenue de Tozeur, Gabès', 'Cloud et infrastructure', 'entreprise08.demo@gestion-stage.example', '0000000208', 'https://sahara-cloud.example')
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO stages (sujet, description, date_debut, date_fin, statut, etudiant_id, enseignant_id, entreprise_id)
SELECT seed.sujet, seed.description, seed.date_debut, seed.date_fin, seed.statut,
       etudiant.id, enseignant.id, entreprise.id
FROM (
    SELECT '[DEMO-GS26-01] Application de suivi des stocks' AS sujet, 'Conception d’une application web pour suivre les mouvements et niveaux de stock.' AS description, '2026-02-02' AS date_debut, '2026-05-29' AS date_fin, 'EN_COURS' AS statut, 'etudiant01.demo@gestion-stage.example' AS etudiant_email, 'enseignant01.demo@gestion-stage.example' AS enseignant_email, 'entreprise01.demo@gestion-stage.example' AS entreprise_email
    UNION ALL SELECT '[DEMO-GS26-02] Tableau de bord des ventes', 'Création d’indicateurs de vente et de rapports interactifs pour les équipes commerciales.', '2026-01-05', '2026-04-30', 'TERMINE', 'etudiant02.demo@gestion-stage.example', 'enseignant05.demo@gestion-stage.example', 'entreprise07.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-03] Analyse prédictive de la demande', 'Préparation de données et évaluation de modèles de prévision de la demande.', '2026-03-02', '2026-08-28', 'EN_COURS', 'etudiant03.demo@gestion-stage.example', 'enseignant03.demo@gestion-stage.example', 'entreprise02.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-04] Portail de gestion des formations', 'Réalisation d’un portail de suivi des inscriptions et des sessions de formation.', '2026-01-12', '2026-04-24', 'TERMINE', 'etudiant04.demo@gestion-stage.example', 'enseignant01.demo@gestion-stage.example', 'entreprise03.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-05] Supervision d’un réseau de capteurs', 'Mise en place d’une chaîne de collecte et de visualisation des mesures de capteurs.', '2026-02-16', '2026-06-30', 'EN_COURS', 'etudiant05.demo@gestion-stage.example', 'enseignant04.demo@gestion-stage.example', 'entreprise06.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-06] Application mobile de suivi de stage', 'Prototype mobile pour centraliser les rendez-vous et les comptes rendus de stage.', '2026-01-12', '2026-04-10', 'TERMINE', 'etudiant06.demo@gestion-stage.example', 'enseignant01.demo@gestion-stage.example', 'entreprise03.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-07] Outil de planification des interventions', 'Étude et développement d’un outil de planification des interventions techniques.', '2027-01-11', '2027-05-31', 'EN_ATTENTE', 'etudiant07.demo@gestion-stage.example', 'enseignant02.demo@gestion-stage.example', 'entreprise08.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-08] Automatisation des rapports de qualité', 'Automatisation de la collecte des contrôles qualité et de la génération des rapports.', '2026-04-01', '2026-07-31', 'TERMINE', 'etudiant08.demo@gestion-stage.example', 'enseignant05.demo@gestion-stage.example', 'entreprise07.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-09] Classification des demandes clients', 'Analyse des demandes clients et évaluation d’une classification semi-automatique.', '2026-07-01', '2026-10-30', 'TERMINE', 'etudiant09.demo@gestion-stage.example', 'enseignant03.demo@gestion-stage.example', 'entreprise02.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-10] Renforcement de la sécurité des accès', 'Audit des parcours d’authentification et recommandations de sécurité.', '2026-09-15', '2027-01-15', 'EN_COURS', 'etudiant10.demo@gestion-stage.example', 'enseignant02.demo@gestion-stage.example', 'entreprise05.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-11] Prototype de contrôle embarqué', 'Prototype de contrôle embarqué pour la surveillance d’un équipement industriel.', '2026-02-01', '2026-06-30', 'ANNULE', 'etudiant11.demo@gestion-stage.example', 'enseignant04.demo@gestion-stage.example', 'entreprise06.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-12] Optimisation d’un processus logistique', 'Cartographie et optimisation d’un processus de préparation des commandes.', '2026-05-18', '2026-09-18', 'TERMINE', 'etudiant12.demo@gestion-stage.example', 'enseignant05.demo@gestion-stage.example', 'entreprise01.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-13] Service de partage de documents', 'Développement d’un service sécurisé de partage et de classement des documents.', '2026-10-01', '2027-02-26', 'EN_COURS', 'etudiant13.demo@gestion-stage.example', 'enseignant01.demo@gestion-stage.example', 'entreprise03.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-14] Analyse des consommations énergétiques', 'Étude des consommations et proposition d’un tableau de bord énergétique.', '2026-08-03', '2026-11-30', 'TERMINE', 'etudiant14.demo@gestion-stage.example', 'enseignant03.demo@gestion-stage.example', 'entreprise04.demo@gestion-stage.example'
    UNION ALL SELECT '[DEMO-GS26-15] Mise en place d’une plateforme cloud', 'Déploiement d’un environnement cloud de test et documentation des procédures d’exploitation.', '2026-11-02', '2027-03-31', 'EN_COURS', 'etudiant15.demo@gestion-stage.example', 'enseignant02.demo@gestion-stage.example', 'entreprise08.demo@gestion-stage.example'
) AS seed
JOIN etudiants AS etudiant ON etudiant.email = seed.etudiant_email
JOIN enseignants AS enseignant ON enseignant.email = seed.enseignant_email
JOIN entreprises AS entreprise ON entreprise.email = seed.entreprise_email
WHERE NOT EXISTS (
    SELECT 1 FROM stages AS existing_stage WHERE existing_stage.sujet = seed.sujet
);

INSERT INTO reunions (date_heure, lieu, sujet, compte_rendu, stage_id)
SELECT DATE_ADD(
           DATE_ADD(stage.date_debut, INTERVAL (25 * reunion.numero) DAY),
           INTERVAL (8 + 2 * reunion.numero) HOUR
       ),
       CASE reunion.numero
           WHEN 1 THEN 'Salle de réunion du site'
           WHEN 2 THEN 'Visioconférence avec le tuteur'
           ELSE 'Espace projet de l’équipe'
       END,
       CONCAT(
           CASE reunion.numero
               WHEN 1 THEN 'Réunion de lancement - '
               WHEN 2 THEN 'Point d’avancement - '
               ELSE 'Bilan intermédiaire - '
           END,
           stage.sujet
       ),
       CASE reunion.numero
           WHEN 1 THEN 'Les objectifs, le calendrier et les interlocuteurs ont été définis.'
           WHEN 2 THEN 'Les travaux en cours et les points de blocage ont été examinés.'
           ELSE 'Les prochaines actions et les livrables attendus ont été précisés.'
       END,
       stage.id
FROM stages AS stage
CROSS JOIN (
    SELECT 1 AS numero UNION ALL SELECT 2 UNION ALL SELECT 3
) AS reunion
WHERE stage.sujet LIKE '[DEMO-GS26-%'
  AND NOT EXISTS (
      SELECT 1
      FROM reunions AS existing_reunion
      WHERE existing_reunion.stage_id = stage.id
        AND existing_reunion.date_heure = DATE_ADD(
            DATE_ADD(stage.date_debut, INTERVAL (25 * reunion.numero) DAY),
            INTERVAL (8 + 2 * reunion.numero) HOUR
        )
        AND existing_reunion.sujet = CONCAT(
            CASE reunion.numero
                WHEN 1 THEN 'Réunion de lancement - '
                WHEN 2 THEN 'Point d’avancement - '
                ELSE 'Bilan intermédiaire - '
            END,
            stage.sujet
        )
  );

INSERT INTO observations (date_observation, contenu, type, stage_id)
SELECT DATE_ADD(stage.date_debut, INTERVAL (15 + 20 * observation.numero) DAY),
       CASE observation.numero
           WHEN 1 THEN 'Bonne prise en main du contexte et des outils de travail.'
           WHEN 2 THEN 'Poursuivre la documentation des choix techniques et des essais.'
           ELSE 'Les objectifs prévus pour cette période sont atteints.'
       END,
       CASE observation.numero
           WHEN 2 THEN 'RECOMMANDATION'
           ELSE 'REMARQUE'
       END,
       stage.id
FROM stages AS stage
CROSS JOIN (
    SELECT 1 AS numero UNION ALL SELECT 2 UNION ALL SELECT 3
) AS observation
WHERE stage.sujet LIKE '[DEMO-GS26-%'
  AND NOT EXISTS (
      SELECT 1
      FROM observations AS existing_observation
      WHERE existing_observation.stage_id = stage.id
        AND existing_observation.date_observation = DATE_ADD(stage.date_debut, INTERVAL (15 + 20 * observation.numero) DAY)
        AND existing_observation.contenu = CASE observation.numero
            WHEN 1 THEN 'Bonne prise en main du contexte et des outils de travail.'
            WHEN 2 THEN 'Poursuivre la documentation des choix techniques et des essais.'
            ELSE 'Les objectifs prévus pour cette période sont atteints.'
        END
  );

INSERT INTO etapes_suivi (titre, description, date_debut, date_fin, statut, commentaire_validation, stage_id)
SELECT CONCAT(
           CASE etape.numero
               WHEN 1 THEN 'Cadrage et prise en main - '
               WHEN 2 THEN 'Réalisation du travail principal - '
               ELSE 'Bilan et finalisation - '
           END,
           stage.sujet
       ),
       CASE etape.numero
           WHEN 1 THEN 'Comprendre le besoin, le contexte et les outils du projet.'
           WHEN 2 THEN 'Réaliser les travaux prévus et faire valider les choix intermédiaires.'
           ELSE 'Finaliser la documentation et présenter les résultats obtenus.'
       END,
       DATE_ADD(stage.date_debut, INTERVAL (30 * (etape.numero - 1)) DAY),
       CASE
           WHEN etape.numero = 1 OR stage.statut = 'TERMINE'
           THEN DATE_ADD(stage.date_debut, INTERVAL (30 * (etape.numero - 1) + 14) DAY)
           ELSE NULL
       END,
       CASE
           WHEN etape.numero = 1 THEN 'VALIDEE'
           WHEN stage.statut = 'TERMINE' THEN 'VALIDEE'
           WHEN stage.statut = 'EN_COURS' AND etape.numero = 2 THEN 'EN_COURS'
           ELSE 'A_FAIRE'
       END,
       CASE
           WHEN etape.numero = 1 OR stage.statut = 'TERMINE'
           THEN 'Étape relue avec le tuteur et validée.'
           ELSE NULL
       END,
       stage.id
FROM stages AS stage
CROSS JOIN (
    SELECT 1 AS numero UNION ALL SELECT 2 UNION ALL SELECT 3
) AS etape
WHERE stage.sujet LIKE '[DEMO-GS26-%'
  AND NOT EXISTS (
      SELECT 1
      FROM etapes_suivi AS existing_etape
      WHERE existing_etape.stage_id = stage.id
        AND existing_etape.titre = CONCAT(
            CASE etape.numero
                WHEN 1 THEN 'Cadrage et prise en main - '
                WHEN 2 THEN 'Réalisation du travail principal - '
                ELSE 'Bilan et finalisation - '
            END,
            stage.sujet
        )
  );

INSERT INTO livrables (titre, description, lien, date_depot, date_limite, statut, stage_id)
SELECT CONCAT(
           CASE livrable.numero
               WHEN 1 THEN 'Rapport intermédiaire - '
               ELSE 'Dossier de synthèse - '
           END,
           stage.sujet
       ),
       CASE livrable.numero
           WHEN 1 THEN 'Document de suivi présentant le contexte, la méthode et les premiers résultats.'
           ELSE 'Document final regroupant les résultats, les limites et les pistes d’amélioration.'
       END,
       CASE
           WHEN stage.statut = 'TERMINE' OR (stage.statut = 'EN_COURS' AND livrable.numero = 1)
           THEN CONCAT('https://depot.demo.example/livrables/', stage.id, '/', livrable.numero)
           ELSE NULL
       END,
       CASE
           WHEN stage.statut = 'TERMINE' AND livrable.numero = 1
           THEN DATE_SUB(DATE_ADD(stage.date_debut, INTERVAL (30 * livrable.numero) DAY), INTERVAL 3 DAY)
           WHEN stage.statut = 'TERMINE' AND livrable.numero = 2
           THEN DATE_ADD(DATE_ADD(stage.date_debut, INTERVAL (30 * livrable.numero) DAY), INTERVAL 5 DAY)
           WHEN stage.statut = 'EN_COURS' AND livrable.numero = 1
           THEN DATE_ADD(DATE_ADD(stage.date_debut, INTERVAL (30 * livrable.numero) DAY), INTERVAL 2 DAY)
           ELSE NULL
       END,
       DATE_ADD(stage.date_debut, INTERVAL (30 * livrable.numero) DAY),
       CASE
           WHEN stage.statut = 'TERMINE' AND livrable.numero = 1 THEN 'VALIDE'
           WHEN stage.statut = 'TERMINE' AND livrable.numero = 2 THEN 'A_CORRIGER'
           WHEN stage.statut = 'EN_COURS' AND livrable.numero = 1 THEN 'DEPOSE'
           ELSE 'EN_ATTENTE'
       END,
       stage.id
FROM stages AS stage
CROSS JOIN (
    SELECT 1 AS numero UNION ALL SELECT 2
) AS livrable
WHERE stage.sujet LIKE '[DEMO-GS26-%'
  AND NOT EXISTS (
      SELECT 1
      FROM livrables AS existing_livrable
      WHERE existing_livrable.stage_id = stage.id
        AND existing_livrable.titre = CONCAT(
            CASE livrable.numero
                WHEN 1 THEN 'Rapport intermédiaire - '
                ELSE 'Dossier de synthèse - '
            END,
            stage.sujet
        )
  );

COMMIT;

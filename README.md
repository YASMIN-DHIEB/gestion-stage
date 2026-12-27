# Gestion des stages

Application universitaire de gestion des étudiants, enseignants, entreprises et stages, avec une interface SSR en français et une page de suivi.

## Technologies

- Java 21
- Spring Boot 3.5.16
- Spring MVC et Thymeleaf pour les pages HTML côté serveur
- Angular 22 pour l’application cliente
- Spring Data JPA et Hibernate pour la persistance
- Jakarta Validation pour les formulaires
- MySQL par défaut, H2 en mémoire avec le profil de développement `dev-h2`
- Maven Wrapper 3.9.11, JUnit et Spring Boot Test

## Architecture et modèle

Le dépôt est un monorepo composé de deux projets frères : `backend/` contient l’application Java et `frontend/` l’application Angular. Dans le backend, les contrôleurs appellent les services, qui utilisent les repositories Spring Data JPA. Les formulaires Thymeleaf utilisent des objets dédiés, sans lier les entités JPA aux requêtes.

| Entité | Principaux champs |
| --- | --- |
| `Etudiant` | id, matricule, nom, prenom, email, telephone, filiere, niveau |
| `Enseignant` | id, nom, prenom, email, telephone, specialite |
| `Entreprise` | id, raisonSociale, adresse, secteurActivite, email, telephone, siteWeb |
| `Stage` | id, sujet, description, dateDebut, dateFin, statut, etudiant, enseignant, entreprise |

Un stage référence un étudiant, un enseignant et une entreprise par des relations `ManyToOne` obligatoires. Chacune de ces entités possède une collection inverse `OneToMany` de stages. La suppression d’un stage conserve ses entités associées. Le statut est une valeur de `StatutStage` parmi `EN_ATTENTE`, `EN_COURS`, `TERMINE` et `ANNULE`. La date de fin doit être strictement postérieure à la date de début.

## Fonctionnalités et routes web

| Méthode | Route | Fonction |
| --- | --- | --- |
| GET | `/` | Accueil et navigation |
| GET | `/etudiants`, `/enseignants`, `/entreprises` | Listes |
| GET | `/etudiants/nouveau`, `/enseignants/nouveau`, `/entreprises/nouveau` | Formulaires de création |
| POST | `/etudiants`, `/enseignants`, `/entreprises` | Création |
| GET | `/etudiants/{id}/modifier`, `/enseignants/{id}/modifier`, `/entreprises/{id}/modifier` | Formulaires de modification |
| POST | `/etudiants/{id}`, `/enseignants/{id}`, `/entreprises/{id}` | Modification |
| POST | `/etudiants/{id}/supprimer`, `/enseignants/{id}/supprimer`, `/entreprises/{id}/supprimer` | Suppression |
| GET | `/stages`, `/stages/nouveau` | Liste et formulaire de création |
| POST | `/stages` | Création d’un stage |
| GET | `/stages/{id}`, `/stages/{id}/modifier` | Détails et formulaire de modification |
| POST | `/stages/{id}`, `/stages/{id}/supprimer` | Modification et suppression |
| GET | `/suivi` | Liste des stages avec recherche et filtre par statut |

Le suivi accepte les paramètres `recherche` et `statut`. La recherche porte sur le sujet, les noms et le matricule de l’étudiant, ainsi que la raison sociale et le secteur de l’entreprise. Les critères peuvent être combinés.

## Prérequis

Installer un JDK 21 et vérifier sa sélection avec `java -version`. Le wrapper fournit Maven. Node.js et npm sont nécessaires pour développer le frontend ; l’image Docker construit automatiquement Angular et l’inclut dans le JAR. Un accès Internet peut être nécessaire au premier téléchargement des dépendances.

## Démarrage avec MySQL

Le profil par défaut utilise MySQL. Préparer une base et son schéma avant le démarrage. Avec `ddl-auto: none`, Hibernate ne crée pas les tables automatiquement.

| Variable | Valeur par défaut |
| --- | --- |
| `DB_HOST` | `localhost` |
| `DB_PORT` | `3306` |
| `DB_NAME` | `gestion_stages` |
| `DB_USERNAME` | À renseigner |
| `DB_PASSWORD` | À renseigner |

Dans PowerShell, depuis la racine du projet

```powershell
$env:DB_HOST = 'localhost'
$env:DB_PORT = '3306'
$env:DB_NAME = 'gestion_stages'
$env:DB_USERNAME = Read-Host 'Utilisateur MySQL'
$credential = Get-Credential -UserName $env:DB_USERNAME -Message 'Identifiants MySQL'
$env:DB_PASSWORD = $credential.GetNetworkCredential().Password
Set-Location backend
.\mvnw.cmd spring-boot:run
```

Ouvrir http://localhost:8080/. La connexion à une instance MySQL réelle reste à valider.

## Développement avec H2

Le profil opt-in `dev-h2` utilise `jdbc:h2:mem:gestion_stages`. La base est temporaire, en mémoire, et ses données disparaissent à l’arrêt de l’application. Hibernate crée et supprime le schéma avec `create-drop`.

```powershell
.\backend\mvnw.cmd -f backend\pom.xml spring-boot:run "-Dspring-boot.run.profiles=dev-h2" "-Dspring-boot.run.arguments=--server.port=8081"
```

Ouvrir http://localhost:8081/. La console H2 du profil est accessible à http://localhost:8081/h2-console avec l’URL JDBC ci-dessus, l’utilisateur `sa` et un mot de passe vide.

Pour développer l’interface Angular séparément du backend, depuis la racine du dépôt :

```powershell
npm --prefix frontend ci
npm --prefix frontend start
```

Sur Linux ou macOS, utiliser `./mvnw` à la place de `.\mvnw.cmd` depuis `backend/` et définir les variables dans le terminal courant.

## Tests et compilation

```powershell
Set-Location backend
.\mvnw.cmd test
.\mvnw.cmd clean verify
```

Les tests utilisent H2 en mémoire. Ils comprennent des tests de services, de rendu MVC et de persistance, notamment la conservation des entités associées après suppression d’un stage.

## Docker

`docker compose up --build` construit d’abord Angular, puis le backend avec les fichiers compilés dans le JAR. Les fichiers Angular générés sont ignorés par Git ; le build Docker ne dépend donc pas d’artefacts compilés committés.

## Structure du dépôt

```text
backend/
├── .mvn/
├── mvnw, mvnw.cmd, pom.xml
└── src/
    ├── main/java/com/iit/gestionstages/
    │   ├── config/
    │   ├── controller/
    │   ├── dto/
    │   ├── entity/
    │   ├── repository/
    │   └── service/
    ├── main/resources/
    └── test/
frontend/
├── angular.json
├── package.json
└── src/
```

Les packages backend suivent les couches : `config`, `controller`, `dto`, `entity`, `repository` et `service` (avec ses implémentations dans `service/impl`).

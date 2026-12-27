# Gestion des stages

Application universitaire de gestion des stages et du suivi des étudiants : une interface SSR (Thymeleaf), une interface CSR (Angular) et une API REST.

## Technologies

- Java 21, Spring Boot 3.5.16 (MVC, Data JPA, Validation, Security)
- Thymeleaf (SSR) et Angular 22 (CSR)
- MySQL 8.4, H2 en mémoire avec le profil `dev-h2`
- Maven Wrapper, JUnit, Docker et Docker Compose

## Architecture

Monorepo avec `backend/` (application Java) et `frontend/` (application Angular). Les contrôleurs appellent les services, qui utilisent les repositories Spring Data JPA. L’API échange des DTO et les formulaires Thymeleaf utilisent des objets dédiés.

| Entité | Rôle |
| --- | --- |
| `Etudiant`, `Enseignant`, `Entreprise` | Acteurs et organisme d’accueil |
| `Stage` | Relie un étudiant, un encadrant et une entreprise (obligatoires) |
| `Reunion` | Réunion de suivi |
| `Observation` | Remarque ou recommandation de l’encadrant |
| `EtapeSuivi` | Étape ou avancement, validé par l’encadrant |
| `Livrable` | Lien vers un livrable |
| `Compte` | Mot de passe haché d’un étudiant ou d’un enseignant |

Le journal affiché à l’écran rassemble les quatre entités de suivi (`SuiviService`). La suppression d’un stage supprime son suivi, mais conserve l’étudiant, l’enseignant et l’entreprise.

## Rôles

| Rôle | Droits |
| --- | --- |
| Administrateur pédagogique | Étudiants, enseignants, entreprises, stages, affectations, comptes, statistiques, pages Thymeleaf |
| Enseignant encadrant | Ses stages uniquement : réunions, observations, recommandations, étapes et validation |
| Étudiant stagiaire | Son stage uniquement : avancement, livrables et lecture des retours |

L’authentification utilise HTTP Basic pour l’API et un formulaire (`/login`) pour les pages Thymeleaf. En production, HTTPS est indispensable.

## Lancement avec Docker (recommandé)

Créer un fichier `.env` à la racine (ignoré par Git), avec vos propres valeurs :

```dotenv
DB_NAME=gestion_stages
DB_USERNAME=stage_user
DB_PASSWORD=choisir-un-mot-de-passe
MYSQL_ROOT_PASSWORD=choisir-un-mot-de-passe
APP_ADMIN_PASSWORD=choisir-un-mot-de-passe
```

```powershell
docker compose up --build
```

- Application Angular : http://localhost:8081/app/index.html
- Pages Thymeleaf : http://localhost:8081/ (compte administrateur)

Les scripts de `docker/mysql/init` ne s’exécutent que sur une base vide. Après une modification du schéma, `docker compose down -v` recrée la base **et efface ses données**.

## Développement sans Docker (H2)

Terminal 1, API et Thymeleaf :

```powershell
$env:APP_ADMIN_PASSWORD = "choisir-un-mot-de-passe"
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev-h2" "-Dspring-boot.run.arguments=--server.port=8081"
```

Terminal 2, Angular :

```powershell
npm --prefix frontend ci
npm --prefix frontend start
```

Angular est disponible sur http://localhost:4200. Les données H2 disparaissent à l’arrêt de l’application.

## Données de démonstration

Application démarrée, depuis la racine :

```powershell
powershell -ExecutionPolicy Bypass -File .\seed-roles.ps1 -AdminPassword "votre-mot-de-passe-admin"
```

| Compte | Mot de passe (démonstration locale) |
| --- | --- |
| `admin@demo.tn` | valeur de `APP_ADMIN_PASSWORD` |
| `nadia.chraibi@demo.tn` | `Demo1234!` |
| `yasmine.benali@demo.tn` | `Demo1234!` |

## API REST

| Méthode | Route | Accès |
| --- | --- | --- |
| GET | `/api/me` | Utilisateur connecté |
| GET, POST, PUT, DELETE | `/api/etudiants`, `/api/enseignants`, `/api/entreprises` | Administrateur |
| GET | `/api/stages`, `/api/stages/{id}` | Selon le rôle |
| POST, PUT, DELETE | `/api/stages`, `/api/stages/{id}` | Administrateur |
| PUT | `/api/stages/{id}/enseignant/{enseignantId}` | Administrateur |
| GET | `/api/stages/statistiques` | Administrateur |
| GET, POST | `/api/stages/{id}/suivis` | Administrateur, encadrant ou étudiant concerné |
| PUT, DELETE | `/api/suivis/{id}/valider`, `/api/suivis/{id}` | Encadrant concerné |
| GET, POST | `/api/comptes` | Administrateur |

## Pages Thymeleaf

`/login`, `/`, `/etudiants`, `/enseignants`, `/entreprises`, `/stages`, `/stages/{id}` et `/suivi` (recherche et filtre par statut).

## Tests

```powershell
cd backend
.\mvnw.cmd clean test
```

Les tests utilisent H2 : services, validation, persistance, rendu MVC et API.

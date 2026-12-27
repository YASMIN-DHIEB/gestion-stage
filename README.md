# Gestion des stages

Socle Spring Boot pour la gestion des stages et le suivi des étudiants. Aucune entité métier ni logique métier n’est encore implémentée.

## Prérequis

- JDK 21 (vérifier avec `java -version`)
- MySQL et une base vide nommée `gestion_stages` (nom configurable)
- Accès Internet au premier lancement pour Maven et les dépendances

Le wrapper fournit Maven 3.9.11. Spring Boot 3.5.16 gère les versions des dépendances.

## Démarrage sous Windows (PowerShell)

Depuis la racine du projet, sélectionnez votre JDK 21 si nécessaire. Adaptez le chemin à votre installation.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
```

Créez la base dans MySQL avec votre outil habituel, puis définissez les variables dans le terminal qui lancera l’application. Saisissez vos propres identifiants. Pour éviter de laisser le mot de passe dans l’historique PowerShell, utilisez une saisie masquée.

```powershell
$env:DB_HOST = 'localhost'
$env:DB_PORT = '3306'
$env:DB_NAME = 'gestion_stages'
$env:DB_USERNAME = Read-Host 'Utilisateur MySQL'
$credential = Get-Credential -UserName $env:DB_USERNAME -Message 'Identifiants MySQL'
$env:DB_PASSWORD = $credential.GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run
```

Ouvrez http://localhost:8080/. Arrêtez l’application avec Ctrl+C. Les variables restent dans le terminal courant. Ne partagez pas les identifiants.

Sur Linux ou macOS, définissez `JAVA_HOME`, `PATH` et les variables `DB_*` dans votre terminal, puis lancez `./mvnw spring-boot:run`. Si nécessaire, rendez le script exécutable avec `chmod +x mvnw`.

## Tests et compilation

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

Les tests utilisent H2 en mémoire et ne nécessitent pas MySQL. H2 sert uniquement aux tests. Le lancement normal nécessite une connexion MySQL. Le schéma n’est pas créé automatiquement (`ddl-auto: none`). Sur Linux ou macOS, utilisez `./mvnw` à la place de `.\mvnw.cmd`.

## Organisation

| Fichier ou dossier | Rôle |
| --- | --- |
| `pom.xml` | Dépendances Web, JPA, Thymeleaf, Validation, MySQL, DevTools et tests, ainsi que le plugin Spring Boot. |
| `mvnw`, `mvnw.cmd` | Lanceurs Maven pour Unix et Windows. |
| `.mvn/wrapper/maven-wrapper.properties` | Version et distribution du wrapper. |
| `.gitignore` | Exclut les résultats de compilation et fichiers locaux courants. |
| `src/main/java/com/iit/gestionstages/GestionStagesApplication.java` | Point d’entrée Spring Boot. |
| `controller/web/HomeController.java` | Associe la route / au modèle Thymeleaf. |
| `config/package-info.java` | Réserve le paquet de configuration. |
| `controller/rest/package-info.java` | Réserve le paquet des contrôleurs REST. |
| `dto/package-info.java` | Réserve le paquet des objets de transfert. |
| `entity/package-info.java` | Réserve le paquet des entités. |
| `repository/package-info.java` | Réserve le paquet des interfaces Spring Data. |
| `service/package-info.java` | Réserve le paquet des services. |
| `src/main/resources/application.yml` | Configuration MySQL par variables d’environnement et réglages JPA et Thymeleaf. |
| `src/main/resources/templates/home.html` | Page d’accueil Thymeleaf. |
| `src/main/resources/static/css/home.css` | Styles de la page d’accueil. |
| `src/main/resources/static/js/.gitkeep` | Conserve le dossier JavaScript vide dans Git. |
| `src/test/java/com/iit/gestionstages/HomeControllerTest.java` | Vérifie la page rendue et la feuille de styles. |
| `README.md` | Instructions et journal de mise en place. |

Les chemins des paquets Java abrégés dans le tableau se trouvent sous `src/main/java/com/iit/gestionstages/`.

## Répartition

- Yasmin travaille dans `controller/web`, `templates` et `static` pour l’interface SSR.
- Manar travaille dans `controller/rest`, `dto` et `static` pour l’API et l’interface CSR.
- Roua travaille dans `entity`, `repository`, `service` et sur la configuration de la base et Docker.

Coordonnez les noms des routes et les DTO avant de relier les interfaces à l’API. Aucun conteneur ni modèle métier n’est fourni à ce stade.

## Journal de mise en place

- `Get-Location` et `Get-ChildItem -Force -Name` ont vérifié le dossier. `Get-ChildItem -Recurse -Force -Filter AGENTS.md` a recherché les instructions locales.
- `java -version`, `mvn -version` et `Get-Command java,mvn` ont identifié les outils. Les commandes `Get-ChildItem` sur les installations Java, `Env:JAVA_HOME` et le cache Maven ont vérifié les versions et fichiers disponibles.
- `git status --short --branch` a vérifié si le dossier était un dépôt. Aucun dépôt n’a été trouvé.
- Les commandes PowerShell `Test-Path`, `Join-Path`, `Split-Path`, `Directory.CreateDirectory` et `File.WriteAllText` ont vérifié les destinations et créé les fichiers du projet. Le test initial a ensuite été remplacé par un test de rendu complet.
- `mvn -N org.apache.maven.plugins:maven-wrapper-plugin:3.3.4:wrapper -Dmaven=3.9.11` a généré les trois fichiers du wrapper. Une première tentative a échoué sur les permissions du cache Maven, puis la commande a réussi avec l’accès au cache.
- `.\mvnw.cmd -B -ntp test` lance la compilation et les tests avec Java 21. Les commandes `Get-ChildItem` et `Get-Content` ont contrôlé les fichiers générés et leur contenu.

Aucune branche ni aucun commit Git n’a été créé.

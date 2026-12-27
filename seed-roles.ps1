# Fills the running app with demo data through the REST API
param([string]$Base = "http://localhost:8081/api", [string]$AdminPassword = "Admin1234!")
$ErrorActionPreference = "Stop"

function SignIn($email, $password) {
    $token = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes("${email}:$password"))
    $script:Auth = @{ Authorization = "Basic $token" }
}
SignIn "admin@demo.tn" $AdminPassword

function Send($path, $data, $method = "Post") {
    $bytes = [Text.Encoding]::UTF8.GetBytes(($data | ConvertTo-Json))
    Invoke-RestMethod -Uri "$Base/$path" -Method $method -Headers $script:Auth -ContentType "application/json; charset=utf-8" -Body $bytes
}
function Student($m, $p, $n, $mail) {
    (Send "etudiants" @{ matricule=$m; prenom=$p; nom=$n; email=$mail; filiere="Génie Logiciel"; niveau="Master 2" }).id
}
function Teacher($p, $n, $mail, $s) { (Send "enseignants" @{ prenom=$p; nom=$n; email=$mail; specialite=$s }).id }
function Company($name, $sector) { (Send "entreprises" @{ raisonSociale=$name; secteurActivite=$sector }).id }
function Internship($subject, $from, $to, $status, $e, $t, $c) {
    (Send "stages" @{ sujet=$subject; dateDebut=$from; dateFin=$to; statut=$status; etudiantId=$e; enseignantId=$t; entrepriseId=$c }).id
}
function Entry($stage, $type, $title, $date, $text, $link) {
    (Send "stages/$stage/suivis" @{ type=$type; titre=$title; date=$date; contenu=$text; lien=$link }).id
}

$yasmine = Student "ET2026-001" "Yasmine" "Benali" "yasmine.benali@demo.tn"
$amine   = Student "ET2026-002" "Amine" "Trabelsi" "amine.trabelsi@demo.tn"
$ines    = Student "ET2026-003" "Ines" "Gharbi" "ines.gharbi@demo.tn"

$nadia = Teacher "Nadia" "Chraïbi" "nadia.chraibi@demo.tn" "Architecture logicielle"
$karim = Teacher "Karim" "Mansour" "karim.mansour@demo.tn" "Bases de données"

$cap   = Company "Capgemini Engineering" "Services numériques"
$vermeg = Company "Vermeg" "Logiciels financiers"
$telnet = Company "Telnet" "Ingénierie"

$s1 = Internship "Plateforme de suivi logistique temps réel" "2026-11-02" "2027-04-30" "EN_COURS" $yasmine $nadia $cap
$s2 = Internship "Portail de reporting financier" "2027-02-01" "2027-07-31" "EN_ATTENTE" $amine $karim $vermeg
$s3 = Internship "Application de maintenance industrielle" "2026-06-01" "2026-09-30" "TERMINE" $ines $nadia $telnet

foreach ($mail in "yasmine.benali@demo.tn", "nadia.chraibi@demo.tn") {
    Send "comptes" @{ email=$mail; motDePasse="Demo1234!" } | Out-Null
}
# The teacher writes and validates, the student declares
SignIn "nadia.chraibi@demo.tn" "Demo1234!"
$step1 = Entry $s1 "ETAPE" "Étape 1 : Cahier des charges et diagrammes UML" "2026-11-20" "Analyse et conception" $null
Send "suivis/$step1/valider" @{} "Put" | Out-Null
Entry $s1 "ETAPE" "Étape 2 : API REST Spring Boot" "2026-12-18" "Développement en cours" $null | Out-Null
Entry $s1 "OBSERVATION" "Modélisation UML claire" "2026-11-21" "Cohérente avec les règles de gestion." $null | Out-Null
Entry $s1 "RECOMMANDATION" "Documenter les endpoints" "2026-12-20" "Ajouter la documentation REST avant la réunion." $null | Out-Null
Entry $s1 "REUNION" "Point d’avancement" "2027-01-12" "Revue de l’API" $null | Out-Null

SignIn "yasmine.benali@demo.tn" "Demo1234!"
Entry $s1 "LIVRABLE" "Dépôt du code source" "2026-12-19" "Branche principale" "https://github.com/YASMIN-DHIEB/gestion-stage" | Out-Null
Entry $s1 "AVANCEMENT" "Interface Angular intégrée" "2026-12-23" "Tableaux de bord terminés" $null | Out-Null
Write-Host "Demo data created. Accounts: admin@demo.tn, nadia.chraibi@demo.tn, yasmine.benali@demo.tn" -ForegroundColor Green

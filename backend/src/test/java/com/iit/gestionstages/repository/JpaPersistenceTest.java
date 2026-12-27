package com.iit.gestionstages.repository;

import com.iit.gestionstages.entity.Enseignant;
import com.iit.gestionstages.entity.Etudiant;
import com.iit.gestionstages.entity.Entreprise;
import com.iit.gestionstages.entity.EtapeSuivi;
import com.iit.gestionstages.entity.Livrable;
import com.iit.gestionstages.entity.Observation;
import com.iit.gestionstages.entity.Reunion;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutEtape;
import com.iit.gestionstages.entity.StatutLivrable;
import com.iit.gestionstages.entity.StatutStage;
import com.iit.gestionstages.entity.TypeObservation;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("dev-h2")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class JpaPersistenceTest {

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private ReunionRepository reunionRepository;

    @Autowired
    private ObservationRepository observationRepository;

    @Autowired
    private EtapeSuiviRepository etapeSuiviRepository;

    @Autowired
    private LivrableRepository livrableRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldSaveAndFindEtudiant() {
        String uniqueValue = UUID.randomUUID().toString();
        Etudiant etudiant = new Etudiant();
        etudiant.setMatricule("MAT-" + uniqueValue);
        etudiant.setNom("Test");
        etudiant.setPrenom("Etudiant");
        etudiant.setEmail(uniqueValue + "@example.com");

        Etudiant etudiantEnregistre = etudiantRepository.save(etudiant);

        assertNotNull(etudiantEnregistre.getId());

        entityManager.flush();
        entityManager.clear();

        var resultat = etudiantRepository.findById(etudiantEnregistre.getId());

        assertTrue(resultat.isPresent());
        assertEquals(etudiant.getMatricule(), resultat.get().getMatricule());
        assertEquals(etudiant.getNom(), resultat.get().getNom());
        assertEquals(etudiant.getPrenom(), resultat.get().getPrenom());
        assertEquals(etudiant.getEmail(), resultat.get().getEmail());
    }

    @Test
    void shouldFindStudentAndTeacherByEmailIgnoringCase() {
        String uniqueValue = UUID.randomUUID().toString();
        Etudiant etudiant = new Etudiant();
        etudiant.setMatricule("MAT-" + uniqueValue);
        etudiant.setNom("Test");
        etudiant.setPrenom("Etudiant");
        etudiant.setEmail("student-" + uniqueValue + "@example.com");
        Etudiant savedEtudiant = etudiantRepository.saveAndFlush(etudiant);

        Enseignant enseignant = new Enseignant();
        enseignant.setNom("Test");
        enseignant.setPrenom("Enseignant");
        enseignant.setEmail("teacher-" + uniqueValue + "@example.com");
        Enseignant savedEnseignant = enseignantRepository.saveAndFlush(enseignant);

        assertEquals(savedEtudiant.getId(), etudiantRepository
                .findByEmailIgnoreCase(etudiant.getEmail().toUpperCase()).orElseThrow().getId());
        assertEquals(savedEnseignant.getId(), enseignantRepository
                .findByEmailIgnoreCase(enseignant.getEmail().toUpperCase()).orElseThrow().getId());
    }

    @Test
    void shouldSaveStageWithAllRelationships() {
        String uniqueValue = UUID.randomUUID().toString();

        Etudiant etudiant = new Etudiant();
        etudiant.setMatricule("MAT-" + uniqueValue);
        etudiant.setNom("Etudiant");
        etudiant.setPrenom("Test");
        etudiant.setEmail("etudiant-" + uniqueValue + "@example.com");
        Etudiant etudiantEnregistre = etudiantRepository.save(etudiant);

        Enseignant enseignant = new Enseignant();
        enseignant.setNom("Enseignant");
        enseignant.setPrenom("Test");
        enseignant.setEmail("enseignant-" + uniqueValue + "@example.com");
        Enseignant enseignantEnregistre = enseignantRepository.save(enseignant);

        Entreprise entreprise = new Entreprise();
        entreprise.setRaisonSociale("Entreprise test " + uniqueValue);
        entreprise.setEmail("entreprise-" + uniqueValue + "@example.com");
        Entreprise entrepriseEnregistree = entrepriseRepository.save(entreprise);

        LocalDate dateDebut = LocalDate.now();
        Stage stage = new Stage();
        stage.setSujet("Stage de test " + uniqueValue);
        stage.setDescription("Stage de test de persistance avec les trois relations.");
        stage.setDateDebut(dateDebut);
        stage.setDateFin(dateDebut.plusDays(90));
        stage.setStatut(StatutStage.EN_COURS);
        stage.setEtudiant(etudiantEnregistre);
        stage.setEnseignant(enseignantEnregistre);
        stage.setEntreprise(entrepriseEnregistree);
        Stage stageEnregistre = stageRepository.save(stage);

        entityManager.flush();
        entityManager.clear();

        var resultat = stageRepository.findById(stageEnregistre.getId());

        assertTrue(resultat.isPresent());
        assertEquals(stage.getSujet(), resultat.get().getSujet());
        assertEquals(etudiantEnregistre.getId(), resultat.get().getEtudiant().getId());
        assertEquals(enseignantEnregistre.getId(), resultat.get().getEnseignant().getId());
        assertEquals(entrepriseEnregistree.getId(), resultat.get().getEntreprise().getId());
    }
    @Test
    void shouldFindStagesByEtudiantId() {
        Stage stage = createStageForRepositoryTest();

        var result = stageRepository.findByEtudiantId(
                stage.getEtudiant().getId()
        );

        assertEquals(1, result.size());
        assertEquals(stage.getId(), result.get(0).getId());
    }

    @Test
    void shouldFindStagesByEnseignantId() {
        Stage stage = createStageForRepositoryTest();

        var result = stageRepository.findByEnseignantId(
                stage.getEnseignant().getId()
        );

        assertEquals(1, result.size());
        assertEquals(stage.getId(), result.get(0).getId());
    }

    @Test
    void shouldFindStagesByEntrepriseId() {
        Stage stage = createStageForRepositoryTest();

        var result = stageRepository.findByEntrepriseId(
                stage.getEntreprise().getId()
        );

        assertEquals(1, result.size());
        assertEquals(stage.getId(), result.get(0).getId());
    }

    @Test
    void shouldSaveAndFindReunionByStageId() {
        Stage stage = createStageForRepositoryTest();
        LocalDateTime dateHeure = LocalDateTime.of(2026, 12, 27, 10, 0);
        Reunion reunion = new Reunion();
        reunion.setDateHeure(dateHeure);
        reunion.setSujet("Réunion de suivi");
        reunion.setStage(stage);

        Reunion reunionEnregistree = reunionRepository.save(reunion);
        Long stageId = stage.getId();

        assertNotNull(reunionEnregistree.getId());

        entityManager.flush();
        entityManager.clear();

        var result = reunionRepository.findByStageIdOrderByDateHeureAsc(stageId);

        assertEquals(1, result.size());
        assertEquals(reunion.getSujet(), result.get(0).getSujet());
        assertEquals(dateHeure, result.get(0).getDateHeure());
        assertEquals(stageId, result.get(0).getStage().getId());
    }

    @Test
    void shouldSaveAndFindObservationByStageId() {
        Stage stage = createStageForRepositoryTest();
        LocalDate dateObservation = LocalDate.now();
        Observation observation = new Observation();
        observation.setDateObservation(dateObservation);
        observation.setContenu("Observation de suivi");
        observation.setType(TypeObservation.REMARQUE);
        observation.setStage(stage);

        Observation observationEnregistree = observationRepository.save(observation);
        Long stageId = stage.getId();

        assertNotNull(observationEnregistree.getId());

        entityManager.flush();
        entityManager.clear();

        var result = observationRepository.findByStageIdOrderByDateObservationDesc(stageId);

        assertEquals(1, result.size());
        assertEquals(observation.getContenu(), result.get(0).getContenu());
        assertEquals(dateObservation, result.get(0).getDateObservation());
        assertEquals(TypeObservation.REMARQUE, result.get(0).getType());
        assertEquals(stageId, result.get(0).getStage().getId());
    }

    @Test
    void shouldSaveAndFindEtapeSuiviByStageId() {
        Stage stage = createStageForRepositoryTest();
        LocalDate dateDebut = LocalDate.now();
        EtapeSuivi etapeSuivi = new EtapeSuivi();
        etapeSuivi.setTitre("Préparation du rapport");
        etapeSuivi.setDateDebut(dateDebut);
        etapeSuivi.setDateFin(dateDebut.plusDays(1));
        etapeSuivi.setStatut(StatutEtape.VALIDEE);
        etapeSuivi.setCommentaireValidation("Étape validée après vérification.");
        etapeSuivi.setStage(stage);

        EtapeSuivi etapeEnregistree = etapeSuiviRepository.save(etapeSuivi);
        Long stageId = stage.getId();

        assertNotNull(etapeEnregistree.getId());

        entityManager.flush();
        entityManager.clear();

        var result = etapeSuiviRepository.findByStageIdOrderByDateDebutAsc(stageId);

        assertEquals(1, result.size());
        assertEquals(etapeSuivi.getTitre(), result.get(0).getTitre());
        assertEquals(dateDebut, result.get(0).getDateDebut());
        assertEquals(StatutEtape.VALIDEE, result.get(0).getStatut());
        assertEquals("Étape validée après vérification.", result.get(0).getCommentaireValidation());
        assertEquals(stageId, result.get(0).getStage().getId());
    }

    @Test
    void shouldSaveAndFindLivrableByStageId() {
        Stage stage = createStageForRepositoryTest();
        LocalDate dateLimite = LocalDate.of(2026, 12, 1);
        LocalDate dateDepot = dateLimite.plusDays(1);
        Livrable livrable = new Livrable();
        livrable.setTitre("Rapport de stage");
        livrable.setDateLimite(dateLimite);
        livrable.setDateDepot(dateDepot);
        livrable.setStatut(StatutLivrable.DEPOSE);
        livrable.setStage(stage);

        Livrable livrableEnregistre = livrableRepository.save(livrable);
        Long stageId = stage.getId();

        assertNotNull(livrableEnregistre.getId());

        entityManager.flush();
        entityManager.clear();

        var result = livrableRepository.findByStageIdOrderByDateLimiteAsc(stageId);

        assertEquals(1, result.size());
        assertEquals(livrable.getTitre(), result.get(0).getTitre());
        assertEquals(dateLimite, result.get(0).getDateLimite());
        assertEquals(dateDepot, result.get(0).getDateDepot());
        assertEquals(StatutLivrable.DEPOSE, result.get(0).getStatut());
        assertEquals(stageId, result.get(0).getStage().getId());
    }

    private Stage createStageForRepositoryTest() {
        String uniqueValue = UUID.randomUUID().toString();

        Etudiant etudiant = new Etudiant();
        etudiant.setMatricule("MAT-" + uniqueValue);
        etudiant.setNom("Etudiant");
        etudiant.setPrenom("Test");
        etudiant.setEmail("etudiant-" + uniqueValue + "@example.com");
        Etudiant savedEtudiant = etudiantRepository.save(etudiant);

        Enseignant enseignant = new Enseignant();
        enseignant.setNom("Enseignant");
        enseignant.setPrenom("Test");
        enseignant.setEmail("enseignant-" + uniqueValue + "@example.com");
        Enseignant savedEnseignant = enseignantRepository.save(enseignant);

        Entreprise entreprise = new Entreprise();
        entreprise.setRaisonSociale("Entreprise " + uniqueValue);
        entreprise.setEmail("entreprise-" + uniqueValue + "@example.com");
        Entreprise savedEntreprise = entrepriseRepository.save(entreprise);

        LocalDate dateDebut = LocalDate.now();

        Stage stage = new Stage();
        stage.setSujet("Stage " + uniqueValue);
        stage.setDescription("Test des méthodes du repository.");
        stage.setDateDebut(dateDebut);
        stage.setDateFin(dateDebut.plusDays(90));
        stage.setStatut(StatutStage.EN_COURS);
        stage.setEtudiant(savedEtudiant);
        stage.setEnseignant(savedEnseignant);
        stage.setEntreprise(savedEntreprise);

        return stageRepository.save(stage);
    }
}

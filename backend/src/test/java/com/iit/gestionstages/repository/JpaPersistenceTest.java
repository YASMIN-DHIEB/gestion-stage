package com.iit.gestionstages.repository;

import com.iit.gestionstages.entity.Enseignant;
import com.iit.gestionstages.entity.Etudiant;
import com.iit.gestionstages.entity.Entreprise;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutStage;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import java.time.LocalDate;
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

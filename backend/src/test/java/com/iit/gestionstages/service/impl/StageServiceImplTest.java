package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Enseignant;
import com.iit.gestionstages.entity.Entreprise;
import com.iit.gestionstages.entity.Etudiant;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutStage;
import com.iit.gestionstages.repository.StageRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StageServiceImplTest {

    @Mock
    private StageRepository stageRepository;

    @InjectMocks
    private StageServiceImpl stageService;

    @Test
    void findAll_returnsAllStages() {
        Stage firstStage = newStage(
                "Application de gestion", "Développement d'une application",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 4, 30),
                StatutStage.EN_COURS, newEtudiant(1L), newEnseignant(1L), newEntreprise(1L)
        );
        Stage secondStage = newStage(
                "Analyse de données", "Création de tableaux de bord",
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 5, 31),
                StatutStage.EN_ATTENTE, newEtudiant(2L), newEnseignant(2L), newEntreprise(2L)
        );
        List<Stage> expectedStages = List.of(firstStage, secondStage);
        when(stageRepository.findAll()).thenReturn(expectedStages);

        List<Stage> result = stageService.findAll();

        assertEquals(expectedStages, result);
        verify(stageRepository).findAll();
    }

    @Test
    void findById_returnsStageWhenExists() {
        Long id = 1L;
        Stage stage = newStage(
                "Application de gestion", "Développement d'une application",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 4, 30),
                StatutStage.EN_COURS, newEtudiant(1L), newEnseignant(1L), newEntreprise(1L)
        );
        when(stageRepository.findById(id)).thenReturn(Optional.of(stage));

        Optional<Stage> result = stageService.findById(id);

        assertTrue(result.isPresent());
        assertSame(stage, result.orElseThrow());
        verify(stageRepository).findById(id);
    }

    @Test
    void findById_returnsEmptyWhenNotExists() {
        Long id = 99L;
        when(stageRepository.findById(id)).thenReturn(Optional.empty());

        Optional<Stage> result = stageService.findById(id);

        assertTrue(result.isEmpty());
        verify(stageRepository).findById(id);
    }

    @Test
    void findByEtudiantId_returnsMatchingStages() {
        Long etudiantId = 1L;
        Stage stage = newStage(
                "Application de gestion", "Développement d'une application",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 4, 30),
                StatutStage.EN_COURS, newEtudiant(etudiantId), newEnseignant(1L), newEntreprise(1L)
        );
        List<Stage> expectedStages = List.of(stage);
        when(stageRepository.findByEtudiantId(etudiantId)).thenReturn(expectedStages);

        List<Stage> result = stageService.findByEtudiantId(etudiantId);

        assertEquals(expectedStages, result);
        verify(stageRepository).findByEtudiantId(etudiantId);
    }

    @Test
    void findByEnseignantId_returnsMatchingStages() {
        Long enseignantId = 1L;
        Stage stage = newStage(
                "Application de gestion", "Développement d'une application",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 4, 30),
                StatutStage.EN_COURS, newEtudiant(1L), newEnseignant(enseignantId), newEntreprise(1L)
        );
        List<Stage> expectedStages = List.of(stage);
        when(stageRepository.findByEnseignantId(enseignantId)).thenReturn(expectedStages);

        List<Stage> result = stageService.findByEnseignantId(enseignantId);

        assertEquals(expectedStages, result);
        verify(stageRepository).findByEnseignantId(enseignantId);
    }

    @Test
    void findByEntrepriseId_returnsMatchingStages() {
        Long entrepriseId = 1L;
        Stage stage = newStage(
                "Application de gestion", "Développement d'une application",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 4, 30),
                StatutStage.EN_COURS, newEtudiant(1L), newEnseignant(1L), newEntreprise(entrepriseId)
        );
        List<Stage> expectedStages = List.of(stage);
        when(stageRepository.findByEntrepriseId(entrepriseId)).thenReturn(expectedStages);

        List<Stage> result = stageService.findByEntrepriseId(entrepriseId);

        assertEquals(expectedStages, result);
        verify(stageRepository).findByEntrepriseId(entrepriseId);
    }

    @Test
    void create_savesStage() {
        Stage stage = newStage(
                "Application de gestion", "Développement d'une application",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 4, 30),
                StatutStage.EN_ATTENTE, newEtudiant(1L), newEnseignant(1L), newEntreprise(1L)
        );
        when(stageRepository.save(stage)).thenReturn(stage);

        Stage result = stageService.create(stage);

        assertSame(stage, result);
        verify(stageRepository).save(stage);
    }

    @Test
    void update_updatesExistingStage() {
        Long id = 1L;
        Stage existingStage = newStage(
                "Ancien sujet", "Ancienne description",
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 4, 30),
                StatutStage.EN_ATTENTE, newEtudiant(1L), newEnseignant(1L), newEntreprise(1L)
        );
        Etudiant updatedEtudiant = newEtudiant(2L);
        Enseignant updatedEnseignant = newEnseignant(2L);
        Entreprise updatedEntreprise = newEntreprise(2L);
        Stage updatedStage = newStage(
                "Application de gestion", "Développement d'une application",
                LocalDate.of(2026, 5, 1), LocalDate.of(2026, 8, 31),
                StatutStage.EN_COURS, updatedEtudiant, updatedEnseignant, updatedEntreprise
        );
        when(stageRepository.findById(id)).thenReturn(Optional.of(existingStage));
        when(stageRepository.save(existingStage)).thenReturn(existingStage);

        Stage result = stageService.update(id, updatedStage);

        assertSame(existingStage, result);
        assertEquals("Application de gestion", existingStage.getSujet());
        assertEquals("Développement d'une application", existingStage.getDescription());
        assertEquals(LocalDate.of(2026, 5, 1), existingStage.getDateDebut());
        assertEquals(LocalDate.of(2026, 8, 31), existingStage.getDateFin());
        assertEquals(StatutStage.EN_COURS, existingStage.getStatut());
        assertSame(updatedEtudiant, existingStage.getEtudiant());
        assertSame(updatedEnseignant, existingStage.getEnseignant());
        assertSame(updatedEntreprise, existingStage.getEntreprise());
        verify(stageRepository).findById(id);
        verify(stageRepository).save(existingStage);
    }

    @Test
    void update_throwsExceptionWhenStageNotExists() {
        Long id = 99L;
        Stage stage = newStage(
                "Application de gestion", "Développement d'une application",
                LocalDate.of(2026, 5, 1), LocalDate.of(2026, 8, 31),
                StatutStage.EN_COURS, newEtudiant(1L), newEnseignant(1L), newEntreprise(1L)
        );
        when(stageRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> stageService.update(id, stage));

        verify(stageRepository).findById(id);
        verify(stageRepository, never()).save(any(Stage.class));
    }

    @Test
    void deleteById_deletesOnlyTheExistingStage() {
        Long id = 1L;
        Stage stage = newStage("Application", "Description",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1),
                StatutStage.EN_COURS, newEtudiant(1L), newEnseignant(1L), newEntreprise(1L));
        when(stageRepository.findById(id)).thenReturn(Optional.of(stage));

        stageService.deleteById(id);

        verify(stageRepository).findById(id);
        verify(stageRepository).delete(stage);
    }

    @Test
    void deleteById_throwsWhenStageDoesNotExist() {
        Long id = 99L;
        when(stageRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> stageService.deleteById(id));

        verify(stageRepository).findById(id);
        verify(stageRepository, never()).delete(any(Stage.class));
    }

    private Stage newStage(
            String sujet,
            String description,
            LocalDate dateDebut,
            LocalDate dateFin,
            StatutStage statut,
            Etudiant etudiant,
            Enseignant enseignant,
            Entreprise entreprise
    ) {
        Stage stage = new Stage();
        stage.setSujet(sujet);
        stage.setDescription(description);
        stage.setDateDebut(dateDebut);
        stage.setDateFin(dateFin);
        stage.setStatut(statut);
        stage.setEtudiant(etudiant);
        stage.setEnseignant(enseignant);
        stage.setEntreprise(entreprise);
        return stage;
    }

    private Etudiant newEtudiant(Long id) {
        Etudiant etudiant = new Etudiant();
        etudiant.setId(id);
        etudiant.setMatricule("MAT-" + id);
        etudiant.setNom("Dupont");
        etudiant.setPrenom("Alice");
        etudiant.setEmail("alice" + id + "@example.com");
        return etudiant;
    }

    private Enseignant newEnseignant(Long id) {
        Enseignant enseignant = new Enseignant();
        enseignant.setId(id);
        enseignant.setNom("Martin");
        enseignant.setPrenom("Hugo");
        enseignant.setEmail("hugo" + id + "@example.com");
        return enseignant;
    }

    private Entreprise newEntreprise(Long id) {
        Entreprise entreprise = new Entreprise();
        entreprise.setId(id);
        entreprise.setRaisonSociale("Tech Solutions " + id);
        entreprise.setEmail("contact" + id + "@tech-solutions.example.com");
        return entreprise;
    }
}

package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.EtapeSuivi;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutEtape;
import com.iit.gestionstages.repository.EtapeSuiviRepository;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EtapeSuiviServiceImplTest {

    @Mock
    private EtapeSuiviRepository etapeSuiviRepository;

    @InjectMocks
    private EtapeSuiviServiceImpl etapeSuiviService;

    @Test
    void findAll_returnsAllEtapesSuivi() {
        List<EtapeSuivi> expectedEtapes = List.of(newEtapeSuivi(), newEtapeSuivi());
        when(etapeSuiviRepository.findAll()).thenReturn(expectedEtapes);

        List<EtapeSuivi> result = etapeSuiviService.findAll();

        assertEquals(expectedEtapes, result);
        verify(etapeSuiviRepository).findAll();
    }

    @Test
    void findById_returnsEtapeSuiviWhenExists() {
        Long id = 1L;
        EtapeSuivi etapeSuivi = newEtapeSuivi();
        when(etapeSuiviRepository.findById(id)).thenReturn(Optional.of(etapeSuivi));

        Optional<EtapeSuivi> result = etapeSuiviService.findById(id);

        assertTrue(result.isPresent());
        assertSame(etapeSuivi, result.orElseThrow());
        verify(etapeSuiviRepository).findById(id);
    }

    @Test
    void findById_returnsEmptyWhenNotExists() {
        Long id = 99L;
        when(etapeSuiviRepository.findById(id)).thenReturn(Optional.empty());

        Optional<EtapeSuivi> result = etapeSuiviService.findById(id);

        assertTrue(result.isEmpty());
        verify(etapeSuiviRepository).findById(id);
    }

    @Test
    void findByStageId_returnsEtapesOrderedByDateDebutAsc() {
        Long stageId = 7L;
        List<EtapeSuivi> expectedEtapes = List.of(newEtapeSuivi(), newEtapeSuivi());
        when(etapeSuiviRepository.findByStageIdOrderByDateDebutAsc(stageId))
                .thenReturn(expectedEtapes);

        List<EtapeSuivi> result = etapeSuiviService.findByStageId(stageId);

        assertSame(expectedEtapes, result);
        verify(etapeSuiviRepository).findByStageIdOrderByDateDebutAsc(stageId);
    }

    @Test
    void save_savesValidatedEtapeWithComment() {
        EtapeSuivi etapeSuivi = newEtapeSuivi();
        etapeSuivi.setStatut(StatutEtape.VALIDEE);
        etapeSuivi.setCommentaireValidation("Étape validée après vérification.");
        when(etapeSuiviRepository.save(etapeSuivi)).thenReturn(etapeSuivi);

        EtapeSuivi result = etapeSuiviService.save(etapeSuivi);

        assertSame(etapeSuivi, result);
        assertEquals("Étape validée après vérification.", result.getCommentaireValidation());
        verify(etapeSuiviRepository).save(etapeSuivi);
    }

    @Test
    void deleteById_deletesEtapeSuivi() {
        Long id = 1L;

        etapeSuiviService.deleteById(id);

        verify(etapeSuiviRepository).deleteById(id);
    }

    private EtapeSuivi newEtapeSuivi() {
        EtapeSuivi etapeSuivi = new EtapeSuivi();
        etapeSuivi.setTitre("Préparation du rapport");
        etapeSuivi.setDateDebut(LocalDate.of(2026, 12, 27));
        etapeSuivi.setStatut(StatutEtape.EN_COURS);
        etapeSuivi.setStage(new Stage());
        return etapeSuivi;
    }
}

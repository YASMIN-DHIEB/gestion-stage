package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Reunion;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.repository.ReunionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReunionServiceImplTest {

    @Mock
    private ReunionRepository reunionRepository;

    @InjectMocks
    private ReunionServiceImpl reunionService;

    @Test
    void findAll_returnsAllReunions() {
        List<Reunion> expectedReunions = List.of(newReunion(), newReunion());
        when(reunionRepository.findAll()).thenReturn(expectedReunions);

        List<Reunion> result = reunionService.findAll();

        assertEquals(expectedReunions, result);
        verify(reunionRepository).findAll();
    }

    @Test
    void findById_returnsReunionWhenExists() {
        Long id = 1L;
        Reunion reunion = newReunion();
        when(reunionRepository.findById(id)).thenReturn(Optional.of(reunion));

        Optional<Reunion> result = reunionService.findById(id);

        assertTrue(result.isPresent());
        assertSame(reunion, result.orElseThrow());
        verify(reunionRepository).findById(id);
    }

    @Test
    void findById_returnsEmptyWhenNotExists() {
        Long id = 99L;
        when(reunionRepository.findById(id)).thenReturn(Optional.empty());

        Optional<Reunion> result = reunionService.findById(id);

        assertTrue(result.isEmpty());
        verify(reunionRepository).findById(id);
    }

    @Test
    void findByStageId_returnsReunionsOrderedByDateHeure() {
        Long stageId = 7L;
        List<Reunion> expectedReunions = List.of(newReunion(), newReunion());
        when(reunionRepository.findByStageIdOrderByDateHeureAsc(stageId))
                .thenReturn(expectedReunions);

        List<Reunion> result = reunionService.findByStageId(stageId);

        assertSame(expectedReunions, result);
        verify(reunionRepository).findByStageIdOrderByDateHeureAsc(stageId);
    }

    @Test
    void save_savesReunion() {
        Reunion reunion = newReunion();
        when(reunionRepository.save(reunion)).thenReturn(reunion);

        Reunion result = reunionService.save(reunion);

        assertSame(reunion, result);
        verify(reunionRepository).save(reunion);
    }

    @Test
    void deleteById_deletesReunion() {
        Long id = 1L;

        reunionService.deleteById(id);

        verify(reunionRepository).deleteById(id);
    }

    private Reunion newReunion() {
        Reunion reunion = new Reunion();
        reunion.setDateHeure(LocalDateTime.of(2026, 12, 27, 10, 0));
        reunion.setSujet("Réunion de suivi");
        reunion.setStage(new Stage());
        return reunion;
    }
}

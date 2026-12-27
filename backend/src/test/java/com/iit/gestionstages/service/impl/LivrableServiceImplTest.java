package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Livrable;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutLivrable;
import com.iit.gestionstages.repository.LivrableRepository;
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
class LivrableServiceImplTest {

    @Mock
    private LivrableRepository livrableRepository;

    @InjectMocks
    private LivrableServiceImpl livrableService;

    @Test
    void findAll_returnsAllLivrables() {
        List<Livrable> expectedLivrables = List.of(newLivrable(), newLivrable());
        when(livrableRepository.findAll()).thenReturn(expectedLivrables);

        List<Livrable> result = livrableService.findAll();

        assertEquals(expectedLivrables, result);
        verify(livrableRepository).findAll();
    }

    @Test
    void findById_returnsLivrableWhenExists() {
        Long id = 1L;
        Livrable livrable = newLivrable();
        when(livrableRepository.findById(id)).thenReturn(Optional.of(livrable));

        Optional<Livrable> result = livrableService.findById(id);

        assertTrue(result.isPresent());
        assertSame(livrable, result.orElseThrow());
        verify(livrableRepository).findById(id);
    }

    @Test
    void findById_returnsEmptyWhenNotExists() {
        Long id = 99L;
        when(livrableRepository.findById(id)).thenReturn(Optional.empty());

        Optional<Livrable> result = livrableService.findById(id);

        assertTrue(result.isEmpty());
        verify(livrableRepository).findById(id);
    }

    @Test
    void findByStageId_returnsLivrablesOrderedByDateLimiteAsc() {
        Long stageId = 7L;
        List<Livrable> expectedLivrables = List.of(newLivrable(), newLivrable());
        when(livrableRepository.findByStageIdOrderByDateLimiteAsc(stageId))
                .thenReturn(expectedLivrables);

        List<Livrable> result = livrableService.findByStageId(stageId);

        assertSame(expectedLivrables, result);
        verify(livrableRepository).findByStageIdOrderByDateLimiteAsc(stageId);
    }

    @Test
    void save_savesLivrable() {
        Livrable livrable = newLivrable();
        when(livrableRepository.save(livrable)).thenReturn(livrable);

        Livrable result = livrableService.save(livrable);

        assertSame(livrable, result);
        verify(livrableRepository).save(livrable);
    }

    @Test
    void deleteById_deletesLivrable() {
        Long id = 1L;

        livrableService.deleteById(id);

        verify(livrableRepository).deleteById(id);
    }

    private Livrable newLivrable() {
        Livrable livrable = new Livrable();
        livrable.setTitre("Rapport de stage");
        livrable.setDateLimite(LocalDate.of(2026, 12, 31));
        livrable.setStatut(StatutLivrable.EN_ATTENTE);
        livrable.setStage(new Stage());
        return livrable;
    }
}

package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Observation;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.TypeObservation;
import com.iit.gestionstages.repository.ObservationRepository;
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
class ObservationServiceImplTest {

    @Mock
    private ObservationRepository observationRepository;

    @InjectMocks
    private ObservationServiceImpl observationService;

    @Test
    void findAll_returnsAllObservations() {
        List<Observation> expectedObservations = List.of(newObservation(), newObservation());
        when(observationRepository.findAll()).thenReturn(expectedObservations);

        List<Observation> result = observationService.findAll();

        assertEquals(expectedObservations, result);
        verify(observationRepository).findAll();
    }

    @Test
    void findById_returnsObservationWhenExists() {
        Long id = 1L;
        Observation observation = newObservation();
        when(observationRepository.findById(id)).thenReturn(Optional.of(observation));

        Optional<Observation> result = observationService.findById(id);

        assertTrue(result.isPresent());
        assertSame(observation, result.orElseThrow());
        verify(observationRepository).findById(id);
    }

    @Test
    void findById_returnsEmptyWhenNotExists() {
        Long id = 99L;
        when(observationRepository.findById(id)).thenReturn(Optional.empty());

        Optional<Observation> result = observationService.findById(id);

        assertTrue(result.isEmpty());
        verify(observationRepository).findById(id);
    }

    @Test
    void findByStageId_returnsObservationsOrderedByDateObservationDesc() {
        Long stageId = 7L;
        List<Observation> expectedObservations = List.of(newObservation(), newObservation());
        when(observationRepository.findByStageIdOrderByDateObservationDesc(stageId))
                .thenReturn(expectedObservations);

        List<Observation> result = observationService.findByStageId(stageId);

        assertSame(expectedObservations, result);
        verify(observationRepository).findByStageIdOrderByDateObservationDesc(stageId);
    }

    @Test
    void save_savesObservation() {
        Observation observation = newObservation();
        when(observationRepository.save(observation)).thenReturn(observation);

        Observation result = observationService.save(observation);

        assertSame(observation, result);
        verify(observationRepository).save(observation);
    }

    @Test
    void deleteById_deletesObservation() {
        Long id = 1L;

        observationService.deleteById(id);

        verify(observationRepository).deleteById(id);
    }

    private Observation newObservation() {
        Observation observation = new Observation();
        observation.setDateObservation(LocalDate.of(2026, 12, 27));
        observation.setContenu("Observation de suivi");
        observation.setType(TypeObservation.REMARQUE);
        observation.setStage(new Stage());
        return observation;
    }
}

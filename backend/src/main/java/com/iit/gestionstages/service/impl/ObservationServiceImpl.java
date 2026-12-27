package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Observation;
import com.iit.gestionstages.repository.ObservationRepository;
import com.iit.gestionstages.service.ObservationService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ObservationServiceImpl implements ObservationService {

    private final ObservationRepository observationRepository;

    public ObservationServiceImpl(ObservationRepository observationRepository) {
        this.observationRepository = observationRepository;
    }

    @Override
    public List<Observation> findAll() {
        return observationRepository.findAll();
    }

    @Override
    public Optional<Observation> findById(Long id) {
        return observationRepository.findById(id);
    }

    @Override
    public List<Observation> findByStageId(Long stageId) {
        return observationRepository.findByStageIdOrderByDateObservationDesc(stageId);
    }

    @Override
    public Observation save(Observation observation) {
        return observationRepository.save(observation);
    }

    @Override
    public void deleteById(Long id) {
        observationRepository.deleteById(id);
    }
}

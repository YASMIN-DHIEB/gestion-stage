package com.iit.gestionstages.service;

import com.iit.gestionstages.entity.Observation;

import java.util.List;
import java.util.Optional;

public interface ObservationService {

    List<Observation> findAll();

    Optional<Observation> findById(Long id);

    List<Observation> findByStageId(Long stageId);

    Observation save(Observation observation);

    void deleteById(Long id);
}

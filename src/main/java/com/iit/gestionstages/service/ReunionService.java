package com.iit.gestionstages.service;

import com.iit.gestionstages.entity.Reunion;

import java.util.List;
import java.util.Optional;

public interface ReunionService {

    List<Reunion> findAll();

    Optional<Reunion> findById(Long id);

    List<Reunion> findByStageId(Long stageId);

    Reunion save(Reunion reunion);

    void deleteById(Long id);
}

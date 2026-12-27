package com.iit.gestionstages.service;

import com.iit.gestionstages.entity.EtapeSuivi;

import java.util.List;
import java.util.Optional;

public interface EtapeSuiviService {

    List<EtapeSuivi> findAll();

    Optional<EtapeSuivi> findById(Long id);

    List<EtapeSuivi> findByStageId(Long stageId);

    EtapeSuivi save(EtapeSuivi etapeSuivi);

    void deleteById(Long id);
}

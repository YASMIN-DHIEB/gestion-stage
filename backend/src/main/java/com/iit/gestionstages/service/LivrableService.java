package com.iit.gestionstages.service;

import com.iit.gestionstages.entity.Livrable;

import java.util.List;
import java.util.Optional;

public interface LivrableService {

    List<Livrable> findAll();

    Optional<Livrable> findById(Long id);

    List<Livrable> findByStageId(Long stageId);

    Livrable save(Livrable livrable);

    void deleteById(Long id);
}

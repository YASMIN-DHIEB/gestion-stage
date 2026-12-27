package com.iit.gestionstages.service;

import com.iit.gestionstages.entity.Stage;

import java.util.List;
import java.util.Optional;

public interface StageService {

    List<Stage> findAll();

    Optional<Stage> findById(Long id);

    List<Stage> findByEtudiantId(Long etudiantId);

    List<Stage> findByEnseignantId(Long enseignantId);

    List<Stage> findByEntrepriseId(Long entrepriseId);

    Stage create(Stage stage);

    Stage update(Long id, Stage stage);

    void deleteById(Long id);
}

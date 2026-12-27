package com.iit.gestionstages.repository;

import com.iit.gestionstages.entity.Stage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StageRepository extends JpaRepository<Stage, Long> {

    List<Stage> findByEtudiantId(Long etudiantId);

    List<Stage> findByEnseignantId(Long enseignantId);

    List<Stage> findByEntrepriseId(Long entrepriseId);
}

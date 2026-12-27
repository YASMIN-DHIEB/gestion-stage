package com.iit.gestionstages.repository;

import com.iit.gestionstages.entity.EtapeSuivi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtapeSuiviRepository extends JpaRepository<EtapeSuivi, Long> {

    List<EtapeSuivi> findByStageId(Long stageId);

    List<EtapeSuivi> findByStageIdOrderByDateDebutAsc(Long stageId);
}

package com.iit.gestionstages.repository;

import com.iit.gestionstages.entity.Suivi;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SuiviRepository extends JpaRepository<Suivi, Long> {
    List<Suivi> findByStageIdOrderByDateDesc(Long stageId);
}

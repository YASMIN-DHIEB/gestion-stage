package com.iit.gestionstages.suivi;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SuiviRepository extends JpaRepository<Suivi, Long> {
    List<Suivi> findByStageIdOrderByDateDesc(Long stageId);
}

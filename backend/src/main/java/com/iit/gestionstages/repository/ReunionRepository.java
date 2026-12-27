package com.iit.gestionstages.repository;

import com.iit.gestionstages.entity.Reunion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {

    List<Reunion> findByStageId(Long stageId);

    List<Reunion> findByStageIdOrderByDateHeureAsc(Long stageId);
}

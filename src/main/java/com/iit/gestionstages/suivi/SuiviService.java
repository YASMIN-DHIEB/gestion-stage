package com.iit.gestionstages.suivi;

import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.service.StageService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class SuiviService {
    private final SuiviRepository repository;
    private final StageService stageService;

    public SuiviService(SuiviRepository repository, StageService stageService) {
        this.repository = repository;
        this.stageService = stageService;
    }

    public List<Suivi> findByStage(Long stageId) {
        return repository.findByStageIdOrderByDateDesc(stageId);
    }

    public Suivi create(Long stageId, SuiviRequest request) {
        Stage stage = stageService.findById(stageId)
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + stageId));
        return repository.save(new Suivi(stage, request));
    }

    public Long stageOf(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Élément introuvable : " + id))
                .getStage().getId();
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Suivi valider(Long id) {
        Suivi suivi = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Élément introuvable : " + id));
        suivi.valider();
        return suivi;
    }
}

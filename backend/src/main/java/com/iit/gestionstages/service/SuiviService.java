package com.iit.gestionstages.service;

import com.iit.gestionstages.dto.SuiviRequest;
import com.iit.gestionstages.entity.Suivi;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.TypeSuivi;
import com.iit.gestionstages.repository.SuiviRepository;
import com.iit.gestionstages.security.Access;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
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

    public Suivi create(Long stageId, SuiviRequest request, Access.Me creator) {
        boolean studentType = request.type() == TypeSuivi.AVANCEMENT || request.type() == TypeSuivi.LIVRABLE;
        boolean allowed = creator.role().equals("ADMIN")
                || creator.role().equals("STUDENT") && studentType
                || creator.role().equals("TEACHER") && !studentType;
        if (!allowed) {
            throw new AccessDeniedException("Action non autorisée pour votre rôle");
        }
        Stage stage = stageService.findById(stageId)
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + stageId));
        Suivi suivi = new Suivi(stage, request.type(), request.titre(),
                request.contenu(), request.lien(), request.date());
        return repository.save(suivi);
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

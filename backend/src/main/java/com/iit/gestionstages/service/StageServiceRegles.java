package com.iit.gestionstages.service;

import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutStage;
import com.iit.gestionstages.service.impl.StageServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Checks the rules, then delegates to StageServiceImpl. Used by both the web pages and the API. */
@Service
@Primary
@Transactional
public class StageServiceRegles implements StageService {
    private final StageServiceImpl service;
    private final boolean actives;

    public StageServiceRegles(StageServiceImpl service, @Value("${app.rules.enabled:true}") boolean actives) {
        this.service = service;
        this.actives = actives;
    }

    @Override
    public Stage create(Stage stage) {
        verifier(null, null, stage);
        return service.create(stage);
    }

    @Override
    public Stage update(Long id, Stage stage) {
        // The caller may pass the stored object itself, so read the old status from it
        StatutStage ancien = service.findById(id).map(Stage::getStatut).orElse(null);
        verifier(id, ancien, stage);
        return service.update(id, stage);
    }

    private void verifier(Long id, StatutStage ancien, Stage stage) {
        if (actives) {
            ReglesStage.verifier(id, ancien, stage,
                    service.findByEtudiantId(stage.getEtudiant().getId()), LocalDate.now());
        }
    }

    @Override
    public List<Stage> findAll() { return service.findAll(); }

    @Override
    public Optional<Stage> findById(Long id) { return service.findById(id); }

    @Override
    public List<Stage> findByEtudiantId(Long id) { return service.findByEtudiantId(id); }

    @Override
    public List<Stage> findByEnseignantId(Long id) { return service.findByEnseignantId(id); }

    @Override
    public List<Stage> findByEntrepriseId(Long id) { return service.findByEntrepriseId(id); }

    @Override
    public void deleteById(Long id) { service.deleteById(id); }
}

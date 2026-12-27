package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.repository.StageRepository;
import com.iit.gestionstages.service.StageService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class StageServiceImpl implements StageService {

    private final StageRepository stageRepository;

    public StageServiceImpl(StageRepository stageRepository) {
        this.stageRepository = stageRepository;
    }

    @Override
    public List<Stage> findAll() {
        return stageRepository.findAll();
    }

    @Override
    public Optional<Stage> findById(Long id) {
        return stageRepository.findById(id);
    }

    @Override
    public List<Stage> findByEtudiantId(Long etudiantId) {
        return stageRepository.findByEtudiantId(etudiantId);
    }

    @Override
    public List<Stage> findByEnseignantId(Long enseignantId) {
        return stageRepository.findByEnseignantId(enseignantId);
    }

    @Override
    public List<Stage> findByEntrepriseId(Long entrepriseId) {
        return stageRepository.findByEntrepriseId(entrepriseId);
    }

    @Override
    public Stage create(Stage stage) {
        return stageRepository.save(stage);
    }

    @Override
    public Stage update(Long id, Stage stage) {
        Stage existingStage = stageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Stage non trouvé avec l'id : " + id
                ));

        existingStage.setSujet(stage.getSujet());
        existingStage.setDescription(stage.getDescription());
        existingStage.setDateDebut(stage.getDateDebut());
        existingStage.setDateFin(stage.getDateFin());
        existingStage.setStatut(stage.getStatut());
        existingStage.setEtudiant(stage.getEtudiant());
        existingStage.setEnseignant(stage.getEnseignant());
        existingStage.setEntreprise(stage.getEntreprise());

        return stageRepository.save(existingStage);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Stage stage = stageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Stage non trouvé avec l'id : " + id
                ));
        stageRepository.delete(stage);
    }
}

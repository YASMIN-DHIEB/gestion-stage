package com.iit.gestionstages.controller.rest;
import com.iit.gestionstages.dto.StageRequest;
import com.iit.gestionstages.dto.StageResponse;
import com.iit.gestionstages.dto.StatistiquesResponse;
import com.iit.gestionstages.dto.mapper.StageMapper;
import com.iit.gestionstages.entity.Enseignant;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutStage;
import com.iit.gestionstages.service.EnseignantService;
import com.iit.gestionstages.service.EntrepriseService;
import com.iit.gestionstages.service.EtudiantService;
import com.iit.gestionstages.service.StageService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
/**
 * Keeps a transaction open while entities are converted to DTOs
 * (spring.jpa.open-in-view is false). Business rules stay in the services.
 */
@Component
@Transactional
public class StageApiFacade {
    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    public StageApiFacade(StageService stageService, EtudiantService etudiantService,
                          EnseignantService enseignantService, EntrepriseService entrepriseService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
    }
        public void delete(Long id) {
        stageService.deleteById(id);
    }
    @Transactional(readOnly = true)
    public List<StageResponse> search(Long etudiantId, Long enseignantId) {
        List<Stage> stages;
        if (etudiantId != null) {
            stages = stageService.findByEtudiantId(etudiantId);
        } else if (enseignantId != null) {
            stages = stageService.findByEnseignantId(enseignantId);
        } else {
            stages = stageService.findAll();
        }
        return stages.stream().map(StageMapper::toResponse).toList();
    }
    @Transactional(readOnly = true)
    public StageResponse findById(Long id) {
        return StageMapper.toResponse(getStage(id));
    }
    public StageResponse create(StageRequest request) {
        return StageMapper.toResponse(stageService.create(toEntity(request)));
    }
    public StageResponse update(Long id, StageRequest request) {
        return StageMapper.toResponse(stageService.update(id, toEntity(request)));
    }
    public StageResponse affecterEnseignant(Long stageId, Long enseignantId) {
        Stage stage = getStage(stageId);
        stage.setEnseignant(getEnseignant(enseignantId));
        return StageMapper.toResponse(stageService.update(stageId, stage));
    }
    @Transactional(readOnly = true)
    public StatistiquesResponse statistiques() {
        List<Stage> stages = stageService.findAll();
        Map<StatutStage, Long> parStatut = new EnumMap<>(StatutStage.class);
        for (StatutStage statut : StatutStage.values()) {
            parStatut.put(statut, stages.stream().filter(s -> s.getStatut() == statut).count());
        }
        long sansEnseignant = stages.stream().filter(s -> s.getEnseignant() == null).count();
        return new StatistiquesResponse(stages.size(), sansEnseignant, parStatut);
    }
    private Stage getStage(Long id) {
        return stageService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Stage introuvable : " + id));
    }
    private Enseignant getEnseignant(Long id) {
        return enseignantService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Enseignant introuvable : " + id));
    }
    private Stage toEntity(StageRequest r) {
        Stage stage = new Stage();
        stage.setSujet(r.sujet());
        stage.setDescription(r.description());
        stage.setDateDebut(r.dateDebut());
        stage.setDateFin(r.dateFin());
        stage.setStatut(r.statut() == null ? StatutStage.EN_ATTENTE : r.statut());
        stage.setEtudiant(etudiantService.findById(r.etudiantId())
                .orElseThrow(() -> new EntityNotFoundException("Étudiant introuvable : " + r.etudiantId())));
        stage.setEntreprise(entrepriseService.findById(r.entrepriseId())
                .orElseThrow(() -> new EntityNotFoundException("Entreprise introuvable : " + r.entrepriseId())));
        stage.setEnseignant(getEnseignant(r.enseignantId()));
        return stage;
    }
}
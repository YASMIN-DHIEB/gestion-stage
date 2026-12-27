package com.iit.gestionstages.controller.rest;

import com.iit.gestionstages.dto.SuiviRequest;
import com.iit.gestionstages.dto.SuiviView;
import com.iit.gestionstages.security.Access;
import com.iit.gestionstages.service.StageApiFacade;
import com.iit.gestionstages.service.SuiviService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Returns SuiviView records, never the entity. */
@RestController
@RequestMapping("/api")
public class SuiviRestController {
    private final SuiviService service;

    private final Access access;
    private final StageApiFacade stages;

    public SuiviRestController(SuiviService service, Access access, StageApiFacade stages) {
        this.service = service;
        this.access = access;
        this.stages = stages;
    }

    @GetMapping("/stages/{stageId}/suivis")
    public List<SuiviView> list(@PathVariable Long stageId) {
        checkStage(stageId);
        return service.findByStage(stageId).stream().map(SuiviView::of).toList();
    }

    @PostMapping("/stages/{stageId}/suivis")
    public SuiviView create(@PathVariable Long stageId, @Valid @RequestBody SuiviRequest request) {
        checkStage(stageId);
        return SuiviView.of(service.create(stageId, request, access.me()));
    }

    @PutMapping("/suivis/{id}/valider")
    public SuiviView valider(@PathVariable Long id) {
        checkStage(service.stageOf(id));
        return SuiviView.of(service.valider(id));
    }

    @DeleteMapping("/suivis/{id}")
    public void delete(@PathVariable Long id) {
        checkStage(service.stageOf(id));
        service.delete(id);
    }

    private void checkStage(Long stageId) {
        var stage = stages.findById(stageId);
        access.checkStage(stage.etudiantId(), stage.enseignantId());
    }
}

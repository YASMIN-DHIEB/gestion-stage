package com.iit.gestionstages.controller.rest;

import com.iit.gestionstages.dto.StageRequest;
import com.iit.gestionstages.dto.StageResponse;
import com.iit.gestionstages.dto.StatistiquesResponse;
import com.iit.gestionstages.security.Access;
import com.iit.gestionstages.service.StageApiFacade;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/stages")
public class StageRestController {

    private final StageApiFacade facade;

    private final Access access;

    public StageRestController(StageApiFacade facade, Access access) {
        this.facade = facade;
        this.access = access;
    }

    @GetMapping
    public List<StageResponse> search(@RequestParam(required = false) Long etudiantId,
                                      @RequestParam(required = false) Long enseignantId) {
        var me = access.me(); // students and teachers only ever get their own
        if (me.role().equals("STUDENT")) return facade.search(me.id(), null);
        if (me.role().equals("TEACHER")) return facade.search(null, me.id());
        return facade.search(etudiantId, enseignantId);
    }

    @GetMapping("/statistiques")
    public StatistiquesResponse statistiques() {
        return facade.statistiques();
    }

    @GetMapping("/{id}")
    public StageResponse findById(@PathVariable Long id) {
        StageResponse stage = facade.findById(id);
        access.checkStage(stage.etudiantId(), stage.enseignantId());
        return stage;
    }

    @PostMapping
    public ResponseEntity<StageResponse> create(@Valid @RequestBody StageRequest request) {
        StageResponse saved = facade.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.id()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @PutMapping("/{id}")
    public StageResponse update(@PathVariable Long id, @Valid @RequestBody StageRequest request) {
        return facade.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        facade.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/enseignant/{enseignantId}")
    public StageResponse affecter(@PathVariable Long id, @PathVariable Long enseignantId) {
        return facade.affecterEnseignant(id, enseignantId);
    }
}

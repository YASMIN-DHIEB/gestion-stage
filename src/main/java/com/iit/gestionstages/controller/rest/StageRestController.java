package com.iit.gestionstages.controller.rest;

import com.iit.gestionstages.dto.StageRequest;
import com.iit.gestionstages.dto.StageResponse;
import com.iit.gestionstages.dto.StatistiquesResponse;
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

    public StageRestController(StageApiFacade facade) {
        this.facade = facade;
    }

    @GetMapping
    public List<StageResponse> search(@RequestParam(required = false) Long etudiantId,
            @RequestParam(required = false) Long enseignantId) {
        return facade.search(etudiantId, enseignantId);
    }

    @GetMapping("/statistiques")
    public StatistiquesResponse statistiques() {
        return facade.statistiques();
    }

    @GetMapping("/{id}")
    public StageResponse findById(@PathVariable Long id) {
        return facade.findById(id);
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

    @PutMapping("/{id}/enseignant/{enseignantId}")
    public StageResponse affecter(@PathVariable Long id, @PathVariable Long enseignantId) {
        return facade.affecterEnseignant(id, enseignantId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        facade.delete(id);
        return ResponseEntity.noContent().build();
    }
}
package com.iit.gestionstages.controller.rest;
import com.iit.gestionstages.dto.EnseignantRequest;
import com.iit.gestionstages.dto.EnseignantResponse;
import com.iit.gestionstages.dto.mapper.EnseignantMapper;
import com.iit.gestionstages.entity.Enseignant;
import com.iit.gestionstages.service.EnseignantService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;
@RestController
@RequestMapping("/api/enseignants")
public class EnseignantRestController {
    private final EnseignantService enseignantService;
    public EnseignantRestController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }
    @GetMapping
    public List<EnseignantResponse> findAll() {
        return enseignantService.findAll().stream().map(EnseignantMapper::toResponse).toList();
    }
    @GetMapping("/{id}")
    public EnseignantResponse findById(@PathVariable Long id) {
        Enseignant entity = enseignantService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Enseignant introuvable : " + id));
        return EnseignantMapper.toResponse(entity);
    }
    @PostMapping
    public ResponseEntity<EnseignantResponse> create(@Valid @RequestBody EnseignantRequest request) {
        Enseignant saved = enseignantService.create(EnseignantMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(EnseignantMapper.toResponse(saved));
    }
    @PutMapping("/{id}")
    public EnseignantResponse update(@PathVariable Long id, @Valid @RequestBody EnseignantRequest request) {
        return EnseignantMapper.toResponse(enseignantService.update(id, EnseignantMapper.toEntity(request)));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        enseignantService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
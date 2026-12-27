package com.iit.gestionstages.controller.rest;
import com.iit.gestionstages.dto.EtudiantRequest;
import com.iit.gestionstages.dto.EtudiantResponse;
import com.iit.gestionstages.dto.mapper.EtudiantMapper;
import com.iit.gestionstages.entity.Etudiant;
import com.iit.gestionstages.service.EtudiantService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;
@RestController
@RequestMapping("/api/etudiants")
public class EtudiantRestController {
    private final EtudiantService etudiantService;
    public EtudiantRestController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }
    @GetMapping
    public List<EtudiantResponse> findAll() {
        return etudiantService.findAll().stream().map(EtudiantMapper::toResponse).toList();
    }
    @GetMapping("/{id}")
    public EtudiantResponse findById(@PathVariable Long id) {
        Etudiant entity = etudiantService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Étudiant introuvable : " + id));
        return EtudiantMapper.toResponse(entity);
    }
    @PostMapping
    public ResponseEntity<EtudiantResponse> create(@Valid @RequestBody EtudiantRequest request) {
        Etudiant saved = etudiantService.create(EtudiantMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(EtudiantMapper.toResponse(saved));
    }
    @PutMapping("/{id}")
    public EtudiantResponse update(@PathVariable Long id, @Valid @RequestBody EtudiantRequest request) {
        return EtudiantMapper.toResponse(etudiantService.update(id, EtudiantMapper.toEntity(request)));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        etudiantService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}


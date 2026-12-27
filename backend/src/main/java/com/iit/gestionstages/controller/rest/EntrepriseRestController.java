package com.iit.gestionstages.controller.rest;
import com.iit.gestionstages.dto.EntrepriseRequest;
import com.iit.gestionstages.dto.EntrepriseResponse;
import com.iit.gestionstages.dto.mapper.EntrepriseMapper;
import com.iit.gestionstages.entity.Entreprise;
import com.iit.gestionstages.service.EntrepriseService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;
@RestController
@RequestMapping("/api/entreprises")
public class EntrepriseRestController {
    private final EntrepriseService entrepriseService;
    public EntrepriseRestController(EntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }
    @GetMapping
    public List<EntrepriseResponse> findAll() {
        return entrepriseService.findAll().stream().map(EntrepriseMapper::toResponse).toList();
    }
    @GetMapping("/{id}")
    public EntrepriseResponse findById(@PathVariable Long id) {
        Entreprise entity = entrepriseService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Entreprise introuvable : " + id));
        return EntrepriseMapper.toResponse(entity);
    }
    @PostMapping
    public ResponseEntity<EntrepriseResponse> create(@Valid @RequestBody EntrepriseRequest request) {
        Entreprise saved = entrepriseService.create(EntrepriseMapper.toEntity(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(EntrepriseMapper.toResponse(saved));
    }
    @PutMapping("/{id}")
    public EntrepriseResponse update(@PathVariable Long id, @Valid @RequestBody EntrepriseRequest request) {
        return EntrepriseMapper.toResponse(entrepriseService.update(id, EntrepriseMapper.toEntity(request)));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        entrepriseService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Enseignant;
import com.iit.gestionstages.repository.EnseignantRepository;
import com.iit.gestionstages.service.EnseignantService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EnseignantServiceImpl implements EnseignantService {

    private final EnseignantRepository enseignantRepository;

    public EnseignantServiceImpl(EnseignantRepository enseignantRepository) {
        this.enseignantRepository = enseignantRepository;
    }

    @Override
    public List<Enseignant> findAll() {
        return enseignantRepository.findAll();
    }

    @Override
    public Optional<Enseignant> findById(Long id) {
        return enseignantRepository.findById(id);
    }

    @Override
    public Enseignant create(Enseignant enseignant) {
        return enseignantRepository.save(enseignant);
    }

    @Override
    public Enseignant update(Long id, Enseignant enseignant) {
        Enseignant existingEnseignant = enseignantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Enseignant non trouvé avec l'id : " + id
                ));

        existingEnseignant.setNom(enseignant.getNom());
        existingEnseignant.setPrenom(enseignant.getPrenom());
        existingEnseignant.setEmail(enseignant.getEmail());
        existingEnseignant.setTelephone(enseignant.getTelephone());
        existingEnseignant.setSpecialite(enseignant.getSpecialite());

        return enseignantRepository.save(existingEnseignant);
    }

    @Override
    public void deleteById(Long id) {
        Enseignant enseignant = enseignantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Enseignant non trouvé avec l'id : " + id
                ));

        enseignantRepository.delete(enseignant);
    }
}

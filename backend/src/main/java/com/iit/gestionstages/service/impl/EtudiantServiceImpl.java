package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Etudiant;
import com.iit.gestionstages.repository.EtudiantRepository;
import com.iit.gestionstages.service.EtudiantService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EtudiantServiceImpl implements EtudiantService {

    private final EtudiantRepository etudiantRepository;

    public EtudiantServiceImpl(EtudiantRepository etudiantRepository) {
        this.etudiantRepository = etudiantRepository;
    }

    @Override
    public List<Etudiant> findAll() {
        return etudiantRepository.findAll();
    }

    @Override
    public Optional<Etudiant> findById(Long id) {
        return etudiantRepository.findById(id);
    }

    @Override
    public Etudiant create(Etudiant etudiant) {
        return etudiantRepository.save(etudiant);
    }

    @Override
    public Etudiant update(Long id, Etudiant etudiant) {
        Etudiant existingEtudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Etudiant non trouvé avec l'id : " + id
                ));

        existingEtudiant.setMatricule(etudiant.getMatricule());
        existingEtudiant.setNom(etudiant.getNom());
        existingEtudiant.setPrenom(etudiant.getPrenom());
        existingEtudiant.setEmail(etudiant.getEmail());
        existingEtudiant.setTelephone(etudiant.getTelephone());
        existingEtudiant.setFiliere(etudiant.getFiliere());
        existingEtudiant.setNiveau(etudiant.getNiveau());

        return etudiantRepository.save(existingEtudiant);
    }

    @Override
    public void deleteById(Long id) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Etudiant non trouvé avec l'id : " + id
                ));

        etudiantRepository.delete(etudiant);
    }
}


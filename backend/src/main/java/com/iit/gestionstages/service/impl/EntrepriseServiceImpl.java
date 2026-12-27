package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Entreprise;
import com.iit.gestionstages.repository.EntrepriseRepository;
import com.iit.gestionstages.service.EntrepriseService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EntrepriseServiceImpl implements EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;

    public EntrepriseServiceImpl(EntrepriseRepository entrepriseRepository) {
        this.entrepriseRepository = entrepriseRepository;
    }

    @Override
    public List<Entreprise> findAll() {
        return entrepriseRepository.findAll();
    }

    @Override
    public Optional<Entreprise> findById(Long id) {
        return entrepriseRepository.findById(id);
    }

    @Override
    public Entreprise create(Entreprise entreprise) {
        return entrepriseRepository.save(entreprise);
    }

    @Override
    public Entreprise update(Long id, Entreprise entreprise) {
        Entreprise existingEntreprise = entrepriseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Entreprise non trouvée avec l'id : " + id
                ));

        existingEntreprise.setRaisonSociale(entreprise.getRaisonSociale());
        existingEntreprise.setAdresse(entreprise.getAdresse());
        existingEntreprise.setSecteurActivite(entreprise.getSecteurActivite());
        existingEntreprise.setEmail(entreprise.getEmail());
        existingEntreprise.setTelephone(entreprise.getTelephone());
        existingEntreprise.setSiteWeb(entreprise.getSiteWeb());

        return entrepriseRepository.save(existingEntreprise);
    }

    @Override
    public void deleteById(Long id) {
        Entreprise entreprise = entrepriseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Entreprise non trouvée avec l'id : " + id
                ));

        entrepriseRepository.delete(entreprise);
    }
}

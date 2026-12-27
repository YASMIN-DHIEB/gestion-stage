package com.iit.gestionstages.service;

import com.iit.gestionstages.entity.Entreprise;

import java.util.List;
import java.util.Optional;

public interface EntrepriseService {

    List<Entreprise> findAll();

    Optional<Entreprise> findById(Long id);

    Entreprise create(Entreprise entreprise);

    Entreprise update(Long id, Entreprise entreprise);

    void deleteById(Long id);
}

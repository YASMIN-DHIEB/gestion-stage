package com.iit.gestionstages.service;

import com.iit.gestionstages.entity.Etudiant;

import java.util.List;
import java.util.Optional;

public interface EtudiantService {

    List<Etudiant> findAll();

    Optional<Etudiant> findById(Long id);

    Etudiant create(Etudiant etudiant);

    Etudiant update(Long id, Etudiant etudiant);

    void deleteById(Long id);
}

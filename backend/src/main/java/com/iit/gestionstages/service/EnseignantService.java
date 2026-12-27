package com.iit.gestionstages.service;

import com.iit.gestionstages.entity.Enseignant;

import java.util.List;
import java.util.Optional;

public interface EnseignantService {

    List<Enseignant> findAll();

    Optional<Enseignant> findById(Long id);

    Enseignant create(Enseignant enseignant);

    Enseignant update(Long id, Enseignant enseignant);

    void deleteById(Long id);
}

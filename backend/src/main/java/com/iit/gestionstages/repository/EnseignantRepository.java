package com.iit.gestionstages.repository;

import com.iit.gestionstages.entity.Enseignant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {
    Optional<Enseignant> findByEmailIgnoreCase(String email);
}

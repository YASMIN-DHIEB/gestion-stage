package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Enseignant;
import com.iit.gestionstages.repository.EnseignantRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnseignantServiceImplTest {

    @Mock
    private EnseignantRepository enseignantRepository;

    @InjectMocks
    private EnseignantServiceImpl enseignantService;

    @Test
    void findAll_returnsAllEnseignants() {
        Enseignant firstEnseignant = newEnseignant(
                "Dupont", "Alice", "alice.dupont@example.com",
                "0612345678", "Informatique"
        );
        Enseignant secondEnseignant = newEnseignant(
                "Martin", "Hugo", "hugo.martin@example.com",
                "0698765432", "Gestion"
        );
        List<Enseignant> expectedEnseignants = List.of(firstEnseignant, secondEnseignant);
        when(enseignantRepository.findAll()).thenReturn(expectedEnseignants);

        List<Enseignant> result = enseignantService.findAll();

        assertEquals(expectedEnseignants, result);
        verify(enseignantRepository).findAll();
    }

    @Test
    void findById_returnsEnseignantWhenExists() {
        Long id = 1L;
        Enseignant enseignant = newEnseignant(
                "Dupont", "Alice", "alice.dupont@example.com",
                "0612345678", "Informatique"
        );
        when(enseignantRepository.findById(id)).thenReturn(Optional.of(enseignant));

        Optional<Enseignant> result = enseignantService.findById(id);

        assertTrue(result.isPresent());
        assertSame(enseignant, result.orElseThrow());
        verify(enseignantRepository).findById(id);
    }

    @Test
    void findById_returnsEmptyWhenNotExists() {
        Long id = 99L;
        when(enseignantRepository.findById(id)).thenReturn(Optional.empty());

        Optional<Enseignant> result = enseignantService.findById(id);

        assertTrue(result.isEmpty());
        verify(enseignantRepository).findById(id);
    }

    @Test
    void create_savesEnseignant() {
        Enseignant enseignant = newEnseignant(
                "Dupont", "Alice", "alice.dupont@example.com",
                "0612345678", "Informatique"
        );
        when(enseignantRepository.save(enseignant)).thenReturn(enseignant);

        Enseignant result = enseignantService.create(enseignant);

        assertSame(enseignant, result);
        verify(enseignantRepository).save(enseignant);
    }

    @Test
    void update_updatesExistingEnseignant() {
        Long id = 1L;
        Enseignant existingEnseignant = newEnseignant(
                "AncienNom", "AncienPrenom", "ancien@example.com",
                "0600000000", "Ancienne spécialité"
        );
        Enseignant updatedEnseignant = newEnseignant(
                "Martin", "Hugo", "hugo.martin@example.com",
                "0698765432", "Gestion"
        );
        when(enseignantRepository.findById(id)).thenReturn(Optional.of(existingEnseignant));
        when(enseignantRepository.save(existingEnseignant)).thenReturn(existingEnseignant);

        Enseignant result = enseignantService.update(id, updatedEnseignant);

        assertSame(existingEnseignant, result);
        assertEquals("Martin", existingEnseignant.getNom());
        assertEquals("Hugo", existingEnseignant.getPrenom());
        assertEquals("hugo.martin@example.com", existingEnseignant.getEmail());
        assertEquals("0698765432", existingEnseignant.getTelephone());
        assertEquals("Gestion", existingEnseignant.getSpecialite());
        verify(enseignantRepository).findById(id);
        verify(enseignantRepository).save(existingEnseignant);
    }

    @Test
    void update_throwsExceptionWhenEnseignantNotExists() {
        Long id = 99L;
        Enseignant enseignant = newEnseignant(
                "Martin", "Hugo", "hugo.martin@example.com",
                "0698765432", "Gestion"
        );
        when(enseignantRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> enseignantService.update(id, enseignant)
        );

        verify(enseignantRepository).findById(id);
        verify(enseignantRepository, never()).save(any(Enseignant.class));
    }

    @Test
    void deleteById_deletesExistingEnseignant() {
        Long id = 1L;
        Enseignant enseignant = newEnseignant(
                "Dupont", "Alice", "alice.dupont@example.com",
                "0612345678", "Informatique"
        );
        when(enseignantRepository.findById(id)).thenReturn(Optional.of(enseignant));

        enseignantService.deleteById(id);

        verify(enseignantRepository).findById(id);
        verify(enseignantRepository).delete(enseignant);
    }

    @Test
    void deleteById_throwsExceptionWhenEnseignantNotExists() {
        Long id = 99L;
        when(enseignantRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> enseignantService.deleteById(id));

        verify(enseignantRepository).findById(id);
        verify(enseignantRepository, never()).delete(any(Enseignant.class));
    }

    private Enseignant newEnseignant(
            String nom,
            String prenom,
            String email,
            String telephone,
            String specialite
    ) {
        Enseignant enseignant = new Enseignant();
        enseignant.setNom(nom);
        enseignant.setPrenom(prenom);
        enseignant.setEmail(email);
        enseignant.setTelephone(telephone);
        enseignant.setSpecialite(specialite);
        return enseignant;
    }
}

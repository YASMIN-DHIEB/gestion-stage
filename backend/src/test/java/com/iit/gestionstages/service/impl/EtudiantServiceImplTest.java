package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Etudiant;
import com.iit.gestionstages.repository.EtudiantRepository;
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
class EtudiantServiceImplTest {

    @Mock
    private EtudiantRepository etudiantRepository;

    @InjectMocks
    private EtudiantServiceImpl etudiantService;

    @Test
    void findAll_returnsAllEtudiants() {
        Etudiant firstEtudiant = newEtudiant(
                "MAT-001", "Dupont", "Alice", "alice.dupont@example.com",
                "0612345678", "Informatique", "L3"
        );
        Etudiant secondEtudiant = newEtudiant(
                "MAT-002", "Martin", "Hugo", "hugo.martin@example.com",
                "0698765432", "Gestion", "M1"
        );
        List<Etudiant> expectedEtudiants = List.of(firstEtudiant, secondEtudiant);
        when(etudiantRepository.findAll()).thenReturn(expectedEtudiants);

        List<Etudiant> result = etudiantService.findAll();

        assertEquals(expectedEtudiants, result);
        verify(etudiantRepository).findAll();
    }

    @Test
    void findById_returnsEtudiantWhenExists() {
        Long id = 1L;
        Etudiant etudiant = newEtudiant(
                "MAT-001", "Dupont", "Alice", "alice.dupont@example.com",
                "0612345678", "Informatique", "L3"
        );
        when(etudiantRepository.findById(id)).thenReturn(Optional.of(etudiant));

        Optional<Etudiant> result = etudiantService.findById(id);

        assertTrue(result.isPresent());
        assertSame(etudiant, result.orElseThrow());
        verify(etudiantRepository).findById(id);
    }

    @Test
    void findById_returnsEmptyWhenNotExists() {
        Long id = 99L;
        when(etudiantRepository.findById(id)).thenReturn(Optional.empty());

        Optional<Etudiant> result = etudiantService.findById(id);

        assertTrue(result.isEmpty());
        verify(etudiantRepository).findById(id);
    }

    @Test
    void create_savesEtudiant() {
        Etudiant etudiant = newEtudiant(
                "MAT-001", "Dupont", "Alice", "alice.dupont@example.com",
                "0612345678", "Informatique", "L3"
        );
        when(etudiantRepository.save(etudiant)).thenReturn(etudiant);

        Etudiant result = etudiantService.create(etudiant);

        assertSame(etudiant, result);
        verify(etudiantRepository).save(etudiant);
    }

    @Test
    void update_updatesExistingEtudiant() {
        Long id = 1L;
        Etudiant existingEtudiant = newEtudiant(
                "MAT-001", "AncienNom", "AncienPrenom", "ancien@example.com",
                "0600000000", "AncienneFiliere", "L1"
        );
        Etudiant updatedEtudiant = newEtudiant(
                "MAT-002", "Martin", "Hugo", "hugo.martin@example.com",
                "0698765432", "Gestion", "M1"
        );
        when(etudiantRepository.findById(id)).thenReturn(Optional.of(existingEtudiant));
        when(etudiantRepository.save(existingEtudiant)).thenReturn(existingEtudiant);

        Etudiant result = etudiantService.update(id, updatedEtudiant);

        assertSame(existingEtudiant, result);
        assertEquals("MAT-002", existingEtudiant.getMatricule());
        assertEquals("Martin", existingEtudiant.getNom());
        assertEquals("Hugo", existingEtudiant.getPrenom());
        assertEquals("hugo.martin@example.com", existingEtudiant.getEmail());
        assertEquals("0698765432", existingEtudiant.getTelephone());
        assertEquals("Gestion", existingEtudiant.getFiliere());
        assertEquals("M1", existingEtudiant.getNiveau());
        verify(etudiantRepository).findById(id);
        verify(etudiantRepository).save(existingEtudiant);
    }

    @Test
    void update_throwsExceptionWhenEtudiantNotExists() {
        Long id = 99L;
        Etudiant etudiant = newEtudiant(
                "MAT-002", "Martin", "Hugo", "hugo.martin@example.com",
                "0698765432", "Gestion", "M1"
        );
        when(etudiantRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> etudiantService.update(id, etudiant));

        verify(etudiantRepository).findById(id);
        verify(etudiantRepository, never()).save(any(Etudiant.class));
    }

    @Test
    void deleteById_deletesExistingEtudiant() {
        Long id = 1L;
        Etudiant etudiant = newEtudiant(
                "MAT-001", "Dupont", "Alice", "alice.dupont@example.com",
                "0612345678", "Informatique", "L3"
        );
        when(etudiantRepository.findById(id)).thenReturn(Optional.of(etudiant));

        etudiantService.deleteById(id);

        verify(etudiantRepository).findById(id);
        verify(etudiantRepository).delete(etudiant);
    }

    @Test
    void deleteById_throwsExceptionWhenEtudiantNotExists() {
        Long id = 99L;
        when(etudiantRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> etudiantService.deleteById(id));

        verify(etudiantRepository).findById(id);
        verify(etudiantRepository, never()).delete(any(Etudiant.class));
    }

    private Etudiant newEtudiant(
            String matricule,
            String nom,
            String prenom,
            String email,
            String telephone,
            String filiere,
            String niveau
    ) {
        Etudiant etudiant = new Etudiant();
        etudiant.setMatricule(matricule);
        etudiant.setNom(nom);
        etudiant.setPrenom(prenom);
        etudiant.setEmail(email);
        etudiant.setTelephone(telephone);
        etudiant.setFiliere(filiere);
        etudiant.setNiveau(niveau);
        return etudiant;
    }
}

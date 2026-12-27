package com.iit.gestionstages.service.impl;

import com.iit.gestionstages.entity.Entreprise;
import com.iit.gestionstages.repository.EntrepriseRepository;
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
class EntrepriseServiceImplTest {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @InjectMocks
    private EntrepriseServiceImpl entrepriseService;

    @Test
    void findAll_returnsAllEntreprises() {
        Entreprise firstEntreprise = newEntreprise(
                "Tech Solutions", "12 rue des Lilas", "Informatique",
                "contact@tech-solutions.example.com", "0612345678",
                "https://tech-solutions.example.com"
        );
        Entreprise secondEntreprise = newEntreprise(
                "Conseil & Gestion", "8 avenue Victor Hugo", "Conseil",
                "contact@conseil-gestion.example.com", "0698765432",
                "https://conseil-gestion.example.com"
        );
        List<Entreprise> expectedEntreprises = List.of(firstEntreprise, secondEntreprise);
        when(entrepriseRepository.findAll()).thenReturn(expectedEntreprises);

        List<Entreprise> result = entrepriseService.findAll();

        assertEquals(expectedEntreprises, result);
        verify(entrepriseRepository).findAll();
    }

    @Test
    void findById_returnsEntrepriseWhenExists() {
        Long id = 1L;
        Entreprise entreprise = newEntreprise(
                "Tech Solutions", "12 rue des Lilas", "Informatique",
                "contact@tech-solutions.example.com", "0612345678",
                "https://tech-solutions.example.com"
        );
        when(entrepriseRepository.findById(id)).thenReturn(Optional.of(entreprise));

        Optional<Entreprise> result = entrepriseService.findById(id);

        assertTrue(result.isPresent());
        assertSame(entreprise, result.orElseThrow());
        verify(entrepriseRepository).findById(id);
    }

    @Test
    void findById_returnsEmptyWhenNotExists() {
        Long id = 99L;
        when(entrepriseRepository.findById(id)).thenReturn(Optional.empty());

        Optional<Entreprise> result = entrepriseService.findById(id);

        assertTrue(result.isEmpty());
        verify(entrepriseRepository).findById(id);
    }

    @Test
    void create_savesEntreprise() {
        Entreprise entreprise = newEntreprise(
                "Tech Solutions", "12 rue des Lilas", "Informatique",
                "contact@tech-solutions.example.com", "0612345678",
                "https://tech-solutions.example.com"
        );
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        Entreprise result = entrepriseService.create(entreprise);

        assertSame(entreprise, result);
        verify(entrepriseRepository).save(entreprise);
    }

    @Test
    void update_updatesExistingEntreprise() {
        Long id = 1L;
        Entreprise existingEntreprise = newEntreprise(
                "Ancienne Société", "1 rue Ancienne", "Ancien secteur",
                "ancien@example.com", "0600000000",
                "https://ancien.example.com"
        );
        Entreprise updatedEntreprise = newEntreprise(
                "Tech Solutions", "12 rue des Lilas", "Informatique",
                "contact@tech-solutions.example.com", "0612345678",
                "https://tech-solutions.example.com"
        );
        when(entrepriseRepository.findById(id)).thenReturn(Optional.of(existingEntreprise));
        when(entrepriseRepository.save(existingEntreprise)).thenReturn(existingEntreprise);

        Entreprise result = entrepriseService.update(id, updatedEntreprise);

        assertSame(existingEntreprise, result);
        assertEquals("Tech Solutions", existingEntreprise.getRaisonSociale());
        assertEquals("12 rue des Lilas", existingEntreprise.getAdresse());
        assertEquals("Informatique", existingEntreprise.getSecteurActivite());
        assertEquals("contact@tech-solutions.example.com", existingEntreprise.getEmail());
        assertEquals("0612345678", existingEntreprise.getTelephone());
        assertEquals("https://tech-solutions.example.com", existingEntreprise.getSiteWeb());
        verify(entrepriseRepository).findById(id);
        verify(entrepriseRepository).save(existingEntreprise);
    }

    @Test
    void update_throwsExceptionWhenEntrepriseNotExists() {
        Long id = 99L;
        Entreprise entreprise = newEntreprise(
                "Tech Solutions", "12 rue des Lilas", "Informatique",
                "contact@tech-solutions.example.com", "0612345678",
                "https://tech-solutions.example.com"
        );
        when(entrepriseRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> entrepriseService.update(id, entreprise)
        );

        verify(entrepriseRepository).findById(id);
        verify(entrepriseRepository, never()).save(any(Entreprise.class));
    }

    @Test
    void deleteById_deletesExistingEntreprise() {
        Long id = 1L;
        Entreprise entreprise = newEntreprise(
                "Tech Solutions", "12 rue des Lilas", "Informatique",
                "contact@tech-solutions.example.com", "0612345678",
                "https://tech-solutions.example.com"
        );
        when(entrepriseRepository.findById(id)).thenReturn(Optional.of(entreprise));

        entrepriseService.deleteById(id);

        verify(entrepriseRepository).findById(id);
        verify(entrepriseRepository).delete(entreprise);
    }

    @Test
    void deleteById_throwsExceptionWhenEntrepriseNotExists() {
        Long id = 99L;
        when(entrepriseRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> entrepriseService.deleteById(id));

        verify(entrepriseRepository).findById(id);
        verify(entrepriseRepository, never()).delete(any(Entreprise.class));
    }

    private Entreprise newEntreprise(
            String raisonSociale,
            String adresse,
            String secteurActivite,
            String email,
            String telephone,
            String siteWeb
    ) {
        Entreprise entreprise = new Entreprise();
        entreprise.setRaisonSociale(raisonSociale);
        entreprise.setAdresse(adresse);
        entreprise.setSecteurActivite(secteurActivite);
        entreprise.setEmail(email);
        entreprise.setTelephone(telephone);
        entreprise.setSiteWeb(siteWeb);
        return entreprise;
    }
}

package com.iit.gestionstages.controller.web;

import com.iit.gestionstages.entity.Enseignant;
import com.iit.gestionstages.entity.Entreprise;
import com.iit.gestionstages.entity.Etudiant;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutStage;
import com.iit.gestionstages.repository.StageRepository;
import com.iit.gestionstages.service.EnseignantService;
import com.iit.gestionstages.service.EntrepriseService;
import com.iit.gestionstages.service.EtudiantService;
import com.iit.gestionstages.service.StageService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:suivi-mvc-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.open-in-view=false"
})
@AutoConfigureMockMvc
class SuiviControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private EtudiantService etudiantService;
    @Autowired private EnseignantService enseignantService;
    @Autowired private EntrepriseService entrepriseService;
    @Autowired private StageRepository stageRepository;
    @MockitoSpyBean private StageService stageService;

    private Etudiant etudiant;
    private Enseignant enseignant;
    private Entreprise entreprise;
    private final List<Long> stageIds = new ArrayList<>();

    @BeforeEach
    void prepareData() {
        etudiant = new Etudiant();
        etudiant.setMatricule("MAT-01");
        etudiant.setNom("Dupont");
        etudiant.setPrenom("Alice");
        etudiant.setEmail("alice@example.com");
        etudiant = etudiantService.create(etudiant);
        enseignant = new Enseignant();
        enseignant.setNom("Martin");
        enseignant.setPrenom("Hugo");
        enseignant.setEmail("hugo@example.com");
        enseignant = enseignantService.create(enseignant);
        entreprise = new Entreprise();
        entreprise.setRaisonSociale("Élan Tech");
        entreprise.setSecteurActivite("Informatique");
        entreprise = entrepriseService.create(entreprise);
        createStage("Analyse des données", StatutStage.EN_COURS);
        createStage("Application mobile", StatutStage.EN_ATTENTE);
    }

    @AfterEach
    void removeData() {
        stageRepository.deleteAllById(stageIds);
        stageIds.clear();
        if (entreprise != null && entreprise.getId() != null) {
            entrepriseService.deleteById(entreprise.getId());
        }
        if (enseignant != null && enseignant.getId() != null) {
            enseignantService.deleteById(enseignant.getId());
        }
        if (etudiant != null && etudiant.getId() != null) {
            etudiantService.deleteById(etudiant.getId());
        }
    }

    @Test
    void pageDisplaysAllStagesAndRelationsOutsideTransaction() throws Exception {
        assertFalse(TransactionSynchronizationManager.isActualTransactionActive());
        mockMvc.perform(get("/suivi"))
                .andExpect(status().isOk()).andExpect(view().name("suivi/list"))
                .andExpect(content().string(containsString("Analyse des données")))
                .andExpect(content().string(containsString("Application mobile")))
                .andExpect(content().string(containsString("Alice Dupont")))
                .andExpect(content().string(containsString("Hugo Martin")))
                .andExpect(content().string(containsString("Élan Tech")))
                .andExpect(content().string(containsString("/stages/" + stageIds.getFirst())));
    }

    @Test
    void filtersByStatus() throws Exception {
        mockMvc.perform(get("/suivi").param("statut", "EN_COURS"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Analyse des données")))
                .andExpect(content().string(not(containsString("Application mobile"))));
    }

    @Test
    void searchesSubjectStudentAndCompany() throws Exception {
        mockMvc.perform(get("/suivi").param("recherche", "donnees"))
                .andExpect(content().string(containsString("Analyse des données")))
                .andExpect(content().string(not(containsString("Application mobile"))));
        mockMvc.perform(get("/suivi").param("recherche", "MAT-01"))
                .andExpect(content().string(containsString("Application mobile")));
        mockMvc.perform(get("/suivi").param("recherche", "elan tech"))
                .andExpect(content().string(containsString("Application mobile")));
    }

    @Test
    void combinesSearchAndStatus() throws Exception {
        mockMvc.perform(get("/suivi").param("recherche", "application").param("statut", "EN_COURS"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aucun stage ne correspond")))
                .andExpect(content().string(not(containsString("Application mobile"))));
        mockMvc.perform(get("/suivi").param("recherche", "application").param("statut", "EN_ATTENTE"))
                .andExpect(content().string(containsString("Application mobile")))
                .andExpect(content().string(not(containsString("Analyse des données"))));
    }

    @Test
    void emptyResultIsClear() throws Exception {
        mockMvc.perform(get("/suivi").param("recherche", "absent"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aucun stage ne correspond")));
    }

    @Test
    void serviceErrorIsDisplayed() throws Exception {
        doThrow(new DataAccessResourceFailureException("Unavailable")).when(stageService).findAll();
        mockMvc.perform(get("/suivi"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Impossible de charger les stages")));
    }

    @Test
    void unknownStatusIsReported() throws Exception {
        mockMvc.perform(get("/suivi").param("statut", "INCONNU"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Statut de stage inconnu")));
    }

    @Test
    void stylesheetIsAvailable() throws Exception {
        mockMvc.perform(get("/css/suivi.css")).andExpect(status().isOk());
    }

    private void createStage(String sujet, StatutStage statut) {
        Stage stage = new Stage();
        stage.setSujet(sujet);
        stage.setDateDebut(LocalDate.of(2026, 1, 1));
        stage.setDateFin(LocalDate.of(2026, 3, 1));
        stage.setStatut(statut);
        stage.setEtudiant(etudiant);
        stage.setEnseignant(enseignant);
        stage.setEntreprise(entreprise);
        stageIds.add(stageService.create(stage).getId());
    }
}

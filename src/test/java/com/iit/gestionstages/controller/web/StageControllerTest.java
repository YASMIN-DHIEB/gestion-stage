package com.iit.gestionstages.controller.web;

import com.iit.gestionstages.entity.Enseignant;
import com.iit.gestionstages.entity.Entreprise;
import com.iit.gestionstages.entity.Etudiant;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutStage;
import com.iit.gestionstages.service.EnseignantService;
import com.iit.gestionstages.service.EntrepriseService;
import com.iit.gestionstages.service.EtudiantService;
import com.iit.gestionstages.service.StageService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:stage-mvc-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Transactional
class StageControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private EtudiantService etudiantService;
    @Autowired private EnseignantService enseignantService;
    @Autowired private EntrepriseService entrepriseService;
    @MockitoSpyBean private StageService stageService;
    @Autowired private EntityManager entityManager;

    private Etudiant etudiant;
    private Enseignant enseignant;
    private Entreprise entreprise;

    @BeforeEach
    void prepareRelations() {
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
        entreprise.setRaisonSociale("Tech");
        entreprise = entrepriseService.create(entreprise);
    }

    @Test
    void listRendersStage() throws Exception {
        createStage();
        mockMvc.perform(get("/stages"))
                .andExpect(status().isOk()).andExpect(view().name("stages/list"))
                .andExpect(content().string(containsString("Application")))
                .andExpect(content().string(containsString("Alice Dupont")));
    }

    @Test
    void newFormShowsChoices() throws Exception {
        mockMvc.perform(get("/stages/nouveau"))
                .andExpect(status().isOk()).andExpect(view().name("stages/form"))
                .andExpect(content().string(containsString("MAT-01")))
                .andExpect(content().string(containsString("Hugo Martin")))
                .andExpect(content().string(containsString("Tech")))
                .andExpect(content().string(containsString("EN_COURS")));
    }

    @Test
    void validCreationResolvesRelations() throws Exception {
        mockMvc.perform(form(post("/stages")).param("id", "999999")
                        .param("etudiant.id", "999999"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/stages"))
                .andExpect(flash().attributeExists("success"));
        entityManager.flush();
        entityManager.clear();
        Stage saved = stageService.findAll().getFirst();
        assertEquals("Application", saved.getSujet());
        assertEquals(etudiant.getId(), saved.getEtudiant().getId());
        assertEquals(enseignant.getId(), saved.getEnseignant().getId());
        assertEquals(entreprise.getId(), saved.getEntreprise().getId());
        assertNotEquals(999999L, saved.getId());
    }

    @Test
    void invalidDatesAndFieldsAreRejected() throws Exception {
        mockMvc.perform(post("/stages").param("sujet", "")
                        .param("dateDebut", "2026-05-01").param("dateFin", "2026-04-01")
                        .param("statut", "EN_COURS")
                        .param("etudiantId", etudiant.getId().toString())
                        .param("enseignantId", enseignant.getId().toString())
                        .param("entrepriseId", entreprise.getId().toString()))
                .andExpect(status().isOk()).andExpect(view().name("stages/form"))
                .andExpect(model().attributeHasFieldErrors("stageForm", "sujet"));
        mockMvc.perform(post("/stages").param("sujet", "Application")
                        .param("dateDebut", "2026-05-01").param("dateFin", "2026-05-01")
                        .param("statut", "EN_COURS")
                        .param("etudiantId", etudiant.getId().toString())
                        .param("enseignantId", enseignant.getId().toString())
                        .param("entrepriseId", entreprise.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("stageForm", "dateFin"))
                .andExpect(content().string(containsString("La date de fin doit être postérieure")));
        assertTrue(stageService.findAll().isEmpty());
    }

    @Test
    void missingAndInvalidSelectionsAreRejected() throws Exception {
        mockMvc.perform(post("/stages").param("statut", "INCONNU"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("stageForm", "sujet", "dateDebut",
                        "dateFin", "statut", "etudiantId", "enseignantId", "entrepriseId"));
        mockMvc.perform(post("/stages").param("sujet", "Application")
                        .param("dateDebut", "2026-01-01").param("dateFin", "2026-02-01")
                        .param("statut", "EN_COURS").param("etudiantId", "999999")
                        .param("enseignantId", "999999").param("entrepriseId", "999999"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("stageForm",
                        "etudiantId", "enseignantId", "entrepriseId"));
        assertTrue(stageService.findAll().isEmpty());
    }

    @Test
    void detailsAndEditDisplayExistingStage() throws Exception {
        Stage stage = createStage();
        mockMvc.perform(get("/stages/{id}", stage.getId()))
                .andExpect(status().isOk()).andExpect(view().name("stages/details"))
                .andExpect(content().string(containsString("Description du stage")));
        mockMvc.perform(get("/stages/{id}/modifier", stage.getId()))
                .andExpect(status().isOk()).andExpect(view().name("stages/form"))
                .andExpect(model().attribute("stageId", stage.getId()))
                .andExpect(content().string(containsString("Application")));
    }

    @Test
    void updatePersistsChanges() throws Exception {
        Stage stage = createStage();
        mockMvc.perform(post("/stages/{id}", stage.getId())
                        .param("sujet", "Nouveau sujet").param("description", "Mise à jour")
                        .param("dateDebut", "2026-02-01").param("dateFin", "2026-06-01")
                        .param("statut", "TERMINE")
                        .param("etudiantId", etudiant.getId().toString())
                        .param("enseignantId", enseignant.getId().toString())
                        .param("entrepriseId", entreprise.getId().toString()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/stages"));
        entityManager.flush();
        entityManager.clear();
        Stage updated = stageService.findById(stage.getId()).orElseThrow();
        assertEquals("Nouveau sujet", updated.getSujet());
        assertEquals(StatutStage.TERMINE, updated.getStatut());
    }

    @Test
    void missingStageIsHandled() throws Exception {
        mockMvc.perform(get("/stages/999999")).andExpect(redirectedUrl("/stages"))
                .andExpect(flash().attributeExists("error"));
        mockMvc.perform(get("/stages/999999/modifier")).andExpect(redirectedUrl("/stages"))
                .andExpect(flash().attributeExists("error"));
        mockMvc.perform(form(post("/stages/999999"))).andExpect(redirectedUrl("/stages"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void serviceFailureReturnsFormError() throws Exception {
        doThrow(new DataAccessResourceFailureException("Unavailable")).when(stageService).create(any(Stage.class));
        mockMvc.perform(form(post("/stages")))
                .andExpect(status().isOk()).andExpect(view().name("stages/form"))
                .andExpect(model().hasErrors())
                .andExpect(content().string(containsString("Enregistrement impossible")));
    }

    @Test
    void stylesheetIsAvailable() throws Exception {
        mockMvc.perform(get("/css/stages.css")).andExpect(status().isOk());
    }

    @Test
    void deleteStageRedirectsWithSuccess() throws Exception {
        Stage stage = createStage();
        mockMvc.perform(post("/stages/{id}/supprimer", stage.getId()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/stages"))
                .andExpect(flash().attribute("success", "Stage supprimé avec succès."));
        verify(stageService).deleteById(stage.getId());
        assertTrue(stageService.findById(stage.getId()).isEmpty());
    }

    @Test
    void deleteMissingStageRedirectsWithError() throws Exception {
        mockMvc.perform(post("/stages/999999/supprimer"))
                .andExpect(redirectedUrl("/stages"))
                .andExpect(flash().attribute("error", "Stage introuvable."));
        verify(stageService).deleteById(999999L);
    }

    @Test
    void deleteIntegrityErrorRedirectsWithMessage() throws Exception {
        Stage stage = createStage();
        doThrow(new DataIntegrityViolationException("Referenced"))
                .when(stageService).deleteById(stage.getId());
        mockMvc.perform(post("/stages/{id}/supprimer", stage.getId()))
                .andExpect(redirectedUrl("/stages")).andExpect(flash().attributeExists("error"));
        assertTrue(stageService.findById(stage.getId()).isPresent());
    }

    @Test
    void deleteFormsAreAvailableOnListAndDetails() throws Exception {
        Stage stage = createStage();
        String action = "action=\"/stages/" + stage.getId() + "/supprimer\"";
        mockMvc.perform(get("/stages")).andExpect(content().string(containsString(action)))
                .andExpect(content().string(containsString("confirm(")));
        mockMvc.perform(get("/stages/{id}", stage.getId()))
                .andExpect(content().string(containsString(action)))
                .andExpect(content().string(containsString("confirm(")));
    }

    private MockHttpServletRequestBuilder form(MockHttpServletRequestBuilder request) {
        return request.param("sujet", "Application").param("description", "Description du stage")
                .param("dateDebut", "2026-01-01").param("dateFin", "2026-05-01")
                .param("statut", "EN_COURS")
                .param("etudiantId", etudiant.getId().toString())
                .param("enseignantId", enseignant.getId().toString())
                .param("entrepriseId", entreprise.getId().toString());
    }

    private Stage createStage() {
        Stage stage = new Stage();
        stage.setSujet("Application");
        stage.setDescription("Description du stage");
        stage.setDateDebut(LocalDate.of(2026, 1, 1));
        stage.setDateFin(LocalDate.of(2026, 5, 1));
        stage.setStatut(StatutStage.EN_COURS);
        stage.setEtudiant(etudiant);
        stage.setEnseignant(enseignant);
        stage.setEntreprise(entreprise);
        return stageService.create(stage);
    }
}

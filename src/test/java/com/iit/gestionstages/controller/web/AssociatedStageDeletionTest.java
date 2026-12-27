package com.iit.gestionstages.controller.web;

import com.iit.gestionstages.entity.*;
import com.iit.gestionstages.repository.StageRepository;
import com.iit.gestionstages.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:associated-delete-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class AssociatedStageDeletionTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private EtudiantService etudiantService;
    @Autowired private EnseignantService enseignantService;
    @Autowired private EntrepriseService entrepriseService;
    @Autowired private StageService stageService;
    @Autowired private StageRepository stageRepository;

    @Test
    void deletingStageKeepsAssociatedEntitiesAndOtherStages() {
        Etudiant student = new Etudiant();
        student.setMatricule("STAGE-DELETE");
        student.setNom("Dupont");
        student.setPrenom("Alice");
        student.setEmail("stage-delete@example.com");
        student = etudiantService.create(student);
        Enseignant teacher = new Enseignant();
        teacher.setNom("Martin");
        teacher.setPrenom("Hugo");
        teacher.setEmail("stage-delete-teacher@example.com");
        teacher = enseignantService.create(teacher);
        Entreprise company = new Entreprise();
        company.setRaisonSociale("Stage Delete Tech");
        company = entrepriseService.create(company);
        Stage first = new Stage();
        first.setSujet("Premier stage");
        first.setDateDebut(LocalDate.of(2026, 1, 1));
        first.setDateFin(LocalDate.of(2026, 2, 1));
        first.setStatut(StatutStage.EN_COURS);
        first.setEtudiant(student);
        first.setEnseignant(teacher);
        first.setEntreprise(company);
        first = stageService.create(first);
        Stage second = new Stage();
        second.setSujet("Second stage");
        second.setDateDebut(LocalDate.of(2026, 3, 1));
        second.setDateFin(LocalDate.of(2026, 4, 1));
        second.setStatut(StatutStage.EN_ATTENTE);
        second.setEtudiant(student);
        second.setEnseignant(teacher);
        second.setEntreprise(company);
        second = stageService.create(second);
        try {
            stageService.deleteById(first.getId());
            org.junit.jupiter.api.Assertions.assertTrue(stageService.findById(first.getId()).isEmpty());
            assertTrue(stageService.findById(second.getId()).isPresent());
            assertTrue(etudiantService.findById(student.getId()).isPresent());
            assertTrue(enseignantService.findById(teacher.getId()).isPresent());
            assertTrue(entrepriseService.findById(company.getId()).isPresent());
        } finally {
            if (stageService.findById(first.getId()).isPresent()) {
                stageService.deleteById(first.getId());
            }
            stageService.deleteById(second.getId());
            enseignantService.deleteById(teacher.getId());
            entrepriseService.deleteById(company.getId());
            etudiantService.deleteById(student.getId());
        }
    }

    @Test
    void associatedTeacherAndCompanyCannotBeDeleted() throws Exception {
        Etudiant student = new Etudiant();
        student.setMatricule("DELETE-TEST");
        student.setNom("Dupont");
        student.setPrenom("Alice");
        student.setEmail("alice@example.com");
        student = etudiantService.create(student);
        Enseignant teacher = new Enseignant();
        teacher.setNom("Martin");
        teacher.setPrenom("Hugo");
        teacher.setEmail("hugo@example.com");
        teacher = enseignantService.create(teacher);
        Entreprise company = new Entreprise();
        company.setRaisonSociale("Tech");
        company = entrepriseService.create(company);
        Stage stage = new Stage();
        stage.setSujet("Application");
        stage.setDateDebut(LocalDate.of(2026, 1, 1));
        stage.setDateFin(LocalDate.of(2026, 2, 1));
        stage.setStatut(StatutStage.EN_COURS);
        stage.setEtudiant(student);
        stage.setEnseignant(teacher);
        stage.setEntreprise(company);
        stage = stageService.create(stage);
        try {
            mockMvc.perform(post("/enseignants/{id}/supprimer", teacher.getId()))
                    .andExpect(redirectedUrl("/enseignants")).andExpect(flash().attributeExists("error"));
            mockMvc.perform(post("/entreprises/{id}/supprimer", company.getId()))
                    .andExpect(redirectedUrl("/entreprises")).andExpect(flash().attributeExists("error"));
            assertTrue(enseignantService.findById(teacher.getId()).isPresent());
            assertTrue(entrepriseService.findById(company.getId()).isPresent());
        } finally {
            stageRepository.deleteById(stage.getId());
            enseignantService.deleteById(teacher.getId());
            entrepriseService.deleteById(company.getId());
            etudiantService.deleteById(student.getId());
        }
    }
}

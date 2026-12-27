package com.iit.gestionstages.controller.web;

import com.iit.gestionstages.entity.Etudiant;
import com.iit.gestionstages.service.EtudiantService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:etudiant-mvc-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Transactional
class EtudiantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void listDisplaysStudents() throws Exception {
        createStudent();

        mockMvc.perform(get("/etudiants"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiants/list"))
                .andExpect(content().string(containsString("MAT-001")))
                .andExpect(content().string(containsString("alice@example.com")));
    }

    @Test
    void newFormIsAvailable() throws Exception {
        mockMvc.perform(get("/etudiants/nouveau"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiants/form"))
                .andExpect(content().string(containsString("Ajouter un étudiant")));
    }

    @Test
    void validCreationPersistsOnlyEditableFields() throws Exception {
        mockMvc.perform(studentForm(post("/etudiants"))
                        .param("id", "999999")
                        .param("stages[0].id", "123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiants"))
                .andExpect(flash().attributeExists("success"));

        entityManager.flush();
        entityManager.clear();
        Etudiant saved = etudiantService.findAll().getFirst();
        assertNotEquals(999999L, saved.getId());
        assertEquals("MAT-001", saved.getMatricule());
        assertEquals("alice@example.com", saved.getEmail());
        assertEquals("Informatique", saved.getFiliere());
    }

    @Test
    void invalidCreationReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/etudiants")
                        .param("matricule", "")
                        .param("nom", " ")
                        .param("prenom", "")
                        .param("email", "invalid"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiants/form"))
                .andExpect(model().attributeHasFieldErrors(
                        "etudiant", "matricule", "nom", "prenom", "email"));

        assertFalse(etudiantService.findAll().iterator().hasNext());
    }

    @Test
    void editFormDisplaysExistingStudent() throws Exception {
        Etudiant etudiant = createStudent();

        mockMvc.perform(get("/etudiants/{id}/modifier", etudiant.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiants/form"))
                .andExpect(model().attribute("etudiantId", etudiant.getId()))
                .andExpect(content().string(containsString("MAT-001")));
    }

    @Test
    void updatePersistsChanges() throws Exception {
        Etudiant etudiant = createStudent();

        mockMvc.perform(studentForm(post("/etudiants/{id}", etudiant.getId()), "Martin")
                        .param("id", "999999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiants"))
                .andExpect(flash().attributeExists("success"));

        entityManager.flush();
        entityManager.clear();
        assertEquals("Martin", etudiantService.findById(etudiant.getId()).orElseThrow().getNom());
    }

    @Test
    void invalidUpdateKeepsEditMode() throws Exception {
        Etudiant etudiant = createStudent();

        mockMvc.perform(post("/etudiants/{id}", etudiant.getId())
                        .param("matricule", "MAT-001")
                        .param("nom", "")
                        .param("prenom", "Alice")
                        .param("email", "alice@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiants/form"))
                .andExpect(model().attribute("etudiantId", etudiant.getId()))
                .andExpect(model().attributeHasFieldErrors("etudiant", "nom"));

        assertEquals("Dupont", etudiantService.findById(etudiant.getId()).orElseThrow().getNom());
    }

    @Test
    void deleteRemovesStudent() throws Exception {
        Etudiant etudiant = createStudent();

        mockMvc.perform(post("/etudiants/{id}/supprimer", etudiant.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiants"))
                .andExpect(flash().attributeExists("success"));

        entityManager.flush();
        entityManager.clear();
        assertFalse(etudiantService.findById(etudiant.getId()).isPresent());
    }

    @Test
    void missingStudentRedirectsWithError() throws Exception {
        mockMvc.perform(get("/etudiants/{id}/modifier", 999999L))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiants"))
                .andExpect(flash().attributeExists("error"));
        mockMvc.perform(studentForm(post("/etudiants/{id}", 999999L)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiants"))
                .andExpect(flash().attributeExists("error"));
        mockMvc.perform(post("/etudiants/{id}/supprimer", 999999L))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/etudiants"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void duplicateStudentShowsAnError() throws Exception {
        createStudent();

        mockMvc.perform(studentForm(post("/etudiants")))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiants/form"))
                .andExpect(model().hasErrors());
    }

    @Test
    void studentStylesheetIsAvailable() throws Exception {
        mockMvc.perform(get("/css/etudiants.css"))
                .andExpect(status().isOk());
    }

    private MockHttpServletRequestBuilder studentForm(MockHttpServletRequestBuilder request) {
        return studentForm(request, "Dupont");
    }

    private MockHttpServletRequestBuilder studentForm(MockHttpServletRequestBuilder request, String nom) {
        return request.param("matricule", "MAT-001")
                .param("nom", nom)
                .param("prenom", "Alice")
                .param("email", "alice@example.com")
                .param("telephone", "0600000000")
                .param("filiere", "Informatique")
                .param("niveau", "L3");
    }

    private Etudiant createStudent() {
        Etudiant etudiant = new Etudiant();
        etudiant.setMatricule("MAT-001");
        etudiant.setNom("Dupont");
        etudiant.setPrenom("Alice");
        etudiant.setEmail("alice@example.com");
        etudiant.setTelephone("0600000000");
        etudiant.setFiliere("Informatique");
        etudiant.setNiveau("L3");
        return etudiantService.create(etudiant);
    }
}

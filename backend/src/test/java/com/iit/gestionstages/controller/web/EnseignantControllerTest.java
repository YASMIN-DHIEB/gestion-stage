package com.iit.gestionstages.controller.web;

import com.iit.gestionstages.entity.Enseignant;
import com.iit.gestionstages.service.EnseignantService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:enseignant-mvc-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Transactional
class EnseignantControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockitoSpyBean private EnseignantService service;
    @Autowired private EntityManager entityManager;

    @Test
    void listAndNewFormRender() throws Exception {
        createItem();
        mockMvc.perform(get("/enseignants"))
                .andExpect(status().isOk()).andExpect(view().name("enseignants/list"))
                .andExpect(content().string(containsString("Dupont")));
        mockMvc.perform(get("/enseignants/nouveau"))
                .andExpect(status().isOk()).andExpect(view().name("enseignants/form"));
    }

    @Test
    void validCreationIgnoresNonEditableFields() throws Exception {
        mockMvc.perform(form(post("/enseignants")).param("id", "999999").param("stages[0].id", "123"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/enseignants"))
                .andExpect(flash().attributeExists("success"));
        entityManager.flush();
        entityManager.clear();
        Enseignant saved = service.findAll().getFirst();
        assertNotEquals(999999L, saved.getId());
        assertEquals("Dupont", saved.getNom());
    }

    @Test
    void invalidFormShowsErrors() throws Exception {
        mockMvc.perform(post("/enseignants").param("nom", "").param("prenom", "").param("email", "invalid"))
                .andExpect(status().isOk()).andExpect(view().name("enseignants/form"))
                .andExpect(model().attributeHasFieldErrors("enseignant", "nom", "email", "prenom"));
        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void editAndUpdate() throws Exception {
        Enseignant item = createItem();
        mockMvc.perform(get("/enseignants/{id}/modifier", item.getId()))
                .andExpect(status().isOk()).andExpect(view().name("enseignants/form"))
                .andExpect(model().attribute("itemId", item.getId()));
        mockMvc.perform(form(post("/enseignants/{id}", item.getId()), "Modifié").param("id", "999999"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/enseignants"));
        entityManager.flush();
        entityManager.clear();
        assertEquals("Modifié", service.findById(item.getId()).orElseThrow().getNom());
    }

    @Test
    void deleteRemovesItem() throws Exception {
        Enseignant item = createItem();
        mockMvc.perform(post("/enseignants/{id}/supprimer", item.getId()))
                .andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("success"));
        entityManager.flush();
        entityManager.clear();
        assertTrue(service.findById(item.getId()).isEmpty());
    }

    @Test
    void missingItemIsHandled() throws Exception {
        mockMvc.perform(get("/enseignants/999999/modifier"))
                .andExpect(redirectedUrl("/enseignants")).andExpect(flash().attributeExists("error"));
        mockMvc.perform(form(post("/enseignants/999999")))
                .andExpect(redirectedUrl("/enseignants")).andExpect(flash().attributeExists("error"));
        mockMvc.perform(post("/enseignants/999999/supprimer"))
                .andExpect(redirectedUrl("/enseignants")).andExpect(flash().attributeExists("error"));
    }

    @Test
    void integrityFailureOnDeleteShowsError() throws Exception {
        Enseignant item = createItem();
        doThrow(new DataIntegrityViolationException("Associated stage")).when(service).deleteById(item.getId());
        mockMvc.perform(post("/enseignants/{id}/supprimer", item.getId()))
                .andExpect(redirectedUrl("/enseignants")).andExpect(flash().attributeExists("error"));
        assertTrue(service.findById(item.getId()).isPresent());
    }

    private MockHttpServletRequestBuilder form(MockHttpServletRequestBuilder request) {
        return form(request, "Dupont");
    }

    private MockHttpServletRequestBuilder form(MockHttpServletRequestBuilder request, String firstValue) {
        return request.param("nom", firstValue)
                .param("prenom", "Alice")
                .param("email", "alice@example.com")
                .param("telephone", "0600000000")
                .param("specialite", "Informatique");
    }

    private Enseignant createItem() {
        Enseignant item = new Enseignant();
        item.setNom("Dupont");
        item.setPrenom("Alice");
        item.setEmail("alice@example.com");
        item.setTelephone("0600000000");
        item.setSpecialite("Informatique");
        return service.create(item);
    }
}

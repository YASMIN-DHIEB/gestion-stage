package com.iit.gestionstages.controller.web;

import com.iit.gestionstages.entity.Entreprise;
import com.iit.gestionstages.service.EntrepriseService;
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
        "spring.datasource.url=jdbc:h2:mem:entreprise-mvc-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@Transactional
class EntrepriseControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockitoSpyBean private EntrepriseService service;
    @Autowired private EntityManager entityManager;

    @Test
    void listAndNewFormRender() throws Exception {
        createItem();
        mockMvc.perform(get("/entreprises"))
                .andExpect(status().isOk()).andExpect(view().name("entreprises/list"))
                .andExpect(content().string(containsString("Tech")));
        mockMvc.perform(get("/entreprises/nouveau"))
                .andExpect(status().isOk()).andExpect(view().name("entreprises/form"));
    }

    @Test
    void validCreationIgnoresNonEditableFields() throws Exception {
        mockMvc.perform(form(post("/entreprises")).param("id", "999999").param("stages[0].id", "123"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/entreprises"))
                .andExpect(flash().attributeExists("success"));
        entityManager.flush();
        entityManager.clear();
        Entreprise saved = service.findAll().getFirst();
        assertNotEquals(999999L, saved.getId());
        assertEquals("Tech", saved.getRaisonSociale());
    }

    @Test
    void invalidFormShowsErrors() throws Exception {
        mockMvc.perform(post("/entreprises").param("raisonSociale", "").param("email", "invalid"))
                .andExpect(status().isOk()).andExpect(view().name("entreprises/form"))
                .andExpect(model().attributeHasFieldErrors("entreprise", "raisonSociale", "email"));
        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void editAndUpdate() throws Exception {
        Entreprise item = createItem();
        mockMvc.perform(get("/entreprises/{id}/modifier", item.getId()))
                .andExpect(status().isOk()).andExpect(view().name("entreprises/form"))
                .andExpect(model().attribute("itemId", item.getId()));
        mockMvc.perform(form(post("/entreprises/{id}", item.getId()), "Modifié").param("id", "999999"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/entreprises"));
        entityManager.flush();
        entityManager.clear();
        assertEquals("Modifié", service.findById(item.getId()).orElseThrow().getRaisonSociale());
    }

    @Test
    void deleteRemovesItem() throws Exception {
        Entreprise item = createItem();
        mockMvc.perform(post("/entreprises/{id}/supprimer", item.getId()))
                .andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("success"));
        entityManager.flush();
        entityManager.clear();
        assertTrue(service.findById(item.getId()).isEmpty());
    }

    @Test
    void missingItemIsHandled() throws Exception {
        mockMvc.perform(get("/entreprises/999999/modifier"))
                .andExpect(redirectedUrl("/entreprises")).andExpect(flash().attributeExists("error"));
        mockMvc.perform(form(post("/entreprises/999999")))
                .andExpect(redirectedUrl("/entreprises")).andExpect(flash().attributeExists("error"));
        mockMvc.perform(post("/entreprises/999999/supprimer"))
                .andExpect(redirectedUrl("/entreprises")).andExpect(flash().attributeExists("error"));
    }

    @Test
    void integrityFailureOnDeleteShowsError() throws Exception {
        Entreprise item = createItem();
        doThrow(new DataIntegrityViolationException("Associated stage")).when(service).deleteById(item.getId());
        mockMvc.perform(post("/entreprises/{id}/supprimer", item.getId()))
                .andExpect(redirectedUrl("/entreprises")).andExpect(flash().attributeExists("error"));
        assertTrue(service.findById(item.getId()).isPresent());
    }

    @Test
    void optionalEmailCanBeEmptyForMultipleCompanies() throws Exception {
        mockMvc.perform(post("/entreprises").param("raisonSociale", "Premier").param("email", ""))
                .andExpect(redirectedUrl("/entreprises"));
        mockMvc.perform(post("/entreprises").param("raisonSociale", "Deuxième").param("email", ""))
                .andExpect(redirectedUrl("/entreprises"));
        entityManager.flush();
        assertEquals(2, service.findAll().size());
        assertTrue(service.findAll().stream().allMatch(item -> item.getEmail() == null));
    }

    private MockHttpServletRequestBuilder form(MockHttpServletRequestBuilder request) {
        return form(request, "Tech");
    }

    private MockHttpServletRequestBuilder form(MockHttpServletRequestBuilder request, String firstValue) {
        return request.param("raisonSociale", firstValue)
                .param("adresse", "Tunis")
                .param("secteurActivite", "Informatique")
                .param("email", "alice@example.com")
                .param("telephone", "0600000000")
                .param("siteWeb", "https://example.com");
    }

    private Entreprise createItem() {
        Entreprise item = new Entreprise();
        item.setRaisonSociale("Tech");
        item.setAdresse("Tunis");
        item.setSecteurActivite("Informatique");
        item.setEmail("alice@example.com");
        item.setTelephone("0600000000");
        item.setSiteWeb("https://example.com");
        return service.create(item);
    }
}

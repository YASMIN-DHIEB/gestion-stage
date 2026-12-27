package com.iit.gestionstages.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:api-test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private long createAndGetId(String url, String body) throws Exception {
        String response = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }

    @Test
    void createsAStage() throws Exception {
        String key = UUID.randomUUID().toString().substring(0, 8);
        long etudiant = createAndGetId("/api/etudiants", """
                {"matricule":"%s","nom":"Test","prenom":"Api","email":"%s@test.tn"}
                """.formatted(key, key));
        long entreprise = createAndGetId("/api/entreprises", """
                {"raisonSociale":"Societe Test"}
                """);
        long enseignant = createAndGetId("/api/enseignants", """
                {"nom":"Prof","prenom":"Test","email":"prof-%s@test.tn"}
                """.formatted(key));
        long stage = createAndGetId("/api/stages", """
                {"sujet":"API","dateDebut":"2027-02-01","dateFin":"2027-03-01",
                 "etudiantId":%d,"enseignantId":%d,"entrepriseId":%d}
                """.formatted(etudiant, enseignant, entreprise));

        mvc.perform(get("/api/stages/{id}", stage))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.entrepriseNom").value("Societe Test"));
    }

    @Test
    void rejectsInvalidStudent() throws Exception {
        mvc.perform(post("/api/etudiants").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.matricule").exists());
    }

    @Test
    void unknownStudentGives404() throws Exception {
        mvc.perform(get("/api/etudiants/999999")).andExpect(status().isNotFound());
    }
}
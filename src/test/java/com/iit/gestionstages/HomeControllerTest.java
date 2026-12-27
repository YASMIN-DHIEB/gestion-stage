package com.iit.gestionstages;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:home-test",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@AutoConfigureMockMvc
class HomeControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void homePageIsAvailable() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(content().string(containsString("Gestion des stages")))
                .andExpect(content().string(containsString("class=\"site-header\"")))
                .andExpect(content().string(containsString("class=\"site-footer\"")))
                .andExpect(content().string(containsString("href=\"/stages\"")))
                .andExpect(content().string(containsString("href=\"/etudiants\"")))
                .andExpect(content().string(containsString("href=\"/enseignants\"")))
                .andExpect(content().string(containsString("href=\"/entreprises\"")))
                .andExpect(content().string(containsString("href=\"/suivi\"")));
    }

    @Test
    void stylesheetsAreAvailable() throws Exception {
        mockMvc.perform(get("/css/style.css"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/css/home.css"))
                .andExpect(status().isOk());
    }
}

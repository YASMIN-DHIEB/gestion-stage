package com.iit.gestionstages.controller.web;

import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutStage;
import com.iit.gestionstages.service.StageService;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

@Controller
public class SuiviController {
    private final StageService stageService;

    public SuiviController(StageService stageService) {
        this.stageService = stageService;
    }

    @GetMapping("/suivi")
    public String list(@RequestParam(defaultValue = "") String recherche,
                       @RequestParam(defaultValue = "") String statut, Model model) {
        model.addAttribute("recherche", recherche);
        model.addAttribute("statut", statut);
        model.addAttribute("statuts", StatutStage.values());
        StatutStage selected = null;
        if (!statut.isBlank()) {
            try {
                selected = StatutStage.valueOf(statut);
            } catch (IllegalArgumentException ex) {
                model.addAttribute("error", "Statut de stage inconnu.");
                model.addAttribute("stages", List.of());
                return "suivi/list";
            }
        }
        StatutStage filter = selected;
        String query = normalize(recherche);
        try {
            List<Stage> stages = stageService.findAll().stream()
                    .filter(stage -> filter == null || stage.getStatut() == filter)
                    .filter(stage -> matches(stage, query))
                    .toList();
            model.addAttribute("stages", stages);
        } catch (DataAccessException ex) {
            model.addAttribute("error", "Impossible de charger les stages. Réessayez plus tard.");
            model.addAttribute("stages", List.of());
        }
        return "suivi/list";
    }

    private boolean matches(Stage stage, String query) {
        if (query.isEmpty()) {
            return true;
        }
        // Stage's three ManyToOne associations use the default EAGER fetch.
        var student = stage.getEtudiant();
        var company = stage.getEntreprise();
        return Stream.of(stage.getSujet(),
                        student == null ? null : student.getMatricule(),
                        student == null ? null : student.getNom(),
                        student == null ? null : student.getPrenom(),
                        student == null ? null : student.getPrenom() + " " + student.getNom(),
                        company == null ? null : company.getRaisonSociale(),
                        company == null ? null : company.getSecteurActivite())
                .anyMatch(value -> normalize(value).contains(query));
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return Normalizer.normalize(value.strip(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }
}

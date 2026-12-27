package com.iit.gestionstages.controller.web;

import com.iit.gestionstages.controller.web.form.StageForm;
import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutStage;
import com.iit.gestionstages.service.EnseignantService;
import com.iit.gestionstages.service.EntrepriseService;
import com.iit.gestionstages.service.EtudiantService;
import com.iit.gestionstages.service.StageService;
import com.iit.gestionstages.service.SuiviService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/stages")
public class StageController {
    private static final String FORM = "stages/form";
    private static final String LIST = "redirect:/stages";
    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final Validator validator;
    private final SuiviService suiviService;

    public StageController(StageService stageService, EtudiantService etudiantService,
                           EnseignantService enseignantService, EntrepriseService entrepriseService,
                           Validator validator, SuiviService suiviService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        this.validator = validator;
        this.suiviService = suiviService;
    }

    @InitBinder("stageForm")
    void bindForm(WebDataBinder binder) {
        binder.setAllowedFields("sujet", "description", "dateDebut", "dateFin", "statut",
                "etudiantId", "enseignantId", "entrepriseId");
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("stages", stageService.findAll());
        return "stages/list";
    }

    @GetMapping("/nouveau")
    public String newForm(Model model) {
        model.addAttribute("stageForm", new StageForm());
        addChoices(model);
        return FORM;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("stageForm") StageForm form, BindingResult errors,
                         Model model, RedirectAttributes redirect) {
        return save(null, form, errors, model, redirect);
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        var stage = stageService.findById(id);
        if (stage.isEmpty()) {
            return notFound(redirect);
        }
        model.addAttribute("stage", stage.get());
        model.addAttribute("suivis", suiviService.findByStage(id));
        return "stages/details";
    }

    @GetMapping("/{id}/modifier")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        var stage = stageService.findById(id);
        if (stage.isEmpty()) {
            return notFound(redirect);
        }
        Stage existing = stage.get();
        StageForm form = new StageForm();
        form.setSujet(existing.getSujet());
        form.setDescription(existing.getDescription());
        form.setDateDebut(existing.getDateDebut());
        form.setDateFin(existing.getDateFin());
        form.setStatut(existing.getStatut());
        form.setEtudiantId(existing.getEtudiant().getId());
        form.setEnseignantId(existing.getEnseignant().getId());
        form.setEntrepriseId(existing.getEntreprise().getId());
        model.addAttribute("stageForm", form);
        model.addAttribute("stageId", id);
        addChoices(model);
        return FORM;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("stageForm") StageForm form,
                         BindingResult errors, Model model, RedirectAttributes redirect) {
        return save(id, form, errors, model, redirect);
    }

    @PostMapping("/{id}/supprimer")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            stageService.deleteById(id);
        } catch (EntityNotFoundException ex) {
            return notFound(redirect);
        } catch (DataAccessException ex) {
            redirect.addFlashAttribute("error", "Suppression impossible. Le stage est peut-être encore utilisé.");
            return LIST;
        }
        redirect.addFlashAttribute("success", "Stage supprimé avec succès.");
        return LIST;
    }

    private String save(Long id, StageForm form, BindingResult errors, Model model,
                        RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            Stage stage = new Stage();
            stage.setSujet(form.getSujet());
            stage.setDescription(form.getDescription());
            stage.setDateDebut(form.getDateDebut());
            stage.setDateFin(form.getDateFin());
            stage.setStatut(form.getStatut());
            etudiantService.findById(form.getEtudiantId()).ifPresentOrElse(stage::setEtudiant,
                    () -> errors.rejectValue("etudiantId", "unknown", "Étudiant introuvable."));
            enseignantService.findById(form.getEnseignantId()).ifPresentOrElse(stage::setEnseignant,
                    () -> errors.rejectValue("enseignantId", "unknown", "Enseignant introuvable."));
            entrepriseService.findById(form.getEntrepriseId()).ifPresentOrElse(stage::setEntreprise,
                    () -> errors.rejectValue("entrepriseId", "unknown", "Entreprise introuvable."));
            if (!errors.hasErrors()) {
                validator.validate(stage).forEach(violation -> {
                    String field = violation.getPropertyPath().toString();
                    if (field.equals("dateFinAfterDateDebut")) {
                        field = "dateFin";
                    }
                    errors.rejectValue(field, "stage.validation", violation.getMessage());
                });
            }
            if (!errors.hasErrors()) {
                try {
                    if (id == null) {
                        stageService.create(stage);
                    } else {
                        stageService.update(id, stage);
                    }
                    redirect.addFlashAttribute("success", id == null
                            ? "Stage ajouté avec succès." : "Stage modifié avec succès.");
                    return LIST;
                } catch (EntityNotFoundException ex) {
                    return notFound(redirect);
                } catch (com.iit.gestionstages.service.RegleMetierException ex) {
                    errors.reject("stage.regle", ex.getMessage());
                } catch (DataAccessException ex) {
                    errors.reject("stage.save", "Enregistrement impossible. Vérifiez les données et réessayez.");
                }
            }
        }
        if (id != null) {
            model.addAttribute("stageId", id);
        }
        addChoices(model);
        return FORM;
    }

    private void addChoices(Model model) {
        model.addAttribute("etudiants", etudiantService.findAll());
        model.addAttribute("enseignants", enseignantService.findAll());
        model.addAttribute("entreprises", entrepriseService.findAll());
        model.addAttribute("statuts", StatutStage.values());
    }

    private String notFound(RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", "Stage introuvable.");
        return LIST;
    }
}

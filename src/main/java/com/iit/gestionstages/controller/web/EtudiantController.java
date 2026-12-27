package com.iit.gestionstages.controller.web;

import com.iit.gestionstages.entity.Etudiant;
import com.iit.gestionstages.service.EtudiantService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/etudiants")
public class EtudiantController {

    private static final String LIST_REDIRECT = "redirect:/etudiants";
    private static final String FORM_VIEW = "etudiants/form";
    private final EtudiantService etudiantService;

    public EtudiantController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @InitBinder("etudiant")
    void bindEditableFields(WebDataBinder binder) {
        binder.setAllowedFields("matricule", "nom", "prenom", "email",
                "telephone", "filiere", "niveau");
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("etudiants", etudiantService.findAll());
        return "etudiants/list";
    }

    @GetMapping("/nouveau")
    public String newForm(Model model) {
        model.addAttribute("etudiant", new Etudiant());
        return FORM_VIEW;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("etudiant") Etudiant etudiant,
                         BindingResult errors, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return FORM_VIEW;
        }
        try {
            etudiantService.create(etudiant);
        } catch (DataIntegrityViolationException ex) {
            rejectIntegrityError(errors);
            return FORM_VIEW;
        }
        redirect.addFlashAttribute("success", "Étudiant ajouté avec succès.");
        return LIST_REDIRECT;
    }

    @GetMapping("/{id}/modifier")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        var etudiant = etudiantService.findById(id);
        if (etudiant.isEmpty()) {
            return notFound(redirect);
        }
        model.addAttribute("etudiant", etudiant.get());
        model.addAttribute("etudiantId", id);
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("etudiant") Etudiant etudiant,
                         BindingResult errors, Model model, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            model.addAttribute("etudiantId", id);
            return FORM_VIEW;
        }
        try {
            etudiantService.update(id, etudiant);
        } catch (EntityNotFoundException ex) {
            return notFound(redirect);
        } catch (DataIntegrityViolationException ex) {
            rejectIntegrityError(errors);
            model.addAttribute("etudiantId", id);
            return FORM_VIEW;
        }
        redirect.addFlashAttribute("success", "Étudiant modifié avec succès.");
        return LIST_REDIRECT;
    }

    @PostMapping("/{id}/supprimer")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            etudiantService.deleteById(id);
        } catch (EntityNotFoundException ex) {
            return notFound(redirect);
        } catch (DataIntegrityViolationException ex) {
            redirect.addFlashAttribute("error",
                    "Suppression impossible. Cet étudiant est peut-être associé à un stage.");
            return LIST_REDIRECT;
        }
        redirect.addFlashAttribute("success", "Étudiant supprimé avec succès.");
        return LIST_REDIRECT;
    }

    private String notFound(RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", "Étudiant introuvable.");
        return LIST_REDIRECT;
    }

    private void rejectIntegrityError(BindingResult errors) {
        errors.reject("etudiant.integrity",
                "Enregistrement impossible. Vérifiez notamment que le matricule et l’e-mail sont uniques.");
    }
}

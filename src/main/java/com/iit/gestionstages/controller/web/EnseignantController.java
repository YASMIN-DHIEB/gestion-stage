package com.iit.gestionstages.controller.web;

import com.iit.gestionstages.entity.Enseignant;
import com.iit.gestionstages.service.EnseignantService;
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
@RequestMapping("/enseignants")
public class EnseignantController {
    private static final String LIST = "redirect:/enseignants";
    private static final String FORM = "enseignants/form";
    private final EnseignantService service;

    public EnseignantController(EnseignantService service) {
        this.service = service;
    }

    @InitBinder("enseignant")
    void bindEditableFields(WebDataBinder binder) {
        binder.setAllowedFields("nom", "prenom", "email", "telephone", "specialite");
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("enseignants", service.findAll());
        return "enseignants/list";
    }

    @GetMapping("/nouveau")
    public String newForm(Model model) {
        model.addAttribute("enseignant", new Enseignant());
        return FORM;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("enseignant") Enseignant enseignant,
                         BindingResult errors, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return FORM;
        }
        try {
            service.create(enseignant);
        } catch (DataIntegrityViolationException ex) {
            errors.reject("integrity", "Enregistrement impossible. Vérifiez notamment l’unicité de l’e-mail.");
            return FORM;
        }
        redirect.addFlashAttribute("success", "Enseignant ajouté avec succès.");
        return LIST;
    }

    @GetMapping("/{id}/modifier")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        var existing = service.findById(id);
        if (existing.isEmpty()) {
            return notFound(redirect);
        }
        model.addAttribute("enseignant", existing.get());
        model.addAttribute("itemId", id);
        return FORM;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("enseignant") Enseignant enseignant,
                         BindingResult errors, Model model, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            model.addAttribute("itemId", id);
            return FORM;
        }
        try {
            service.update(id, enseignant);
        } catch (EntityNotFoundException ex) {
            return notFound(redirect);
        } catch (DataIntegrityViolationException ex) {
            errors.reject("integrity", "Enregistrement impossible. Vérifiez notamment l’unicité de l’e-mail.");
            model.addAttribute("itemId", id);
            return FORM;
        }
        redirect.addFlashAttribute("success", "Enseignant modifié avec succès.");
        return LIST;
    }

    @PostMapping("/{id}/supprimer")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.deleteById(id);
        } catch (EntityNotFoundException ex) {
            return notFound(redirect);
        } catch (DataIntegrityViolationException ex) {
            redirect.addFlashAttribute("error", "Suppression impossible. Des stages peuvent être associés à cet élément.");
            return LIST;
        }
        redirect.addFlashAttribute("success", "Enseignant supprimé avec succès.");
        return LIST;
    }

    private String notFound(RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", "Enseignant introuvable.");
        return LIST;
    }
}

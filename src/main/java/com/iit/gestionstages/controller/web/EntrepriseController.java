package com.iit.gestionstages.controller.web;

import com.iit.gestionstages.entity.Entreprise;
import com.iit.gestionstages.service.EntrepriseService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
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
@RequestMapping("/entreprises")
public class EntrepriseController {
    private static final String LIST = "redirect:/entreprises";
    private static final String FORM = "entreprises/form";
    private final EntrepriseService service;

    public EntrepriseController(EntrepriseService service) {
        this.service = service;
    }

    @InitBinder("entreprise")
    void bindEditableFields(WebDataBinder binder) {
        binder.setAllowedFields("raisonSociale", "adresse", "secteurActivite", "email", "telephone", "siteWeb");
        binder.registerCustomEditor(String.class, "email", new StringTrimmerEditor(true));
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("entreprises", service.findAll());
        return "entreprises/list";
    }

    @GetMapping("/nouveau")
    public String newForm(Model model) {
        model.addAttribute("entreprise", new Entreprise());
        return FORM;
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("entreprise") Entreprise entreprise,
                         BindingResult errors, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return FORM;
        }
        try {
            service.create(entreprise);
        } catch (DataIntegrityViolationException ex) {
            errors.reject("integrity", "Enregistrement impossible. Vérifiez notamment l’unicité de l’e-mail.");
            return FORM;
        }
        redirect.addFlashAttribute("success", "Entreprise ajoutée avec succès.");
        return LIST;
    }

    @GetMapping("/{id}/modifier")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        var existing = service.findById(id);
        if (existing.isEmpty()) {
            return notFound(redirect);
        }
        model.addAttribute("entreprise", existing.get());
        model.addAttribute("itemId", id);
        return FORM;
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("entreprise") Entreprise entreprise,
                         BindingResult errors, Model model, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            model.addAttribute("itemId", id);
            return FORM;
        }
        try {
            service.update(id, entreprise);
        } catch (EntityNotFoundException ex) {
            return notFound(redirect);
        } catch (DataIntegrityViolationException ex) {
            errors.reject("integrity", "Enregistrement impossible. Vérifiez notamment l’unicité de l’e-mail.");
            model.addAttribute("itemId", id);
            return FORM;
        }
        redirect.addFlashAttribute("success", "Entreprise modifiée avec succès.");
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
        redirect.addFlashAttribute("success", "Entreprise supprimée avec succès.");
        return LIST;
    }

    private String notFound(RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", "Entreprise introuvable.");
        return LIST;
    }
}

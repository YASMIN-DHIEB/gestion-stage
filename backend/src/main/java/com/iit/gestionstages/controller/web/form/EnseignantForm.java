package com.iit.gestionstages.controller.web.form;

import com.iit.gestionstages.entity.Enseignant;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class EnseignantForm {
    @NotBlank
    private String nom;
    @NotBlank
    private String prenom;
    @NotBlank
    @Email
    private String email;
    private String telephone;
    private String specialite;

    public EnseignantForm() {
    }

    public EnseignantForm(Enseignant enseignant) {
        nom = enseignant.getNom();
        prenom = enseignant.getPrenom();
        email = enseignant.getEmail();
        telephone = enseignant.getTelephone();
        specialite = enseignant.getSpecialite();
    }

    public Enseignant toEntity() {
        Enseignant enseignant = new Enseignant();
        enseignant.setNom(nom);
        enseignant.setPrenom(prenom);
        enseignant.setEmail(email);
        enseignant.setTelephone(telephone);
        enseignant.setSpecialite(specialite);
        return enseignant;
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
}

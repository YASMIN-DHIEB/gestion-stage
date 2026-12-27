package com.iit.gestionstages.controller.web.form;

import com.iit.gestionstages.entity.Etudiant;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class EtudiantForm {
    @NotBlank
    private String matricule;
    @NotBlank
    private String nom;
    @NotBlank
    private String prenom;
    @NotBlank
    @Email
    private String email;
    private String telephone;
    private String filiere;
    private String niveau;

    public EtudiantForm() {
    }

    public EtudiantForm(Etudiant etudiant) {
        matricule = etudiant.getMatricule();
        nom = etudiant.getNom();
        prenom = etudiant.getPrenom();
        email = etudiant.getEmail();
        telephone = etudiant.getTelephone();
        filiere = etudiant.getFiliere();
        niveau = etudiant.getNiveau();
    }

    public Etudiant toEntity() {
        Etudiant etudiant = new Etudiant();
        etudiant.setMatricule(matricule);
        etudiant.setNom(nom);
        etudiant.setPrenom(prenom);
        etudiant.setEmail(email);
        etudiant.setTelephone(telephone);
        etudiant.setFiliere(filiere);
        etudiant.setNiveau(niveau);
        return etudiant;
    }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }
    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }
}

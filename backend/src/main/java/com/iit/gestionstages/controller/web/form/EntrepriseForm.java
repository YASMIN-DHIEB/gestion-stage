package com.iit.gestionstages.controller.web.form;

import com.iit.gestionstages.entity.Entreprise;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class EntrepriseForm {
    @NotBlank
    private String raisonSociale;
    private String adresse;
    private String secteurActivite;
    @Email
    private String email;
    private String telephone;
    private String siteWeb;

    public EntrepriseForm() {
    }

    public EntrepriseForm(Entreprise entreprise) {
        raisonSociale = entreprise.getRaisonSociale();
        adresse = entreprise.getAdresse();
        secteurActivite = entreprise.getSecteurActivite();
        email = entreprise.getEmail();
        telephone = entreprise.getTelephone();
        siteWeb = entreprise.getSiteWeb();
    }

    public Entreprise toEntity() {
        Entreprise entreprise = new Entreprise();
        entreprise.setRaisonSociale(raisonSociale);
        entreprise.setAdresse(adresse);
        entreprise.setSecteurActivite(secteurActivite);
        entreprise.setEmail(email);
        entreprise.setTelephone(telephone);
        entreprise.setSiteWeb(siteWeb);
        return entreprise;
    }

    public String getRaisonSociale() { return raisonSociale; }
    public void setRaisonSociale(String raisonSociale) { this.raisonSociale = raisonSociale; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getSecteurActivite() { return secteurActivite; }
    public void setSecteurActivite(String secteurActivite) { this.secteurActivite = secteurActivite; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getSiteWeb() { return siteWeb; }
    public void setSiteWeb(String siteWeb) { this.siteWeb = siteWeb; }
}

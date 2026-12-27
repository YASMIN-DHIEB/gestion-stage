package com.iit.gestionstages.service;

import com.iit.gestionstages.entity.TypeSuivi;
import java.time.LocalDate;

/** One line of the internship journal, built from one of the four follow-up entities (not stored itself). */
public class Suivi {
    private final Long id;
    private final TypeSuivi type;
    private final String titre;
    private final String contenu;
    private final String lien;
    private final LocalDate date;
    private final boolean valide;

    public Suivi(Long id, TypeSuivi type, String titre, String contenu, String lien, LocalDate date, boolean valide) {
        this.id = id;
        this.type = type;
        this.titre = titre;
        this.contenu = contenu;
        this.lien = lien;
        this.date = date;
        this.valide = valide;
    }

    public Long getId() { return id; }
    public TypeSuivi getType() { return type; }
    public String getTitre() { return titre; }
    public String getContenu() { return contenu; }
    public String getLien() { return lien; }
    public LocalDate getDate() { return date; }
    public boolean isValide() { return valide; }
}

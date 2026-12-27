package com.iit.gestionstages.dto;

import com.iit.gestionstages.service.Suivi;
import com.iit.gestionstages.entity.TypeSuivi;
import java.time.LocalDate;

public record SuiviView(Long id, TypeSuivi type, String titre, String contenu,
                        String lien, LocalDate date, boolean valide) {
    public static SuiviView of(Suivi s) {
        return new SuiviView(s.getId(), s.getType(), s.getTitre(), s.getContenu(),
                s.getLien(), s.getDate(), s.isValide());
    }
}

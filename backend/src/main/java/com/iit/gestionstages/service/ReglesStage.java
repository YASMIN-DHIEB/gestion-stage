package com.iit.gestionstages.service;

import com.iit.gestionstages.entity.Stage;
import com.iit.gestionstages.entity.StatutStage;

import java.time.LocalDate;
import java.util.List;

/** Internship rules, kept free of Spring so they are easy to test. */
public final class ReglesStage {
    private ReglesStage() {
    }

    /**
     * @param ancien statut before the change, null for a new internship
     * @param autres all internships of the same student
     */
    public static void verifier(Long id, StatutStage ancien, Stage stage, List<Stage> autres, LocalDate jour) {
        StatutStage statut = stage.getStatut();
        LocalDate debut = stage.getDateDebut();
        LocalDate fin = stage.getDateFin();

        if ((ancien == StatutStage.TERMINE || ancien == StatutStage.ANNULE) && ancien != statut) {
            refuser("Un stage terminé ou annulé ne peut pas être rouvert.");
        }
        if (statut == StatutStage.EN_ATTENTE && debut.isBefore(jour)) {
            refuser("Un stage en attente ne peut pas avoir une date de début passée.");
        }
        if (statut == StatutStage.EN_COURS && (debut.isAfter(jour) || fin.isBefore(jour))) {
            refuser("Un stage en cours doit inclure la date d’aujourd’hui.");
        }
        if (statut == StatutStage.TERMINE && fin.isAfter(jour)) {
            refuser("Un stage ne peut pas être terminé avant sa date de fin.");
        }
        boolean chevauche = statut != StatutStage.ANNULE && autres.stream()
                .anyMatch(a -> (id == null || !id.equals(a.getId()))
                        && a.getStatut() != StatutStage.ANNULE
                        && !debut.isAfter(a.getDateFin())
                        && !a.getDateDebut().isAfter(fin));
        if (chevauche) {
            refuser("Cet étudiant a déjà un stage pendant cette période.");
        }
    }

    private static void refuser(String message) {
        throw new RegleMetierException(message);
    }
}

package com.iit.gestionstages.dto;
import com.iit.gestionstages.entity.StatutStage;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
/** Relationships are received as ids, never as nested objects. */
public record StageRequest(
        @NotBlank(message = "Le sujet est obligatoire") @Size(max = 255) String sujet,
        String description,
        @NotNull(message = "La date de début est obligatoire") LocalDate dateDebut,
        @NotNull(message = "La date de fin est obligatoire") LocalDate dateFin,
        StatutStage statut,
        @NotNull(message = "L'étudiant est obligatoire") Long etudiantId,
        @NotNull(message = "L'encadrant est obligatoire") Long enseignantId,
        @NotNull(message = "L'entreprise est obligatoire") Long entrepriseId) {
    @AssertTrue(message = "La date de fin doit être après la date de début")
    public boolean isPeriodeValide() {
        // Missing dates are already reported by @NotNull
        return dateDebut == null || dateFin == null || dateFin.isAfter(dateDebut);
    }
}
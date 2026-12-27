package com.iit.gestionstages.dto;
import com.iit.gestionstages.entity.StatutStage;
import java.time.LocalDate;
public record StageResponse(Long id, String sujet, String description,
                            LocalDate dateDebut, LocalDate dateFin, StatutStage statut,
                            Long etudiantId, String etudiantNom,
                            Long enseignantId, String enseignantNom,
                            Long entrepriseId, String entrepriseNom) {
}

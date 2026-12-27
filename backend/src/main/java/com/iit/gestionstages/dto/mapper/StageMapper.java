package com.iit.gestionstages.dto.mapper;
import com.iit.gestionstages.dto.StageResponse;
import com.iit.gestionstages.entity.Enseignant;
import com.iit.gestionstages.entity.Stage;
public final class StageMapper {
    private StageMapper() {
    }
    /** Must be called inside a transaction: it reads the related entities. */
    public static StageResponse toResponse(Stage s) {
        Enseignant ens = s.getEnseignant(); // may be null
        return new StageResponse(
                s.getId(), s.getSujet(), s.getDescription(),
                s.getDateDebut(), s.getDateFin(), s.getStatut(),
                s.getEtudiant().getId(),
                s.getEtudiant().getNom() + " " + s.getEtudiant().getPrenom(),
                ens == null ? null : ens.getId(),
                ens == null ? null : ens.getNom() + " " + ens.getPrenom(),
                s.getEntreprise().getId(),
                s.getEntreprise().getRaisonSociale());
    }

}

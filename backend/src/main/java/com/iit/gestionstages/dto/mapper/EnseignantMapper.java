package com.iit.gestionstages.dto.mapper;
import com.iit.gestionstages.dto.EnseignantRequest;
import com.iit.gestionstages.dto.EnseignantResponse;
import com.iit.gestionstages.entity.Enseignant;
public final class EnseignantMapper {
    private EnseignantMapper() {
    }
    public static Enseignant toEntity(EnseignantRequest request) {
        Enseignant entity = new Enseignant();
        entity.setNom(request.nom());
        entity.setPrenom(request.prenom());
        entity.setEmail(request.email());
        entity.setTelephone(request.telephone());
        entity.setSpecialite(request.specialite());
        return entity;
    }
    public static EnseignantResponse toResponse(Enseignant entity) {
        return new EnseignantResponse(
                entity.getId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getEmail(),
                entity.getTelephone(),
                entity.getSpecialite());
    }
}
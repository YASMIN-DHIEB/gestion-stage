package com.iit.gestionstages.dto.mapper;
import com.iit.gestionstages.dto.EtudiantRequest;
import com.iit.gestionstages.dto.EtudiantResponse;
import com.iit.gestionstages.entity.Etudiant;
public final class EtudiantMapper {
    private EtudiantMapper() {
    }
    public static Etudiant toEntity(EtudiantRequest request) {
        Etudiant entity = new Etudiant();
        entity.setMatricule(request.matricule());
        entity.setNom(request.nom());
        entity.setPrenom(request.prenom());
        entity.setEmail(request.email());
        entity.setTelephone(request.telephone());
        entity.setFiliere(request.filiere());
        entity.setNiveau(request.niveau());
        return entity;
    }
    public static EtudiantResponse toResponse(Etudiant entity) {
        return new EtudiantResponse(
                entity.getId(),
                entity.getMatricule(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getEmail(),
                entity.getTelephone(),
                entity.getFiliere(),
                entity.getNiveau());
    }
}
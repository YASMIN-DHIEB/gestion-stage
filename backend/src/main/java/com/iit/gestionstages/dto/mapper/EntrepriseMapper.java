package com.iit.gestionstages.dto.mapper;
import com.iit.gestionstages.dto.EntrepriseRequest;
import com.iit.gestionstages.dto.EntrepriseResponse;
import com.iit.gestionstages.entity.Entreprise;
public final class EntrepriseMapper {
    private EntrepriseMapper() {
    }
    public static Entreprise toEntity(EntrepriseRequest request) {
        Entreprise entity = new Entreprise();
        entity.setRaisonSociale(request.raisonSociale());
        entity.setAdresse(request.adresse());
        entity.setSecteurActivite(request.secteurActivite());
        entity.setEmail(request.email());
        entity.setTelephone(request.telephone());
        entity.setSiteWeb(request.siteWeb());
        return entity;
    }
    public static EntrepriseResponse toResponse(Entreprise entity) {
        return new EntrepriseResponse(
                entity.getId(),
                entity.getRaisonSociale(),
                entity.getAdresse(),
                entity.getSecteurActivite(),
                entity.getEmail(),
                entity.getTelephone(),
                entity.getSiteWeb());
    }
}
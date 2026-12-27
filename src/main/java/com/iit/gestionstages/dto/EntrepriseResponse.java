package com.iit.gestionstages.dto;
public record EntrepriseResponse(Long id, String raisonSociale, String adresse,
                                 String secteurActivite, String email,
                                 String telephone, String siteWeb) {
}
